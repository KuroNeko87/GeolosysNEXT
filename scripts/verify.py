"""Runs the automated checks and writes verification/<UTC time>/summary.md with the logs.

    python scripts/verify.py                  server checks
    python scripts/verify.py client           real client: models, names, pictures (needs a display)
    python scripts/verify.py packaged         server checks against the built jar (1.21.1 only)

Several can be given at once. --gradle PATH uses that Gradle instead of the wrapper.
"""
import argparse
import datetime
import hashlib
import os
import platform
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OPTIONS = "onboardAccessibility:false\nskipMultiplayerWarning:true\ntutorialStep:none\nrenderDistance:4\nsimulationDistance:5\nguiScale:2\npauseOnLostFocus:false\nsoundCategory_master:0.0\n"


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True).stdout.strip()


def main():
    p = argparse.ArgumentParser()
    p.add_argument("suites", nargs="*", default=[])
    p.add_argument("--gradle", default=str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")))
    a = p.parse_args()
    suites = a.suites or ["server"]
    now = datetime.datetime.now(datetime.timezone.utc)
    out = ROOT / "verification" / now.strftime("%Y%m%dT%H%M%SZ")
    out.mkdir(parents=True)
    props = dict(l.split("=", 1) for l in (ROOT / "gradle.properties").read_text().splitlines() if "=" in l and not l.startswith("#"))
    sha, dirty = git("rev-parse", "HEAD"), bool(git("status", "--porcelain"))

    def gradle(name, *args):
        with open(out / f"{name}.log", "w", encoding="utf-8") as log:
            subprocess.run([a.gradle, *args, "--console=plain"], cwd=ROOT, stdout=log, stderr=subprocess.STDOUT, stdin=subprocess.DEVNULL)
        return (out / f"{name}.log").read_text(encoding="utf-8", errors="replace")

    build_ok = "BUILD SUCCESSFUL" in gradle("build", "build")
    jars = sorted((ROOT / "build/libs").glob("*.jar")) if build_ok else []
    rows, failed = [("build", "PASS" if build_ok else "FAIL", "BUILD", "gradlew build")], not build_ok
    docs = subprocess.run([sys.executable, str(ROOT / "scripts/package_docs.py"), "--check"], capture_output=True, text=True, encoding="utf-8")
    rows.append(("docs", "FAIL" if docs.returncode else "PASS", "T-DOC-1", (docs.stdout or docs.stderr).strip().replace("\n", "; ")))
    failed |= bool(docs.returncode)
    for s in suites:
        if s == "client":
            run = ROOT / "build/verify-client"
            shutil.rmtree(run, ignore_errors=True)
            run.mkdir(parents=True)
            (run / "options.txt").write_text(OPTIONS)
            log, end = gradle(s, "runVerifyClient"), "CLIENT-DONE"
            pictures = ROOT / "build/verify-pictures"
            if pictures.exists():
                shutil.copytree(pictures, out / "pictures")
        else:
            run = ROOT / "build/verify-run"
            shutil.rmtree(run, ignore_errors=True)
            (run / "mods").mkdir(parents=True)
            extra = []
            if s == "packaged":
                shutil.copy(jars[-1], run / "mods")
                extra = ["-PpackagedJar"]
            log, end = gradle(s, "runGameTestServer", *extra), "RESULT failed="
        found = re.findall(r"^VERIFY (PASS|FAIL) (\S+) (.*)$", log, re.M)
        rows += [(s, r, i, d[:300]) for r, i, d in found]
        # a run that dies early must never look like a pass
        if f"VERIFY {end}" not in log:
            rows.append((s, "FAIL", "T-END", "the run stopped before finishing, see the log"))
        failed |= any(r[0] == s and r[1] == "FAIL" for r in rows)
    java = subprocess.run([str(Path(os.environ["JAVA_HOME"]) / "bin/java") if "JAVA_HOME" in os.environ else "java", "-version"], capture_output=True, text=True).stderr.splitlines()
    lines = [f"# Verification {out.name}", "", f"**{'FAILED' if failed else 'PASSED'}**: {sum(r[1] == 'PASS' for r in rows)} of {len(rows)} checks", "",
             f"- Source: `{sha}`{' with uncommitted changes' if dirty else ', clean'}", f"- Branch: {git('branch', '--show-current') or 'detached'}",
             f"- Versions: {', '.join(f'{k} {v}' for k, v in props.items() if 'version' in k)}", f"- System: {platform.system()} {platform.machine()}, {next((x for x in java if 'version' in x), 'unknown Java')}",
             *[f"- Artifact: {j.name}, SHA-256 `{hashlib.sha256(j.read_bytes()).hexdigest()}`" for j in jars],
             f"- Command: `python scripts/verify.py {' '.join(suites)}`", "", "| Suite | Test | Result | Detail |", "|---|---|---|---|"]
    lines += [f"| {s} | {i} | {r} | {d.replace('|', '/')} |" for s, r, i, d in rows]
    (out / "summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines[:9]))
    print("\n".join(f"{r} {s} {i} {d}" for s, r, i, d in rows if r == "FAIL"))
    print(out / "summary.md")
    sys.exit(failed)


if __name__ == "__main__":
    main()
