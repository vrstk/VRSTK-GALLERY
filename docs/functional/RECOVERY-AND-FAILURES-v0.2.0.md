# Failure, recovery and cross-module acceptance v0.2.0
PHASE 03.1 | проект. F/T исходной спецификации сохранены; Nxx — новые сценарии будущей проверки, не результаты. G01–G13 PENDING.
## 1. Ошибки и пользовательское действие
| ID | Событие | Безопасное состояние / действие пользователя | Проверяемый результат | F |
|---|---|---|---|---|
| N01 | Отказ root grant при первом запуске | EMPTY / выбор другого корня | приложение доступно, исходники нетронуты | F01-01,F04-01 |
| N02 | Сканирование прервано на середине | PARTIAL / продолжить или обновить | сохранён индекс, нет false missing | F01-04,F01-07,F04-05 |
| N03 | Повреждённое превью или неизвестный формат | placeholder / повтор, свойства | UI не падает, файл не изменён | F01-05,F08-07 |
| N04 | Отозвано облачное право | AUTH_REQUIRED или PERMISSION_DENIED / reconnect | не очищать индекс и связи, нет unauthorized write | F04-04,F06-07 |
| N05 | Drive SAF не даёт tree/write | объяснение read-only/unsupported | не обещать full access, OAuth лишь после согласия | F04-02 |
| N06 | Mail WebDAV не поддерживает resume/seek | безопасный повтор item или download fallback | нет ложного resume, не удалён источник | F04-03,F04-06,F06-05 |
| N07 | Размер/состав импортируемого набора неизвестен | PARTIAL preview / завершить enumeration | нет молчаливых новых целей | F05-02,F05-03 |
| N08 | Имя выходит из root или конфликтует | validation error / изменить/пропустить | вне root нет записи | F03-06,F05-04 |
| N09 | Дубликат имени, разные байты | ASK / KEEP_BOTH/SKIP | нет перезаписи и ложного тождества | F06-08,F07-03 |
| N10 | Сеть оборвана после части bytes | WAITING_NETWORK / resume | checkpoint только подтверждённых данных | F06-05,F06-07 |
| N11 | 429 или временная ошибка сервера | RETRYABLE_ERROR / bounded retry | соблюдается Retry-After, нет бесконечного цикла | F06-07 |
| N12 | Нет места при загрузке | WAITING_SPACE / выбрать допустимое решение | originals нетронуты, partial не complete | F06-07,F06-11 |
| N13 | Crash после finalize, до index | reconcile / NEEDS_REVIEW при неизвестности | не создаётся лишняя копия | F06-06 |
| N14 | Изменение revision перед MOVE delete | COPIED_SOURCE_RETAINED при проверенной копии | исходник не удалён | F06-04 |
| N15 | V1 size-only, destination существует | COMPLETED_WITH_ISSUES для copy; source retained для move | недостаточная проверка не зелёный успех | F06-03,F06-04,F06-09 |
| N16 | Потерян lease, старый worker мог писать | safe reconciliation / review | нет конкурентной записи и blind retry | F06-06 |
| N17 | Отмена после завершения части файлов | CANCELED с отчётом | оставшиеся не обработаны; уже сохранённые перечислены | F06-05,F06-09 |
| N18 | Force-stop/reboot | durable recovery при разрешённом запуске | очередь не потеряна, непрерывная работа не обещана | F06-06,F06-10 |
| N19 | Ошибочный авто-тег | пользователь исправляет/отклоняет | новый анализ не перезаписывает override | F07-07 |
| N20 | Облачное видео без seek | ограничение / явный download-to-play | нет скрытой полной загрузки | F08-05 |
| N21 | VAULT блокируется во время private viewer/job | закрыть viewer, safe pause private job | нет private preview/counter/log в public | F09-02,F09-04,F09-06 |
| N22 | Потерян ключ или неверный recovery secret | отказ / проверенный recovery | нет обещания обхода и нет разрушения vault | F09-07,F10-03 |
| N23 | Повреждённый архив или несовместимая schema | reject before commit | исходная DB сохранена | F10-04,F10-05 |
| N24 | Сбой/нехватка места во время restore | safe rollback/staging | старая БД сохранена, задачи не стартуют вслепую | F10-05,F10-06 |
| N25 | Reinstall, grants отсутствуют | reconnect и сверка | нет автоматического удаления источников | F10-06 |
| N26 | Очистка cache при наличии pinned media | очистить только выбранную категорию | pins/originals/альбомы не затронуты | F11-04 |
| N27 | Изменение сети или concurrency при работе | применить на safe checkpoint | нет повреждённых transfers | F11-03,F06-11 |
| N28 | Неверная подпись/digest/package/version APK | reject | установщик не вызван | F12-04 |
| N29 | Cancel system installer | not installed / retry по выбору | старая версия и данные сохранены | F12-06 |
| N30 | Не удалось создать обязательный backup или checkpoint | block install / исправить причину | обновление не начато | F12-05 |
| N31 | Ошибка миграции после upgrade | recovery, не silent reset | данные и диагностируемое состояние сохранены согласно проверенной процедуре | F12-07 |
| N32 | В публичной выборке смешаны private ссылки/обложки | скрыть до выдачи | ни счётчик, ни preview не раскрывают private scope | F09-04,F02-03 |
| N33 | Рекурсивное удаление папки, состав изменился | stop/reconfirm | новые цели не удалены без согласия | F03-04,F01-06 |
| N34 | Альбом удалён при отсутствии оригинала | удалены только связи контейнера | другие альбомы и файлы не затронуты | F02-01,F02-07 |
| N35 | Пользователь меняет канал на более старый stable | показать отсутствие совместимого upgrade | нет silent downgrade | F12-08 |
| N36 | Восстановление при активной передаче | safe checkpoint или отказ restore | нет гонки между snapshot и mutation | F10-01,F10-05,F06-06 |
## 2. VAULT functional lifecycle
NOT_CONFIGURED → setup (явный выбор механизма, без default PIN) → LOCKED → UNLOCKED после валидной авторизации → LOCKED вручную/таймаут/политика background. Failed unlock не меняет содержимое; throttling и метод восстановления определяются G10. При lock приватные UI/search/count/cache/export закрыты; выполняемые операции достигают безопасной точки и приостанавливаются; не раскрывать их названия в публичной очереди. Никакой автоматической расшифровки во внешнюю папку. Hide ≠ locked access ≠ encrypted storage. Экспорт — отдельное подтверждение назначения и предупреждение о внешней незашифрованной копии. Закрытие UI не стирает уже явно экспортированную копию. Реальное шифрование, ключи и portable recovery требуют G10/G08.
## 3. BACKUP functional lifecycle
PREVIEW → SNAPSHOT → WRITE_STAGING → VERIFY → FINALIZE → SUCCESS; alternatives CANCELED/FAILED/NEEDS_REVIEW. Restore: SELECT → VALIDATE → PREVIEW_REPLACEMENT → CHECKPOINT_JOBS → RESTORE_STAGING → COMMIT → RECONNECT/RECONCILE → READY. Предлагается для v1 восстановление замены локальной библиотеки после preview и явного подтверждения, без автоматического merge двух баз; merge отдельное расширение. Перед commit сохранить прежнее состояние, проверить совместимость, целостность/аутентичность, ссылки и свободное место. Ошибки до commit не затрагивают текущую библиотеку; восстановление после commit требует проверенной recovery процедуры G08. При restore не считать старые destructive approvals действительными. Archive без проверенной private encryption не включает private data; нельзя экспортировать их открытым текстом. Отдельно выбрать историю/медиа. Полная переустановка может потребовать заново предоставить доступ к корням.
## 4. UPDATE functional lifecycle
IDLE → CHECKING → CURRENT/AVAILABLE/INCOMPATIBLE/OFFLINE/ERROR. AVAILABLE → явный DOWNLOAD → VERIFY → READY_TO_INSTALL → PREFLIGHT/CHECKPOINT/BACKUP → SYSTEM_INSTALLER → INSTALLED_PENDING_MIGRATION → MIGRATE/RECONCILE → SUCCESS. Альтернативы: CANCELED/FAILED/RECOVERY_REQUIRED; итог установки проверяется по фактической версии. Не доверять одному digest из того же источника; signer/lineage, package, monotonic versionCode, compatibility и доверенная metadata обязательны. До system installer при любой ошибке не заменять версию. После успешной установки не гарантировать downgrade; recovery только проверенным способом. Store-specific flow при соответствующем канале. Автопроверка не автоскачивание или автоустановка. G09 pending.
## 5. Дополнительная проверка
N01–N36 дополняют 16 S и 90 T; не заменяют их. Во всех сценариях тестировать обычную/защищённую область, актуальные grants и benign fixtures, где применимо. Для неполных результатов указывать last known state, действия и причину. Для ошибочных операций проверить отсутствие непредусмотренных изменений байтов, имён и связей. При блокирующей технической неопределённости в PHASE 06 — согласовать безопасные ограничения с владельцем, не вычёркивать обязательные требования молча.
