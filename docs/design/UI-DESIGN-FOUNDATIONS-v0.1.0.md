# VRSTK GALLERY — UI DESIGN FOUNDATIONS v0.1.0
PHASE 05.0 | 2026-12-05 | Candidate design foundations, not approved visual design.
## 1. Immutable inputs
UX approval: [UX APPROVAL v1.0](../ux/UX-APPROVAL-v1.0.md); UI inherits UX DESIGN/ACCEPTANCE v1.0, 93 F / 19 AC / 34 ST / 48 UX / 64 S/N. Navigation B is approved. UX prototype v0.5.3 (blob e36ac617df2f37610a81b0a0168ef5fdd90891ad, QA #9 PASS 1725/1725) is behavioral baseline, frozen. Design does not add functions or change priorities/settings. Use aggregate REFERENCE REVIEW of 76 screenshots; originals not re-opened. All sample assets neutral; no personal images.
## 2. Visual direction
VRSTK technological minimalism, calm information hierarchy, yellow only for primary action/selected emphasis. Content is the focus: no decorative gradients, excessive shadows or unnecessary badges. Brand primitives #09090B (base dark), #18181B (graphite), #A1A1AA (gray), #FAFAFA (off-white), #FACC15 (accent). Fira Sans 800 wordmark, 700 major headings, 400 body; 500 labels; Fira Code for hashes/technical identifiers, not normal filenames or paragraphs. Material 3 as component and behavior candidate, not final SDK commitment. UI in Russian; product name remains VRSTK GALLERY. No logo artwork or app icon finalization here.
## 3. Themes and tokens
[UI TOKENS v0.1.0](UI-TOKENS-v0.1.0.json) is machine-readable proposal; [contrast audit](UI-CONTRAST-AUDIT-v0.1.0.md) covers 80 role pairs (80 meet selected thresholds). ST01 system by default; light and dark explicit alternatives. System means matching device theme, no automatic wallpaper recoloring by default (proposal); preserve media color; never reset active job, filters, selection or scroll on theme change. Yellow is NOT readable text on white (1.47:1); light uses dark amber for links and focus, outline primary button, dark text on yellow. Semantic error/warning/success/info colors serve status only; pair icon + label + action, not color alone. Disabled state must explain relevant constraint and preserve legibility. Private viewer neutral dark background independent of theme; ordinary viewer media backdrop may be neutral dark in both themes; controls need verified overlay contrast. Distinguish ordinary viewer and VAULT by explicit scope label and lock, not color alone.
## 4. Typography and geometry
| Style | sp / line sp | Weight |
|---|---|---|
| Wordmark | 24 / design line | 800 |
| Display | 32 / 40 | 700 |
| Screen heading | 24 / 32 | 700 |
| Section title | 20 / 28 | 500 |
| Body | 16 / 24 | 400 |
| Secondary | 14 / 20 | 400 |
| Control label | 14 / 20 | 500 |
| Nav label | 12 / 16 | 500 |
| Caption | 12 / 16 | 400 |
| Technical | 12 / 18 | 400 (Fira Code) |
Use scaled sp, not fixed pixel text. Verify Cyrillic/Latin, mixed Unicode filenames, glyph metrics, real Fira Sans/Fira Code weight files and license before visual freeze. No font files embedded or distributed here. Browser fallback isn't a successful font verification. Do not truncate consequences/errors/identity; long physical paths can collapse with explicit expand/copy; full names in properties.
Spacing rhythm 4dp (0/4/8/12/16/20/24/32/40/48/64); compact padding 16dp, expanded 24dp; cards 12–16dp radius, sheet 24dp; icons 24dp with 48dp touch targets, primary Add min 56dp. App bar min 64dp, nav min 80dp, both may expand with text. DP/SP design targets, not equivalence to web px. Avoid fixed content heights; respect system insets and keyboard, long text and orientation.
## 5. Adaptive navigation and gallery
B: four labelled destinations Галерея, Альбомы, Поиск, Файлы. Separate Add (extended FAB candidate, text label and accessible alternative entry), above navigation/system insets; avoid obscuring content and list last row. Selected destination uses icon, label and container indicator. Toolbar title, context, Downloads + Menu, public counters only; selection mode replaces context toolbar, not permanent new destination. Viewer, sheets, picker, confirmations and isolated VAULT hide ordinary navigation when appropriate. Keep per-root stack and logical anchor. 
| Width class (proposal) | Layout | Grid initial auto target |
|---|---|---|
| compact <600dp | Single column, bottom navigation | 3 columns, reduce if tile <96dp |
| medium 600–839dp | Single or two pane only where useful | 4 columns |
| expanded >=840dp | Candidate rail and list/detail if context safe | 6 columns |
These are adaptive design proposals; actual width minus inset/padding/rail determines fit. 4dp tile gap, minimum 96dp target in grid, manual density only OPTION. ST03 grid, ST04 auto, ST05 import date newest first; file sorting ST06 name А–Я. Do not enforce column count if insufficient room; at 320dp with 16dp margins and 4dp gaps, three tiles = 93.3dp, use two. At larger font size, use flexible rows/vertical stacking, alternate Add and menu entry, no clipped labels or forced one-line navigation. Wide/pane layouts need independent privacy and focus review. 
## 6. Media and interaction
Neutral placeholders while decoding, clear type/duration/status overlay; meaningful label and access/scope before preview, no private previews or counters public. Gallery tiles show media, file lists show physical location/name/size and capability; album cards represent virtual containers. Context actions and confirmations distinguish membership, container, location, cache, pin. Use shared component inventory, and no new destructive shortcut. Progress determinate only for confirmed totals; unknown indeterminate. Separate partial result, stale, permission, error, NEEDS_REVIEW and terminal outcomes. Do not hide warning under disabled button alone. 
## 7. Motion and accessibility
120/200/300ms proposals for local state/transition/emphasis; reduced motion removes nonessential animation, no autoplay decoration. Screen reader names/roles, reading order, visible focus (2dp design target, contrasting adjacent surfaces, dual ring if needed), focus on modal heading/restore, text labels alongside status, alternate gestures, no rely on color. Verify real text scaling 200%, font weight, touch, rotation, screen reader and system UI boundaries. UX U10/U11/U12 and architecture G01–G13 remain open. No accessibility certification.
## 8. Deliverables and gate
Component inventory and 48-route plan in UI-COMPONENT-MAP-v0.1.0.md; static STYLE-BOARD-v0.1.0.html illustrates only design roles, not a clickable app, browser test or final mockup. Proposed 05.1: core screen mockups (UX01/02/05/13/15/19/30/32), light/dark and widths. 05.2: transfers, storage, confirmations, VAULT, backup/update/settings and other routes. 05.3: all 48 routes/states, accessibility/visual audit, final UI DESIGN v1.0 for owner approval. These subdivisions proposed for planning; no app development until UI/technical approval and explicit authorization. Main, UX baseline, other repositories, Android code, APK and publication untouched.
