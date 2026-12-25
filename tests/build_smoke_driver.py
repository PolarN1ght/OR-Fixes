#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Build the test-only hidden-window smoke driver (not part of the share jar)."""
import os
import shutil
import subprocess
import sys
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
sys.path.insert(0, ROOT)
import build as mainbuild  # reuse the real mod's compile classpath

SRC = os.path.join(HERE, "smoke-driver", "src", "main", "java")
RES = os.path.join(HERE, "smoke-driver", "src", "main", "resources")
OUT = os.path.join(mainbuild.BUILD, "smoke-driver")
CLASSES = os.path.join(OUT, "classes")
JAR = os.path.join(OUT, "orfix-smoke-driver.jar")


def main():
    os.makedirs(CLASSES, exist_ok=True)
    sources = []
    for base, _dirs, files in os.walk(SRC):
        sources.extend(os.path.join(base, name) for name in files if name.endswith(".java"))
    cp_entries = mainbuild.classpath()
    cp = os.pathsep.join([mainbuild.CLASSES] + cp_entries)
    command = [mainbuild.JAVAC, "-encoding", "UTF-8", "-proc:none", "-Xlint:-options",
               "-d", CLASSES, "-cp", cp] + sources
    print("javac %d smoke-driver source(s)" % len(sources))
    result = subprocess.run(command, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if result.stdout.strip():
        print(result.stdout)
    if result.returncode != 0:
        print(result.stderr)
        raise SystemExit("smoke driver compile failed")
    for base, _dirs, files in os.walk(RES):
        for name in files:
            source = os.path.join(base, name)
            target = os.path.join(CLASSES, os.path.relpath(source, RES))
            os.makedirs(os.path.dirname(target), exist_ok=True)
            shutil.copyfile(source, target)
    with zipfile.ZipFile(JAR, "w", zipfile.ZIP_DEFLATED) as jar:
        jar.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n")
        for base, _dirs, files in os.walk(CLASSES):
            for name in files:
                full = os.path.join(base, name)
                jar.write(full, os.path.relpath(full, CLASSES).replace(os.sep, "/"))
    print(JAR)
    print("%d bytes" % os.path.getsize(JAR))


if __name__ == "__main__":
    main()
