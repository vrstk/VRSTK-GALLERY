#!/usr/bin/env python3
"""Local browser QA for the standalone UX wireframe. No app build or CI.
Run from any directory: python docs/ux/prototype/browser_qa.py
Requires Python Playwright and installed browser binaries.
"""
import argparse
import hashlib
import json
from pathlib import Path
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
HTML = HERE / "index.html"
DATA = json.loads((HERE / "qa-paths.json").read_text(encoding="utf-8"))
SIZES = [(320, 640), (360, 800), (412, 915), (768, 1024), (800, 360)]

def git_blob(data):
    return hashlib.sha1(("blob %d\0" % len(data)).encode() + data).hexdigest()

def click(page, label):
    page.locator("#phone").get_by_role("button", name=label, exact=True).first.click(timeout=3000)

def route(page, n):
    actual = page.locator("#screen > small").first.inner_text(timeout=3000)
    assert actual.startswith(f"UX{n:02d} /"), actual

def no_overflow(page):
    return page.evaluate("""() => {
      const root = document.documentElement;
      return root.scrollWidth <= root.clientWidth + 1;
    }""")

def run_case(page, variant, n, steps):
    page.goto(HTML.as_uri(), wait_until="load")
    page.locator("#variant").select_option(variant)
    if n > 2:
        for label in DATA["setup"]:
            click(page, label)
    for label in steps:
        click(page, label)
    route(page, n)
    assert no_overflow(page), "horizontal overflow"

def keyboard_case(page):
    page.goto(HTML.as_uri(), wait_until="load")
    for label in DATA["setup"]:
        click(page, label)
    control = page.locator("#phone").get_by_role("button", name="Фото 1", exact=True).first
    control.focus()
    control.press("Enter")
    route(page, 30)
    assert page.evaluate("document.activeElement === document.querySelector('#screen h2')"), "viewer heading focus"
    page.keyboard.press("Escape")
    route(page, 2)
    assert page.evaluate("document.activeElement === document.querySelector('#screen h2')"), "return heading focus"

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--browser", choices=["all", "chromium", "firefox", "webkit"], default="all")
    parser.add_argument("--chromium-executable", help="Optional installed Chromium executable path")
    parser.add_argument("--output", type=Path, default=Path("browser-qa-report.json"))
    args = parser.parse_args()
    blob = git_blob(HTML.read_bytes())
    if blob != DATA["sourceBlob"]:
        raise SystemExit(f"Snapshot mismatch: expected {DATA['sourceBlob']}, got {blob}.")
    result = {"sourceBlob": blob, "version": DATA["version"], "engines": [],
              "manual_pending": ["real zoom 200%", "visual review", "screen reader/TalkBack", "Android device"]}
    with sync_playwright() as pw:
        for name in (["chromium", "firefox", "webkit"] if args.browser == "all" else [args.browser]):
            engine = {"engine": name, "tests": [], "status": "NOT_RUN"}
            result["engines"].append(engine)
            try:
                opts = {"headless": True}
                if name == "chromium" and args.chromium_executable:
                    opts["executable_path"] = args.chromium_executable
                browser = getattr(pw, name).launch(**opts)
            except Exception as exc:
                engine["reason"] = str(exc)
                continue
            engine["version"] = browser.version
            try:
                for width, height in SIZES:
                    page = browser.new_page(viewport={"width": width, "height": height})
                    errors = []
                    external = []
                    page.on("pageerror", lambda exc: errors.append(str(exc)))
                    page.on("request", lambda req: external.append(req.url) if req.url.startswith(("http://", "https://")) else None)
                    page.route("http://**/*", lambda route: route.abort())
                    page.route("https://**/*", lambda route: route.abort())
                    for variant in ["A", "B"]:
                        for n, steps in DATA["paths"]:
                            entry = {"viewport": [width, height], "variant": variant, "route": f"UX{n:02d}"}
                            errors.clear()
                            external.clear()
                            try:
                                run_case(page, variant, n, steps)
                                assert not errors, errors
                                assert not external, external
                                entry["status"] = "PASS"
                            except Exception as exc:
                                entry.update(status="FAIL", reason=str(exc), errors=list(errors))
                            engine["tests"].append(entry)
                    entry = {"viewport": [width, height], "case": "keyboard_enter_escape_focus"}
                    errors.clear()
                    external.clear()
                    try:
                        keyboard_case(page)
                        assert not errors, errors
                        assert not external, external
                        entry["status"] = "PASS"
                    except Exception as exc:
                        entry.update(status="FAIL", reason=str(exc))
                    engine["tests"].append(entry)
                    page.close()
            finally:
                browser.close()
            engine["status"] = "PASS" if all(t["status"] == "PASS" for t in engine["tests"]) else "FAIL"
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    for engine in result["engines"]:
        print(engine["engine"], engine["status"], sum(t["status"] == "PASS" for t in engine["tests"]), "/", len(engine["tests"]))
    return 0 if all(e["status"] == "PASS" for e in result["engines"]) else 1

if __name__ == "__main__":
    raise SystemExit(main())
