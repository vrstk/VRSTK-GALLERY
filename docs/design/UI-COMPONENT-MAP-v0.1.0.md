# VRSTK GALLERY — UI COMPONENT MAP v0.1.0
PHASE 05.0 | 2026-12-05 | Proposed visual component inventory, not implementation or completed mocks.
Basis: UX APPROVAL v1.0, SCREEN MAP, UX COVERAGE and USER FLOWS. Component IDs are design-only; no new functional requirements. For each component later prepare light/dark, normal, focus, pressed, disabled/blocked reason, loading/error/empty as applicable. Meaning and conditions remain in FUNCTIONAL RULES; conditional capabilities are not automatically exposed. Native OS flows are specified at boundary, not redrawn as fake OS controls.
## Inventory (26)
| ID | Component | Required visual variants / contracts |
|---|---|---|
| C01 | App bar / context toolbar | Title, back, downloads/menu, public count; selection variant; overflow |
| C02 | Navigation B | 4 labelled destinations, selected/unselected/focus; no private data |
| C03 | Add / extended FAB | Label, icon, pressed/focus; separate action, never a tab |
| C04 | Buttons | Primary, secondary, text, icon, destructive; pressed, disabled, busy, focus |
| C05 | Media tile and placeholder | Photo/video/GIF, loading/error/locked/no access, duration, selection; no leak |
| C06 | Album / collection card | Cover, name, count, virtual membership; unavailable entry |
| C07 | File / folder / location row | Icon, Unicode name, full details, capability, revision, selection |
| C08 | Search field / category | Query, clear, result categories, loading/empty, focus |
| C09 | Filter chip / segmented choice | Selected indicator + label; All/Photo/Video/GIF; constraints |
| C10 | Form field and validation | Label/help, error, disabled/read-only, keyboard, explicit save |
| C11 | Bottom sheet / menu | Title, safe dismiss, scrolling, focus, action grouping |
| C12 | Confirm / alert dialog | Explicit scope and consequences, destructive vs safe, cancel, busy |
| C13 | Selection toolbar | Count permitted, deselect, mixed-capability reasons, fixed manifest |
| C14 | Connection / storage card | Source, identity, status, last known, capability, reconnect |
| C15 | State message / banner | Empty/stale/offline/auth/error/unknown/partial; icon, copy, action |
| C16 | Progress indicator | Confirmed total vs indeterminate; numeric bytes and phase |
| C17 | Transfer job / item row | State, phase, confirmed progress, retry/review, partial result |
| C18 | Evidence / metadata panel | Provenance, physical location, verification level, expand/copy |
| C19 | Viewer and playback controls | Media, safe backdrop, position/count, explicit controls; fallback |
| C20 | Settings row / toggle | Independent controls; policy read-only, scope and default |
| C21 | VAULT gate / scope indicator | No default PIN; lock/unlock/recovery; isolated counts and surfaces |
| C22 | Backup / update summary | Version, manifest, compatibility, checkpoint/snapshot, result |
| C23 | Breadcrumb / path picker | Allowed hierarchy, read-only and invalid destination |
| C24 | System transition / focus pattern | Permission picker, share, installer, returned state; not simulated OS |
| C25 | Feedback / snackbar | Confirmed outcome, partial/unknown, no misleading success; nonessential transient feedback |
| C26 | Responsive list / grid | Adaptive columns and rows, focus order, scrolling, safe insets |
## Screen plan (48)
| UX | Screen | Design components |
|---|---|---|
| UX01 | Первый запуск | C01, C04, C10, C14, C15, C24 |
| UX02 | Галерея | C01, C02, C03, C05, C09, C13, C15, C26 |
| UX03 | Вид и сортировка | C04, C09, C11, C20 |
| UX04 | Массовый выбор | C01, C04, C05, C07, C12, C13 |
| UX05 | Альбомы | C01, C02, C03, C06, C07, C15, C26 |
| UX06 | Альбом / коллекция | C01, C05, C06, C11, C13, C15, C26 |
| UX07 | Создание и редактор альбома | C01, C04, C06, C10, C12 |
| UX08 | Избранное | C01, C05, C06, C11, C15, C26 |
| UX09 | Теги и метаданные | C01, C04, C08, C09, C10, C18 |
| UX10 | История | C01, C05, C15, C20, C26 |
| UX11 | Умные альбомы и правила | C01, C04, C09, C10, C15, C26 |
| UX12 | Дубликаты и похожие | C01, C05, C12, C18, C26 |
| UX13 | Поиск | C01, C02, C03, C05, C06, C08, C09, C15, C26 |
| UX14 | Фильтры поиска | C04, C09, C10, C11 |
| UX15 | Файлы / хранилища | C01, C02, C03, C07, C14, C15, C26 |
| UX16 | Физическая папка | C01, C07, C11, C13, C15, C23, C26 |
| UX17 | Создать папку / переименовать | C01, C04, C10, C12, C23 |
| UX18 | Управление подключениями | C01, C04, C10, C14, C15, C24 |
| UX19 | Добавить | C03, C04, C11, C14 |
| UX20 | Источник импорта | C01, C04, C10, C14, C15, C24 |
| UX21 | Предпросмотр импорта | C01, C04, C05, C07, C10, C15, C18, C26 |
| UX22 | Выбор назначения | C01, C04, C07, C14, C15, C23 |
| UX23 | План передачи / подтверждение | C01, C04, C09, C12, C13, C15, C18 |
| UX24 | Загрузки | C01, C09, C15, C16, C17, C26 |
| UX25 | Детали задания | C01, C04, C15, C16, C17, C18 |
| UX26 | Конфликт / требуется проверка | C04, C11, C12, C15, C17, C18 |
| UX27 | Индексация и состояние корня | C01, C04, C14, C15, C16 |
| UX28 | Офлайн-файлы | C01, C04, C07, C12, C15, C18, C26 |
| UX29 | Корзина | C01, C04, C07, C12, C15, C26 |
| UX30 | Просмотр фото/GIF | C04, C05, C15, C18, C19, C24 |
| UX31 | Слайд-шоу | C04, C09, C19, C20 |
| UX32 | Видеоплеер | C04, C15, C16, C19, C24 |
| UX33 | Сведения и расположения | C07, C11, C18, C23 |
| UX34 | Контекстные действия / подтверждения | C04, C11, C12, C13, C15, C18, C24, C25 |
| UX35 | Меню приложения | C04, C11, C20 |
| UX36 | Настройки | C01, C09, C10, C11, C12, C20 |
| UX37 | Настройка / разблокировка VAULT | C01, C04, C10, C15, C21, C24 |
| UX38 | Защищённое пространство | C01, C03, C05, C06, C07, C08, C15, C19, C21, C26 |
| UX39 | Поместить / экспортировать из VAULT | C01, C04, C10, C12, C18, C21, C23 |
| UX40 | Резервные копии | C01, C04, C15, C22, C26 |
| UX41 | Создание резервной копии | C01, C04, C10, C12, C22, C23 |
| UX42 | Восстановление | C01, C04, C12, C15, C16, C18, C22, C24 |
| UX43 | Обновления | C01, C04, C15, C22 |
| UX44 | Скачивание и установка APK | C01, C04, C12, C15, C16, C22, C24 |
| UX45 | Восстановление после обновления | C01, C04, C15, C16, C22 |
| UX46 | О приложении / диагностика | C01, C04, C07, C18, C24 |
| UX47 | Очистка и сброс | C04, C11, C12, C15, C20, C25 |
| UX48 | Общие состояния и системные переходы | C04, C12, C15, C16, C24, C25 |
## Acceptance checklist
- Every route and applicable state gets light/dark mock or shared component reference; record any deliberate variant or conditional omission.
- Preserve navigation B; do not make new sections, actions, setting defaults, data scope or fallback assumptions. C01/C02/C03 adapt safely with text scale and system insets.
- Verify contrast for actual combinations/overlays, focus, touch targets, Russian text and Unicode names; private data masked before render. Distinguish virtual/physical, error/unknown/partial, destructive confirmation and system transitions.
- Priority 05.1: UX01/02/05/13/15/19/30/32; then 05.2 remaining functional clusters and 05.3 cross-route review. All 48 mappings verified structurally, 26 components used. No assertion of rendered or native QA; open gates preserved.
