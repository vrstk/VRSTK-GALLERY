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
                     '.viewer-controls','.actions','.navigation','.component-card','.onboard-footer'];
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
  const vertical = [...document.querySelectorAll('.screen')].filter(e =>
      e.getClientRects().length && e.scrollHeight > e.clientHeight + 2).map(e => ({
      route:e.closest('figure')?.dataset.route || e.closest('figure')?.dataset.panel,
      variant:e.closest('figure')?.dataset.variant,theme:e.closest('figure')?.dataset.theme,
      client:e.clientHeight,scroll:e.scrollHeight}));
  // Geometry within each mockup, not the host review viewport (wide frames may scroll).
  const required = [];
  for (const f of document.querySelectorAll('figure[data-route="UX01"],figure[data-route="UX23"]')) {
    if (!f.dataset.width || f.dataset.variant) continue;
    const screen=f.querySelector('.screen'), frame=screen.getBoundingClientRect();
    const nodes=f.dataset.route==='UX01'
      ? [...f.querySelectorAll('.onboard-footer .onboard-actions .control')]
      : [...f.querySelectorAll('.actions .confirm-summary,.actions .button.primary')];
    const visible=nodes.length===2 && nodes.every(e=>{
      const r=e.getBoundingClientRect();
      return r.width>0 && r.height>0 && r.left>=frame.left-1 && r.right<=frame.right+1
        && r.top>=frame.top-1 && r.bottom<=frame.bottom+1
        && (!e.closest('.onboarding') && !e.closest('.body'));
    });
    required.push({route:f.dataset.route,theme:f.dataset.theme,width:f.dataset.width,
      labels:nodes.map(e=>e.textContent.trim()),visible});
  }
  return {root:{client:root.clientWidth,scroll:root.scrollWidth},
          count:document.querySelectorAll('figure').length,bad,vertical,required};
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

FONT_PROBE = """async () => {
  await document.fonts.ready;
  const canvas = document.createElement('canvas');
  canvas.width=1024; canvas.height=100;
  const ctx=canvas.getContext('2d',{willReadFrequently:true});
  const sample='VRSTK Gallery — Кириллица 0123456789';
  function paint(font) {
    ctx.clearRect(0,0,canvas.width,canvas.height);
    ctx.font=font; ctx.fillStyle='#000'; ctx.fillText(sample,4,65);
    const pixels=ctx.getImageData(0,0,canvas.width,canvas.height).data;
    let h=2166136261;
    for(let i=3;i<pixels.length;i+=4) h=Math.imul(h^pixels[i],16777619)>>>0;
    return {hash:h,width:ctx.measureText(sample).width};
  }
  const specs=[['Fira Sans',400],['Fira Sans',500],['Fira Sans',700],
               ['Fira Sans',800],['Fira Code',400]];
  return specs.map(([family,weight])=>{
    const f=weight+' 32px ';
    const a=paint(f+'"'+family+'", serif'), b=paint(f+'"'+family+'", monospace');
    const serif=paint(f+'serif'), mono=paint(f+'monospace');
    return {family,weight,serifFallback:a,monoFallback:b,serif,mono,
      match:a.hash===b.hash && a.hash!==serif.hash && a.hash!==mono.hash};
  });
}"""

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
            entry = {"name":name,"cases":[],"status":"NOT_RUN","fonts":{},"font_probe":[],"font_status":"NOT_RUN"}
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
                            if width==1800 and not entry["font_probe"]:
                                entry["font_probe"] = page.evaluate(FONT_PROBE)
                                print("UI_FONT_PROBE",name,json.dumps(entry["font_probe"],ensure_ascii=False),flush=True)
                            if width==1800 and name=="chromium":
                                entry["fonts"][b["file"]] = actual_fonts(page,context)
                                print("UI_PLATFORM_FONTS",b["file"],json.dumps(entry["fonts"][b["file"]],ensure_ascii=False),flush=True)
                            if width==1800 and args.screenshots:
                                figures = page.locator("figure")
                                for i in range(figures.count()):
                                    f = figures.nth(i)
                                    target = evidence / f"{name}-{Path(b['file']).stem}-{i+1:03d}.png"
                                    f.screenshot(path=str(target))
                            assert g["count"]==b["frames"], "figure count mismatch"
                            assert g["root"]["scroll"]<=g["root"]["client"]+2, "board overflow"
                            assert not g["bad"], "internal horizontal overflow"
                            assert not g["vertical"], "fixed frame vertical overflow"
                            assert all(r["visible"] for r in g["required"]), "required action/summary not visible in frame"
                            if b["file"].startswith("CORE-SCREENS-"):
                                assert len(g["required"])==3, "missing onboarding cases"
                            elif b["file"].startswith("FUNCTIONAL-STORAGE-TRANSFER-"):
                                assert len(g["required"])==6, "missing transfer confirmation cases"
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
    for entry in report["engines"]:
        probes = entry["font_probe"]
        if not probes:
            continue
        okay = len(probes)==5 and all(r["match"] for r in probes)
        if entry["name"]=="chromium":
            observed = {family:[] for family in MANIFEST["fontFamilies"]}
            for sample in entry["fonts"].values():
                for family, rows in sample.items():
                    observed[family].extend(rows)
            okay = okay and len(entry["fonts"])==len(MANIFEST["boards"]) and all(
                rows and all(r["match"] for r in rows) for rows in observed.values())
        entry["font_status"] = "PASS" if okay else "FAIL"
    report["font_status"] = "PASS" if all(e["font_status"]=="PASS" for e in report["engines"]) else "INCOMPLETE_OR_FAIL"
    report["status"] = "PASS" if all(e["status"]=="PASS" for e in report["engines"]) and report["font_status"]=="PASS" else "INCOMPLETE_OR_FAIL"
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    print("font verification:",report["font_status"],flush=True)
    return 0 if report["status"]=="PASS" else 1

if __name__=="__main__":
    raise SystemExit(main())
