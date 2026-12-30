#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Offline build for OR Fixes.

MC 26.3 in this launcher runs with Mojang official names (the same names the OR+ jar references at
runtime), so the standalone mod is compiled straight against the instance's game jar and runtime
libraries, then packaged with Python's zipfile — no Gradle, no Loom, no network.

    python build.py            # compile + package
    python build.py --clean    # clear prior test classes too
"""
import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path
import zipfile

# Windows consoles often default to GBK; javac diagnostics and Chinese messages are UTF-8.
for _stream in (sys.stdout, sys.stderr):
    try:
        _stream.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "src", "main", "java")
RESOURCES = os.path.join(ROOT, "src", "main", "resources")
BUILD = os.path.join(ROOT, "build")
CLASSES = os.path.join(BUILD, "classes-fixes")
TEST_SRC = os.path.join(ROOT, "src", "test", "java")
TEST_CLASSES = os.path.join(BUILD, "test-classes")

def jdk_tool(name):
    home = os.getenv("JAVA_HOME")
    if home:
        return os.path.join(home, "bin", name + (".exe" if os.name == "nt" else ""))
    return shutil.which(name) or name


JAVA = jdk_tool("java")
JAVAC = jdk_tool("javac")
GRADLE_CACHE = os.path.join(os.getenv("GRADLE_USER_HOME", os.path.expanduser("~/.gradle")),
                            "caches", "modules-2", "files-2.1")
MC_HOME = os.getenv("ORFIX_MC_HOME", os.path.join(os.getenv("APPDATA") or os.path.expanduser("~"), ".minecraft"))
INSTANCE = os.getenv("ORFIX_INSTANCE", "26.3+")
VERSION_DIR = os.path.join(MC_HOME, "versions", INSTANCE)
VERSION_JSON = os.path.join(VERSION_DIR, INSTANCE + ".json")
LIBRARIES = os.path.join(MC_HOME, "libraries")


def version():
    text = open(os.path.join(ROOT, "gradle.properties"), encoding="utf-8").read()
    return re.search(r"^version=(.+)$", text, re.M).group(1).strip()


def newest(pattern, label):
    hits = glob.glob(pattern)
    if not hits:
        raise SystemExit("找不到 %s：%s" % (label, pattern))
    hits.sort(key=os.path.getmtime, reverse=True)
    return hits[0]


def classpath():
    """The instance's own runtime classpath (game jar + every library it lists).

    Fabric Loader is injected by the launcher and is not in the vanilla library list, so it is
    added explicitly. Mixin/ASM are already listed by the 26.3 version manifest; if a launcher
    omits them, fall back to the Gradle cache copies.
    """
    manifest = json.load(open(VERSION_JSON, encoding="utf-8"))
    entries = []
    for library in manifest.get("libraries", []):
        artifact = library.get("downloads", {}).get("artifact") or {}
        path = artifact.get("path")
        if path:
            resolved = os.path.join(LIBRARIES, path.replace("/", os.sep))
            if os.path.exists(resolved):
                entries.append(resolved)
            continue
        # Fabric's Maven entries (ASM, Mixin, …) only have a name/url in this manifest; resolve
        # "group:artifact:version" to the same file layout under libraries/.
        name = library.get("name", "")
        parts = name.split(":")
        if len(parts) >= 3:
            group, artifact_id, version_id = parts[0], parts[1], parts[2]
            relative = (group.replace(".", "/") + "/" + artifact_id + "/" + version_id + "/"
                        + artifact_id + "-" + version_id + ".jar")
            resolved = os.path.join(LIBRARIES, relative.replace("/", os.sep))
            if os.path.exists(resolved):
                entries.append(resolved)
    game_name = manifest.get("jar", INSTANCE)
    if game_name.endswith(".jar"):
        game_name = game_name[:-4]
    game_jar = os.path.join(MC_HOME, "versions", game_name, game_name + ".jar")
    if not os.path.isfile(game_jar):
        raise SystemExit("找不到游戏 jar：%s" % game_jar)
    entries.insert(0, game_jar)

    if not any("fabric-loader" in entry for entry in entries):
        entries.append(newest(os.path.join(GRADLE_CACHE, "net.fabricmc", "fabric-loader", "*", "*",
                                           "fabric-loader-*.jar"), "fabric-loader"))
    if not any("sponge-mixin" in entry for entry in entries):
        entries.append(newest(os.path.join(GRADLE_CACHE, "net.fabricmc", "sponge-mixin", "*", "*",
                                           "sponge-mixin-*.jar"), "sponge-mixin"))
    return entries


def write_share_zip(jar_path, jar_name, mod_version, root_readme):
    """One-file handout: the mod jar plus the user-facing readme."""
    share_dir = os.path.join(BUILD, "share")
    os.makedirs(share_dir, exist_ok=True)
    zip_path = os.path.join(share_dir, "OR修复合集-%s.zip" % mod_version)
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as out:
        out.write(jar_path, jar_name)
        out.write(root_readme, "README.md")
        license_path = os.path.join(ROOT, "LICENSE")
        if os.path.isfile(license_path):
            out.write(license_path, "LICENSE")
    return zip_path


def run_tests(cp_entries, jar_path):
    """Compile and run headless checks against the packaged JAR."""
    test_sources = []
    if os.path.isdir(TEST_SRC):
        for base, _dirs, files in os.walk(TEST_SRC):
            test_sources.extend(os.path.join(base, name) for name in files if name.endswith(".java"))
    if not test_sources:
        raise SystemExit("src/test/java 下没有测试源码")
    os.makedirs(TEST_CLASSES, exist_ok=True)
    cp = os.pathsep.join([jar_path] + cp_entries)
    command = [JAVAC, "-encoding", "UTF-8", "-proc:none", "-Xlint:-options",
               "-d", TEST_CLASSES, "-cp", cp] + test_sources
    print("javac %d 个测试源文件" % len(test_sources))
    result = subprocess.run(command, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if result.stdout.strip():
        print(result.stdout)
    if result.returncode != 0:
        print(result.stderr)
        raise SystemExit("测试编译失败")
    run_cp = os.pathsep.join([TEST_CLASSES, jar_path] + cp_entries)
    for main_class in ("com.orrecipebookfix.RecipeBookSelfTest",
                       "com.orrecipebookfix.IdentitySelfTest",
                       "com.orrecipebookfix.finish.FinishSelfTest",
                       "com.orrecipebookfix.horse.HorseSelfTest",
                       "com.orrecipebookfix.crafting.CatalogSelfTest"):
        print("--- %s" % main_class)
        result = subprocess.run([JAVA, "-Dstdout.encoding=utf-8", "-Dstderr.encoding=utf-8",
                                 "-cp", run_cp, main_class],
                                capture_output=True, text=True, encoding="utf-8", errors="replace")
        if result.stdout.strip():
            print(result.stdout.rstrip())
        if result.stderr.strip():
            print(result.stderr.rstrip())
        if result.returncode != 0:
            raise SystemExit("测试失败：%s (exit %d)" % (main_class, result.returncode))


def main():
    if "--clean" in sys.argv and os.path.isdir(TEST_CLASSES):
        shutil.rmtree(TEST_CLASSES)
    mod_version = version()
    if os.path.isdir(CLASSES):
        shutil.rmtree(CLASSES)
    os.makedirs(CLASSES, exist_ok=True)

    sources = []
    for base, _dirs, files in os.walk(SRC):
        sources.extend(os.path.join(base, name) for name in files if name.endswith(".java"))
    if not sources:
        raise SystemExit("src/main/java 下没有源码")

    cp_entries = classpath()
    for api in [*json.loads(Path(ROOT, "tools", "api.json").read_bytes()).values(), {"sha256": "2527eb04394e7a13fa5b8884baa9319f60b07ad6229d759f9451563cd113c059"}]:
        api_file = Path(GRADLE_CACHE).parent.parent / "or-fixes" / "api" / (api["sha256"] + ".jar")
        if not api_file.is_file() or hashlib.sha256(api_file.read_bytes()).hexdigest() != api["sha256"]:
            raise SystemExit("Run gradlew build once to cache the optional APIs")
        cp_entries.append(str(api_file))
    cp_entries.append(newest(os.path.join(GRADLE_CACHE, "io.github.llamalad7", "mixinextras-fabric", "*", "*",
                                       "mixinextras-fabric-*.jar"), "mixinextras-fabric"))
    cp = os.pathsep.join(cp_entries)
    command = [JAVAC, "-encoding", "UTF-8", "-proc:none", "-Xlint:-options",
               "-d", CLASSES, "-cp", cp] + sources
    print("javac %d 个源文件" % len(sources))
    result = subprocess.run(command, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if result.stdout.strip():
        print(result.stdout)
    if result.returncode != 0:
        print(result.stderr)
        raise SystemExit("编译失败")

    # Same pinned clients and source preparation as the Gradle build.
    cache = os.path.dirname(GRADLE_CACHE)
    for adapter, game_version, client_hash in [
        ("mc261", "26.1.2", "4e618f09a0c649dde3fdf829df443ce0b8831e65"),
        ("mc262", "26.2", "2dc72797acbc1b63fc16a11c4ac393605f453754"),
        ("mc264", "26.4", "4c2bf9e253762186ec9d85a4583ace96caa2a82e"),
    ]:
        candidates = [os.path.join(os.path.dirname(cache), "fabric-loom", game_version, "minecraft-client.jar"),
                      os.path.join(os.path.dirname(cache), "or-fixes", game_version, client_hash + ".jar")]
        game = next((path for path in candidates if os.path.isfile(path)), None)
        if not game:
            raise SystemExit(f"Run gradlew build once to cache the Minecraft {game_version} client")
        with open(game, "rb") as client:
            if hashlib.sha1(client.read()).hexdigest() != client_hash:
                raise SystemExit(f"Minecraft {game_version} client checksum mismatch")
        generated = Path(ROOT, "src", "mc264", "java")
        if adapter != "mc264":
            generated = Path(BUILD, "generated", adapter)
            if generated.is_dir():
                shutil.rmtree(generated)
            subprocess.run([JAVA, "tools/LegacySources.java", adapter, str(generated)], cwd=ROOT, check=True)
        adapters = sorted(map(str, generated.rglob("*.java")))
        subprocess.run([JAVAC, "-encoding", "UTF-8", "-proc:none", "-d", CLASSES, "-cp",
                        os.pathsep.join([game, CLASSES, cp]), *adapters], check=True)

    for base, _dirs, files in os.walk(RESOURCES):
        for name in files:
            source = os.path.join(base, name)
            relative = os.path.relpath(source, RESOURCES)
            target = os.path.join(CLASSES, relative)
            os.makedirs(os.path.dirname(target), exist_ok=True)
            if name.endswith(".json"):
                text = open(source, encoding="utf-8").read().replace("${version}", mod_version)
                open(target, "w", encoding="utf-8", newline="").write(text)
            else:
                shutil.copyfile(source, target)

    jar_name = "OR-Fixes-%s-fabric-26.1.2-26.2-26.3-26.4.jar" % mod_version
    jar_path = os.path.join(BUILD, "libs", jar_name)
    os.makedirs(os.path.dirname(jar_path), exist_ok=True)
    # Stable order/timestamps make the artifact used in client tests reproducible.
    with zipfile.ZipFile(jar_path, "w") as jar:
        def add(name, data):
            jar.writestr(zipfile.ZipInfo(name), data, compress_type=zipfile.ZIP_DEFLATED)
        add("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n")
        add("LICENSE", Path(ROOT, "LICENSE").read_bytes())
        for path in sorted(Path(CLASSES).rglob("*")):
            if path.is_file():
                add(path.relative_to(CLASSES).as_posix(), path.read_bytes())

    meta = json.loads(zipfile.ZipFile(jar_path).read("fabric.mod.json").decode("utf-8"))
    digest = hashlib.sha256(open(jar_path, "rb").read()).hexdigest().upper()
    print("产物 %s" % jar_path)
    print("  大小 %d 字节，条目 %d 个，mod 版本 %s"
          % (os.path.getsize(jar_path), len(zipfile.ZipFile(jar_path).namelist()), meta["version"]))
    print("  sha256 %s" % digest)

    share_zip = write_share_zip(jar_path, jar_name, mod_version, os.path.join(ROOT, "README.md"))
    share_digest = hashlib.sha256(open(share_zip, "rb").read()).hexdigest().upper()
    print("分享包 %s" % share_zip)
    print("  sha256 %s" % share_digest)

    if "--test" in sys.argv:
        run_tests(cp_entries, jar_path)

    id_file = os.path.join(BUILD, "last-build.txt")
    open(id_file, "w", encoding="utf-8").write(
        "%s\n%s\n%s\n%s\n" % (jar_path, digest, share_zip, share_digest))


if __name__ == "__main__":
    main()
