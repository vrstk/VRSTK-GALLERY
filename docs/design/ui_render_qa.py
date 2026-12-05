#!/usr/bin/env python3
"""Offline rendering audit for static UI boards; no app, no CI, no network.
Requires Python Playwright, installed browser binaries, and installed Fira fonts.
Run from a checked-out phase-05/ui-design working tree:
  python docs/design/ui_render_qa.py --browser all --output ui-qa/report.json
Add --screenshots for all 452 figures at the wide host viewport per engine.
Use --chromium-executable only with an explicitly installed Chromium.
"""
import argparse
import hashlib
import json
from pathlib import Path
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
MANIFEST = json.loads((HERE / "UI-QA-MANIFEST-v0.4.0.json").read_text(encoding="utf-8"))

def blob(path):
    data = path.read_bytes()
    return hashlib.sha1(("blob %d\0" % len(data)).encode() + data).hexdigest()

GEOMETRY = """() => {
  const root = document.documentElement;
  const selectors = ['.screen','.body','.content','.onboarding','.sheet',
                     '.viewer-controls','.actions','.navigation','.component-card'];
  const bad = [];
  for (const e of document.querySelectorAll(selectors.join(','))) {
    if (!e.getClientRects().length) continue;
    if (e.scrollWidth > e.clientWidth + 2) {
      const f = e.closest('figure');
      bad.push({route:f?.dataset.route || f?.dataset.panel || f?.dataset.component,
                variant:f?.dataset.variant,theme:f?.dataset.theme,width:f?.dataset.width,
                cls:e.className,client:e.clientWidth,scroll:e.scrollWidth});
    }
  }
  return {root:{client:root.clientWidth,scroll:root.scrollWidth},
          count:document.querySelectorAll('figure').length,bad};
}"""

def actual_fonts(page, context):
    # Chromium CDP reports glyph-producing fonts, not merely CSS declarations.
    cdp = context.new_cdp_session(page)
    cdp.send("DOM.enable")
    cdp.send("CSS.enable")
    doc = cdp.send("DOM.getDocument")["root"]["nodeId"]
    out = {}
    for family, selectors in (("Fira Sans", ["h1", "figure strong", ".wordmark"]),
                              ("Fira Code", [".setting .code"])):
        found = []
        for sel in selectors:
            node = cdp.send("DOM.querySelector", {"nodeId": doc, "selector": sel})["nodeId"]
            if not node:
                continue
            fonts = cdp.send("CSS.getPlatformFontsForNode", {"nodeId":node})["fonts"]
            found.append({"selector":sel,"fonts":fonts,
                          "match":any(family.casefold() in f["familyName"].casefold()
                                      and f["glyphCount"] > 0 for f in fonts)})
        if found:
            out[family] = found
    cdp.detach()
    return out

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--browser", choices=["all","chromium","firefox","webkit"],default="all")
    parser.add_argument("--chromium-executable")
    parser.add_argument("--screenshots", action="store_true")
    parser.add_argument("--output", type=Path, default=Path("ui-qa/report.json"))
    args = parser.parse_args()
    args.output.parent.mkdir(parents=True,exist_ok=True)
    evidence = args.output.parent / "screenshots"
    if args.screenshots:
        evidence.mkdir(parents=True,exist_ok=True)
    report = {"version":MANIFEST["version"],"snapshots":MANIFEST["boards"],"engines":[],
              "font_status":"NOT_RUN","manual_pending":["complete visual inspection",
              "actual 200% zoom","text scaling/landscape/insets","touch/TalkBack",
              "rendered contrast and semantic focus","native behavior/real integrations"]}
    for b in MANIFEST["boards"]:
        if blob(HERE / b["file"]) != b["blob"]:
            raise SystemExit("Snapshot mismatch: " + b["file"])
    with sync_playwright() as p:
        engines = ["chromium","firefox","webkit"] if args.browser=="all" else [args.browser]
        for name in engines:
            entry = {"name":name,"cases":[],"status":"NOT_RUN","fonts":{}}
            report["engines"].append(entry)
            try:
                opts = {"headless":True}
                if name=="chromium" and args.chromium_executable:
                    opts["executable_path"] = args.chromium_executable
                browser = getattr(p,name).launch(**opts)
            except Exception as exc:
                entry["blocker"] = str(exc)
                continue
            entry["version"] = browser.version
            try:
                for width,height in MANIFEST["hostViewports"]:
                    context = browser.new_context(viewport={"width":width,"height":height})
                    blocked = []
                    def guard(route):
                        blocked.append(route.request.url)
                        route.abort()
                    context.route("http://**/*",guard)
                    context.route("https://**/*",guard)
                    page = context.new_page()
                    errors = []
                    page.on("pageerror", lambda exc: errors.append(str(exc)))
                    for b in MANIFEST["boards"]:
                        case = {"file":b["file"],"host":[width,height],"status":"FAIL"}
                        entry["cases"].append(case)
                        errors.clear()
                        blocked.clear()
                        try:
                            page.goto((HERE/b["file"]).as_uri(),wait_until="load")
                            page.evaluate("document.fonts.ready")
                            g = page.evaluate(GEOMETRY)
                            case["geometry"] = g
                            assert g["count"]==b["frames"], "figure count mismatch"
                            assert g["root"]["scroll"]<=g["root"]["client"]+2, "board overflow"
                            assert not g["bad"], "internal horizontal overflow"
                            if width==1800 and name=="chromium":
                                entry["fonts"][b["file"]] = actual_fonts(page,context)
                            if width==1800 and args.screenshots:
                                figures = page.locator("figure")
                                for i in range(figures.count()):
                                    f = figures.nth(i)
                                    target = evidence / f"{name}-{Path(b['file']).stem}-{i+1:03d}.png"
                                    f.screenshot(path=str(target))
                            assert not blocked, "unexpected external network"
                            assert not errors, "page error"
                            case["status"]="PASS"
                        except Exception as exc:
                            case["reason"]=str(exc)
                            case["errors"]=list(errors)
                            case["blocked"]=list(blocked)
                            print("UI_QA_FAIL",json.dumps(case,ensure_ascii=False),flush=True)
                    context.close()
                entry["status"]="PASS" if (len(entry["cases"])==len(MANIFEST["boards"])*len(MANIFEST["hostViewports"]) and all(c["status"]=="PASS" for c in entry["cases"])) else "FAIL"
            finally:
                browser.close()
            print(name,entry["status"],sum(c["status"]=="PASS" for c in entry["cases"]),"/",len(entry["cases"]),flush=True)
    chromium = next((e for e in report["engines"] if e["name"]=="chromium"),None)
    if chromium and chromium["fonts"]:
        observed = {family:[] for family in MANIFEST["fontFamilies"]}
        for sample in chromium["fonts"].values():
            for family, rows in sample.items():
                observed[family].extend(rows)
        report["font_status"] = "PASS" if all(rows and all(r["match"] for r in rows) for rows in observed.values()) else "FAIL"
    report["status"] = "PASS" if all(e["status"]=="PASS" for e in report["engines"]) and report["font_status"]=="PASS" else "INCOMPLETE_OR_FAIL"
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    print("font verification:",report["font_status"],flush=True)
    return 0 if report["status"]=="PASS" else 1

if __name__=="__main__":
    raise SystemExit(main())
