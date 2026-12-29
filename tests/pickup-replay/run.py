"""Replay chest clicks in a fresh, disconnected Fabric client using local dependencies."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import sys

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(ROOT))
import build


def main():
    cli = argparse.ArgumentParser()
    cli.add_argument("case", help="new directory name under build/verify-<version>")
    cli.add_argument("libraries", type=Path, help="Mockito Core, Byte Buddy, Byte Buddy Agent and Objenesis JAR directory")
    cli.add_argument("--subject", type=Path, default=ROOT / "build/loom/libs" /
                     f"OR-Fixes-{build.version()}-fabric-26.3-26.4.jar")
    cli.add_argument("--mod", type=Path, action="append", default=[], help="optional additional client JAR")
    cli.add_argument("--old", action="store_true", help="expect the previous build's duplicate icon")
    cli.add_argument("--timed", action="store_true", help="also use the recorded intervals")
    args = cli.parse_args()
    root = ROOT / "build" / ("verify-" + build.version())
    game = root / args.case
    if game.resolve().parent != root.resolve() or game.exists():
        cli.error("Use a fresh single-directory case name")
    libs = args.libraries.resolve()
    agents = list(libs.glob("mockito-core-*.jar"))
    if len(agents) != 1:
        cli.error("Supply exactly one Mockito Core JAR")
    cp = [p for p in build.classpath() if "fabric-loader" not in p or "libraries" in p]
    cp = os.pathsep.join(cp + [str(libs / "*"), "."])
    (game / "mods").mkdir(parents=True)
    (game / "classes").mkdir()
    for index, jar in enumerate([args.subject, *args.mod]):
        shutil.copyfile(jar, game / "mods" / f"input-{index}.jar")
    for name, target in [("Check.java", "."), ("Replay.java", "classes")]:
        subprocess.run([build.JAVAC, "-encoding", "UTF-8", "-proc:none", "-cp", cp,
                        "-d", target, HERE / name], cwd=game, check=True)
    subprocess.run([build.JAVA, "-Xmx1800m", "-Dfabric.noErrorGui=true", "-Dstdout.encoding=UTF-8",
                    "--enable-native-access=ALL-UNNAMED", "-javaagent:" + str(agents[0]),
                    "-cp", cp, "Check", "old" if args.old else "fixed", HERE / "timing.txt",
                    "timed" if args.timed else "ordered"], cwd=game, check=True, timeout=160)


if __name__ == "__main__":
    main()
