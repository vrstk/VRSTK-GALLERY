# VRSTK GALLERY — UI TRACEABILITY v0.4.0
PHASE 05.3 | 2026-12-05 | Projected visual references only, not executed scenarios or passed functional tests.
## Sources
Approved FUNCTIONAL RULES and ACCEPTANCE v1.0, UX COVERAGE and USER FLOWS. 288 baseline route frames from CORE/functional boards; V01–V20 in CRITICAL-STATES-v0.3.0.html and V21–V50 in ADDITIONAL-STATES-v0.4.0.html, each in both themes at 412×892. Settings detail: SETTINGS-DETAIL-v0.4.0.html. All IDs refer to static examples; an ID mapping does not prove complete state coverage or feasibility. U10/U11/U12 and G01–G13 remain open.
## Scenario references (64)
| ID | Approved route | Expected behavior | Representative design references |
|---|---|---|---|
| S01 | UX01→UX18→UX27→UX02 | Отказ/пропуск: пустая доступная галерея; никаких записей в источник. | V01, V02 |
| S02 | UX02→UX27→UX02 | Восстановить индекс и курсор; показать частичный результат, не помечать отсутствующим до подтверждения. | V02 |
| S03 | UX02→UX34→UX07→UX06→UX34 | Исключение только membership, другие альбомы и оригинал остаются. | V12 |
| S04 | UX15→UX18→UX27→UX02 | Последний известный индекс с причиной; reconnect, без массового удаления. | V03, V27, V28 |
| S05 | UX19→UX20→UX21→UX22→UX23→UX24→UX25 | Фиксированный состав и подтверждение до записи; проверка и сверка перед повтором. | V21, V22, V11, V48 |
| S06 | UX16→UX34→UX22→UX23→UX24→UX25 | Ожидание сети, подтверждённый resume либо безопасный повтор; оригинал неизменён. | V08, V25 |
| S07 | UX25→UX26→UX25 | Проверенная копия и подтверждённый сохранённый источник: COPIED_SOURCE_RETAINED; новое решение. | V09 |
| S08 | UX24→UX25→UX26 | Сверка записанного объекта до retry; неизвестное → NEEDS_REVIEW. | V25, V48 |
| S09 | UX02→UX32→UX33 | Объяснить ограничение; явное скачивание при праве; назад в исходную выборку. | V06 |
| S10 | UX34→UX28→UX36→UX47→UX28 | Кэш отдельно от pins и оригиналов; объёмы и последствия перед подтверждением. | V14, V20 |
| S11 | UX05→UX12→UX33→UX34 | Различать доказанное совпадение и сходство; только ручное решение. | V45 |
| S12 | UX35→UX37→UX38→UX30→UX37→UX02→UX13 | Lock закрывает private viewer и stack; нет private выдачи, истории, счётчиков. | V15, V30 |
| S13 | UX01→UX42→UX18→UX27→UX24 | Валидация/staging; переподключение grants, сверка заданий до возобновления. | V17, V33 |
| S14 | UX24→UX43→UX44→UX45→UX24 | Явная загрузка, проверка APK, checkpoint/snapshot, системная установка, сверка миграции. | V19, V34 |
| S15 | UX43→UX44→UX43 | Неподходящий APK блокирует установку; действующие данные остаются. | V18 |
| S16 | UX02→UX04→UX34→UX23→UX25 | Показать допустимые цели и причины пропусков без раскрытия private; фиксированный состав. | V47 |
| N01 | UX01→UX02 | Отказ: пустой экран, выбрать другой корень; файлы не затронуты. | V01 |
| N02 | UX27→UX02→UX27 | PARTIAL; продолжить/обновить; не false missing. | V02 |
| N03 | UX02→UX30→UX33 | Placeholder, свойства, повтор без изменения оригинала. | V05, V50 |
| N04 | UX18→UX27→UX25 | AUTH_REQUIRED/PERMISSION_DENIED; reconnect, индекс не очищать. | V03, V27 |
| N05 | UX18→UX16 | Read-only/unsupported с объяснением; не обещать OAuth. | UX16, UX18 |
| N06 | UX25→UX26 / UX32 | Безопасный повтор после сверки либо явный download-to-play; no fake resume. | V06, V23, V48 |
| N07 | UX20→UX21 | PARTIAL preview; завершить перечисление либо отдельный подтверждённый пакет. | V21 |
| N08 | UX21→UX22→UX17 | Недопустимый путь/имя: блок, изменить/пропустить. | V22, V46; UX17 |
| N09 | UX23→UX26→UX25 | ASK/KEEP_BOTH/SKIP; нет silent overwrite. | V11 |
| N10 | UX25 | WAITING_NETWORK; только подтверждённые bytes. | V08 |
| N11 | UX25 | RETRYABLE_ERROR; bounded retry и Retry-After. | V23 |
| N12 | UX25→UX47 | WAITING_SPACE; допустимое освобождение места с отдельным согласием. | V24, V20 |
| N13 | UX25→UX26 | Reconcile; NEEDS_REVIEW при неизвестном результате. | V48 |
| N14 | UX25→UX26 | При проверенной копии и подтверждённо оставшемся источнике — retained; без удаления. | V09 |
| N15 | UX25→UX26 | V1: issues для copy; не удалять источник move. | UX25, V09 |
| N16 | UX25→UX26 | Потерянный lease: сверка, без конкурирующей записи. | V25 |
| N17 | UX25 | Cancel прекращает новые операции; сверка начатых, фактический отчёт. | V26 |
| N18 | UX24→UX25 | Durable recovery при доступном запуске; не обещать непрерывную работу. | V25 |
| N19 | UX09 | Ручная коррекция/отклонение; override сохраняется. | UX09 |
| N20 | UX32→UX33→UX34→UX22→UX23 | Seek недоступен; явная загрузка, не скрытая. | V06, V49 |
| N21 | UX38→UX37→UX02 | Немедленно прекратить private выдачу, safe pause, без утечки. | V15, V30 |
| N22 | UX37→UX42 | Неверный секрет: отказ; только проверенный recovery. | V29 |
| N23 | UX42 | Невалидный архив: reject before commit. | V31 |
| N24 | UX42 | Недостаток места/сбой: staging/rollback до commit; после commit проверенная recovery. | V32 |
| N25 | UX42→UX18→UX25 | Reconnect grants и сверка; без удаления источника. | V33 |
| N26 | UX36→UX47→UX28 | Удалить только выбранный cache; pins и originals остаются. | V14, V20 |
| N27 | UX36→UX25 | Применить сетевые/конкурентные параметры на safe checkpoint. | V40 |
| N28 | UX44→UX43 | Reject signature/digest/package/version, не открывать installer. | V18 |
| N29 | UX44→UX43 | Cancel installer: не установлено, явный повтор. | V34 |
| N30 | UX44→UX40 / UX25 | Блокировать установку при отсутствии snapshot/checkpoint. | V35; UX44 |
| N31 | UX45 | Recovery вместо silent reset; показать диагностируемую проблему. | UX45 |
| N32 | UX05→UX06 / UX13 | Фильтр private до счётчиков/превью; не показывать скрытые элементы. | V15, V30; UX05, UX13 |
| N33 | UX16→UX34→UX26 | Изменившийся состав рекурсии: остановка и новое подтверждение. | V37, V48 |
| N34 | UX06→UX34→UX05 | Удалить только контейнер и связи; оригиналы нетронуты. | V38 |
| N35 | UX43 | Нет совместимого upgrade; не понижать версию. | V36 |
| N36 | UX40→UX42→UX25 | Безопасный checkpoint или блок restore. | V17, V32; UX42 |
| N37 | UX25→UX26 / UX38→UX37 | Не начинать новое удаление; сверить начатое, неизвестное → review. | V26, V30, V48 |
| N38 | UX25 | Все skipped — issues; допустимые оставшиеся items продолжаются. | V39 |
| N39 | UX42 | Preview исключённых областей; блокировать замену, если сохранность не доказана. | UX42, V17 |
| N40 | UX36→UX44 | ST32 off не отменяет обязательный snapshot/checkpoint; блок установки. | V35 |
| N41 | UX18→UX27→UX02 | Различать identity; не выдавать предыдущий кэш без права. | V28 |
| N42 | UX06→UX34→UX48 | Фиксированный разрешённый состав, share cancel не означает отправку. | V41, V47 |
| N43 | UX48 | TalkBack, крупный текст, поворот, альтернативы жестам/цвету; G13 pending. | UX48; component plan (manual pending) |
| N44 | UX16→UX23→UX25→UX26 | Новый файл вне плана остаётся, непустая исходная папка не удаляется. | V42 |
| N45 | UX21→UX23 | Неизвестный состав требует завершения enumeration или отдельного пакета; неизвестный размер допустим. | V21 |
| N46 | UX25→UX26 | Unknown create/finalize сохраняет NEEDS_REVIEW до подтверждённой сверки. | V48 |
| N47 | UX36→UX10 / UX32 | История и позиция независимы; раздельная очистка. | V43, V44 |
| N48 | UX12→UX33→UX34 | V0/V1 или визуальное сходство не доказывают точный дубль; без удаления. | V45 |
## Context actions (19)
| ID | Approved action | UX mapping | Representative state/design reference |
|---|---|---|---|
| AC01 | Открыть/просмотреть | UX30, UX32 | V05/V06/V50 |
| AC02 | Свойства | UX33 | UX33 |
| AC03 | Избранное/снять | UX34, UX08 | UX08/UX34 |
| AC04 | Добавить в альбом | UX34, UX07 | UX06/UX07 |
| AC05 | Исключить из альбома | UX34, UX06 | V12 |
| AC06 | Теги/метаданные | UX09, UX33 | UX09 |
| AC07 | Изменить обложку/порядок | UX07, UX06 | UX06/UX07 |
| AC08 | Переименовать | UX17, UX09 | V46/UX09 |
| AC09 | Копировать физически | UX34, UX22, UX23 | UX23/V49 |
| AC10 | Переместить физически | UX34, UX22, UX23 | V07/V09/V42 |
| AC11 | Скачать/сохранить в выбранное место | UX34, UX22, UX23 | V49 (album export OPTION) |
| AC12 | Передать файл через системное действие | UX34, UX48 | V41 |
| AC13 | Закрепить офлайн | UX34, UX28 | UX28 (pin confirmation detail still needed) |
| AC14 | Убрать офлайн-копию | UX28, UX34 | V14 |
| AC15 | Удалить физическое расположение | UX34, UX26 | V13/V37/V48 |
| AC16 | Удалить виртуальный контейнер | UX06, UX34 | V38 |
| AC17 | Восстановить из корзины | UX29, UX34 | UX29 (conditional) |
| AC18 | Поместить в защищённую область | UX39, UX37 | V15/V16/V29 |
| AC19 | Изменить правила подборки | UX11 | UX11 |
## Settings and policies (34)
| ID | Parameter | Default (exact approved source) | UX mapping | Detail panel |
|---|---|---|---|---|
| ST01 | Тема | Системная | UX36 | P1 |
| ST02 | Язык | Русский | UX36 | P1 |
| ST03 | Вид галереи | Сетка | UX03, UX36 | P1 |
| ST04 | Плотность сетки | Авто | UX03, UX36 | P1 |
| ST05 | Сортировка галереи | Дата импорта, новые сначала | UX03, UX36 | P1 |
| ST06 | Сортировка файлов | Имя А–Я | UX03, UX36 | P1 |
| ST07 | Медиафильтр | Все | UX02, UX36 | P1 |
| ST08 | История | Выкл. | UX10, UX36 | P2 |
| ST09 | Запоминание позиции видео | Выкл. | UX32, UX36 | P2 |
| ST10 | Интервал слайд-шоу | 5 секунд | UX31, UX36 | P2 |
| ST11 | Слайд-шоу в конце | Остановить | UX31, UX36 | P2 |
| ST12 | Сетевые массовые передачи | Только Wi-Fi | UX36, UX25 | P3 |
| ST13 | Параллельные файлы | 2 | UX36, UX25 | P3 |
| ST14 | Повторы временных ошибок | До 3 автоматических попыток после исходной | UX36, UX25 | P3 |
| ST15 | Конфликт имени | Спросить | UX23, UX26, UX36 | P3 |
| ST16 | Именование импорта | Исходные имена | UX21, UX36 | P3 |
| ST17 | Первичное сканирование | Read-only после выбора root | UX18, UX27, UX36 | P3 |
| ST18 | Автоматическое обновление индекса | При открытии, если есть безопасный delta/нужна scoped проверка | UX27, UX36 | P3 |
| ST19 | Кэш миниатюр/просмотра | Автоматический лимит, верхняя граница уточняется | UX47, UX36 | P3 |
| ST20 | Офлайн-файлы | Только вручную | UX28, UX36 | P3 |
| ST21 | Локальный анализ | Выкл. | UX36, UX09 | P4 |
| ST22 | Автоудаление дубликатов | Недоступно | UX12, UX36 | P4 |
| ST23 | VAULT | Не настроен | UX37, UX36 | P4 |
| ST24 | Блокировка при уходе из приложения | Вкл. после setup | UX37, UX36 | P6 (after unlock) |
| ST25 | Таймаут бездействия VAULT | 1 минута | UX37, UX36 | P6 (after unlock) |
| ST26 | Приватные превью/уведомления/логи | Не раскрывать | UX38, UX36 | P6 (after unlock) |
| ST27 | Backup | Ручной | UX40, UX36 | P5 |
| ST28 | Состав backup | Метаданные/настройки/журнал | UX41, UX36 | P5 |
| ST29 | Проверка обновлений | Вкл. | UX43, UX36 | P5 |
| ST30 | Уведомления об обновлении | Вкл., при системном разрешении | UX43, UX36 | P5 |
| ST31 | Загрузка APK | Только по явному действию, Wi-Fi по умолчанию | UX44, UX36 | P5 |
| ST32 | Backup перед обновлением | Вкл. | UX44, UX36 | P5 |
| ST33 | Канал обновлений | Stable | UX43, UX36 | P5 |
| ST34 | Диагностика | Локальная, экспорт вручную | UX46, UX36 | P5 |
## Boundaries
All 64 scenarios, 19 actions, 34 settings are mapped, not all outcomes rendered exhaustively. Specifically N43 remains manual/native; N32 and S12 require actual scope and privacy verification; all destructive/restore/installer scenarios require runtime evidence. Pending visuals: pin confirmation, all applicable eligibility/denial/mixed states, actual focus/pressed states, landscape/wide layouts, text scaling, complete per-setting editing dialogs as applicable, and real Fira font rendering. OPTION stays OPTION, capability COND stays conditional. No change to approved defaults. 
