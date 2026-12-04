#!/usr/bin/env python3
"""Local browser QA for the standalone UX wireframe. No app build or CI.
Run from any directory: python docs/ux/prototype/browser_qa.py
Requires Python Playwright and installed browser binaries.
"""
import argparse
import os
import hashlib
import json
from pathlib import Path
from playwright.sync_api import sync_playwright

AXE_PATH = os.environ.get('UX_AXE_PATH')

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

def overflow_info(page):
    return page.evaluate("""() => {
      const root = document.documentElement;
      const width = root.clientWidth;
      const offenders = [...document.querySelectorAll('body *')].filter(e => {
        if (!e.getClientRects().length) return false;
        const r = e.getBoundingClientRect();
        return r.right > width + 1 || r.left < -1;
      }).slice(0, 15).map(e => ({
        tag: e.tagName, id: e.id, cls: typeof e.className === 'string' ? e.className : '',
        text: (e.textContent || '').trim().slice(0, 100),
        width: Math.round(e.getBoundingClientRect().width),
        right: Math.round(e.getBoundingClientRect().right),
        scrollWidth: e.scrollWidth, clientWidth: e.clientWidth
      }));
      return {width, scrollWidth: root.scrollWidth, offenders};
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
    geometry = overflow_info(page)
    assert geometry["scrollWidth"] <= geometry["width"] + 1, "horizontal overflow: " + json.dumps(geometry, ensure_ascii=False)
    labels = page.evaluate("""() => [...document.querySelectorAll('#nav button, #bar .brand')].filter(e => e.getClientRects().length).map(e => ({
      text: e.textContent.trim(), width: e.clientWidth, scrollWidth: e.scrollWidth,
      height: e.getBoundingClientRect().height, wrap: getComputedStyle(e).overflowWrap,
      wordBreak: getComputedStyle(e).wordBreak, whiteSpace: getComputedStyle(e).whiteSpace,
      isButton: e.tagName === 'BUTTON'
    }))""")
    invalid = [e for e in labels if e["scrollWidth"] > e["width"] + 1
               or e["wrap"] != "normal" or e["wordBreak"] != "normal"
               or (e["isButton"] and (e["whiteSpace"] != "nowrap" or e["height"] < 48))]
    assert not invalid, "navigation label geometry: " + json.dumps(invalid, ensure_ascii=False)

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
    parser.add_argument('--evidence-dir', type=Path, default=Path('ux-qa-evidence'))
    args = parser.parse_args()
    args.evidence_dir.mkdir(parents=True, exist_ok=True)
    args.output.parent.mkdir(parents=True, exist_ok=True)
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
                                try:
                                    page.screenshot(path=str(args.evidence_dir / f"FAIL-{name}-{width}x{height}-{variant}-UX{n:02d}.png"), full_page=True)
                                except Exception as screenshot_error:
                                    entry["screenshot_error"] = str(screenshot_error)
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
                    for variant in ["A", "B"]:
                        for n in [2, 5, 13, 15, 23, 30, 37, 38, 44]:
                            entry = {"viewport": [width, height], "variant": variant,
                                     "case": "accessibility", "route": f"UX{n:02d}"}
                            errors.clear()
                            external.clear()
                            try:
                                steps = next(steps for target, steps in DATA["paths"] if target == n)
                                run_case(page, variant, n, steps)
                                page.screenshot(path=str(args.evidence_dir / f"{name}-{width}x{height}-{variant}-UX{n:02d}.png"), full_page=True)
                                if not AXE_PATH:
                                    raise RuntimeError("UX_AXE_PATH missing; accessibility not tested")
                                page.add_script_tag(path=AXE_PATH)
                                audit = page.evaluate("""async () => await axe.run(document, {
                                  runOnly: {type: 'tag', values: ['wcag2a','wcag2aa','wcag21a','wcag21aa']}
                                })""")
                                entry["violations"] = [{"id": v["id"], "impact": v["impact"],
                                    "description": v["description"], "nodes": [
                                      {"target": node["target"], "failureSummary": node.get("failureSummary")}
                                      for node in v["nodes"]]} for v in audit["violations"]]
                                assert not errors, errors
                                assert not external, external
                                entry["status"] = "FAIL" if entry["violations"] else "PASS"
                            except Exception as exc:
                                entry.update(status="FAIL", reason=str(exc), errors=list(errors))
                            engine["tests"].append(entry)
                    page.close()
            finally:
                browser.close()
            engine["status"] = "PASS" if all(t["status"] == "PASS" for t in engine["tests"]) else "FAIL"
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    for engine in result["engines"]:
        print(engine["engine"], engine["status"], sum(t["status"] == "PASS" for t in engine["tests"]), "/", len(engine["tests"]), flush=True)
        for t in engine["tests"]:
            if t["status"] != "PASS":
                print("UX_QA_FAIL", json.dumps(t, ensure_ascii=False), flush=True)
        if engine.get("reason"):
            print("UX_QA_BLOCKER", engine["reason"], flush=True)
    return 0 if all(e["status"] == "PASS" for e in result["engines"]) else 1

if __name__ == "__main__":
    raise SystemExit(main())
