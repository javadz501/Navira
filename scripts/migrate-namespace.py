#!/usr/bin/env python3
from pathlib import Path
import re
import subprocess

tracked = subprocess.check_output(["git", "ls-files", "-z"]).decode().split("\0")
suffixes = {".kt", ".kts", ".java", ".xml", ".gradle", ".properties", ".pro", ".toml", ".yml", ".yaml", ".json", ".py", ".sh", ".md", ".txt", ".html", ".js", ".css", ".conf", ".cfg", ".ini", ".sql"}
skip_names = {"LICENSE", "COPYING", "NOTICE"}
protected = {
    "__UPSTREAM_VELA_URL__": "https://github.com/PimpinPumpkin/Vela",
    "__UPSTREAM_KXML_NAME__": "kxml2-vela.jar",
}
changed = []
moves = []
for raw in filter(None, tracked):
    p = Path(raw)
    if raw.startswith(".github/workflows/"):
        continue
    if not p.is_file() or p.name in skip_names or p.suffix.lower() not in suffixes:
        continue
    data = p.read_bytes()
    if b"\0" in data:
        continue
    try:
        value = data.decode("utf-8")
    except UnicodeDecodeError:
        continue
    old = value
    for token, literal in protected.items():
        value = value.replace(literal, token)
    value = value.replace("app.vela.core", "kenzo.app.navira.core")
    value = value.replace("app.vela.baselineprofile", "kenzo.app.navira.baselineprofile")
    value = value.replace("app.vela", "kenzo.app.navira")
    value = value.replace("app/vela/", "kenzo/app/navira/")
    value = value.replace("Vela", "Navira")
    value = re.sub(r"\bvela(?=[A-Z])", "navira", value)
    for token, literal in protected.items():
        value = value.replace(token, literal)
    if value != old:
        p.write_text(value, encoding="utf-8", newline="")
        changed.append(raw)
    target = raw.replace("/app/vela/", "/kenzo/app/navira/").replace("Vela", "Navira")
    if target != raw:
        moves.append((raw, target))

for old, new in moves:
    src, dst = Path(old), Path(new)
    dst.parent.mkdir(parents=True, exist_ok=True)
    if dst.exists():
        raise SystemExit("Path collision: " + old + " -> " + new)
    src.rename(dst)

app_gradle = Path("app/build.gradle.kts").read_text(encoding="utf-8")
core_gradle = Path("core/build.gradle.kts").read_text(encoding="utf-8")
if 'namespace = "kenzo.app.navira"' not in app_gradle:
    raise SystemExit("App namespace migration did not complete.")
if 'namespace = "kenzo.app.navira.core"' not in core_gradle:
    raise SystemExit("Core namespace migration did not complete.")

legacy = subprocess.run(["git", "grep", "-n", "-E", r"app\.vela|package app\.vela|import app\.vela", "--", "*.kt", "*.java", "*.xml", "*.gradle.kts", "*.properties"], text=True, capture_output=True)
if legacy.returncode == 0:
    print(legacy.stdout[:12000])
    raise SystemExit("Legacy app.vela references remain.")
if legacy.returncode not in (1,):
    raise SystemExit(legacy.stderr or "git grep failed.")
left = [str(p) for p in Path(".").rglob("*") if p.is_file() and "/app/vela/" in str(p)]
if left:
    raise SystemExit("Legacy package paths remain: " + ", ".join(left[:30]))
subprocess.run(["git", "diff", "--check"], check=True)
print("Updated text files:", len(changed), "Moved paths:", len(moves))
print("Namespace migration validation passed; existing workflow definitions remain unchanged.")
