#!/usr/bin/env bash
set -euo pipefail
node --check app.js
python3 -m json.tool manifest.webmanifest >/dev/null
python3 - <<'PY'
from pathlib import Path
html = Path("index.html").read_text()
js = Path("app.js").read_text()
required = ["token-input", "connect-button", "create-button", "spaces-list"]
for item in required:
    assert item in html, f"Missing UI element: {item}"
for endpoint in ["/user", "/user/codespaces", "/codespaces"]:
    assert endpoint in js, f"Missing API integration: {endpoint}"
assert "localStorage" not in js and "sessionStorage" not in js, "Token must not be persisted"
print("Cloud Studio validation passed.")
PY
