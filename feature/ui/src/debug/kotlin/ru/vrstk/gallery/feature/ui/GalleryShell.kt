package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.designsystem.VrstkTheme
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryShell(
    libraryView: LibraryView = LibraryView(LibraryStatus.NOT_LOADED, null, null),
    initialPreferences: ShellPreferences = ShellPreferences(),
    onPreferencesChanged: (ShellPreferences) -> Unit = {},
    onChooseFolder: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    onSelectMedia: ((AssetId, Long, MediaFilter, List<AssetId>) -> Unit)? = null,
    onSelectSearchMedia: ((AssetId, Long, String, List<AssetId>) -> Unit)? = null,
    thumbnail: (@Composable (PublicMedia, Modifier) -> Unit)? = null,
    availableFilters: List<MediaFilter> = MediaFilter.entries,
    controlledState: ShellState? = null,
    onShellAction: ((ShellAction) -> Unit)? = null,
    folderName: String? = null,
    loading: Boolean = false,
    message: String? = null,
    hasSelectedFolder: Boolean = false,
    aspectRatios: Map<AssetId, Double>? = null,
    fitThumbnail: (@Composable (PublicMedia, Modifier) -> Unit)? = null,
    thumbnailSize: ThumbnailSize = ThumbnailSize.MEDIUM,
    onThumbnailSize: ((ThumbnailSize) -> Unit)? = null,
    galleryOrder: GalleryOrder = GalleryOrder.NAME_ASC,
    fileFacts: Map<AssetId, GalleryFileFacts> = emptyMap(),
    onGalleryOrder: ((GalleryOrder) -> Unit)? = null,
    showFilenames: Boolean = false,
    onShowFilenames: ((Boolean) -> Unit)? = null
) {
    require((controlledState == null) == (onShellAction == null))
    var localState by remember { mutableStateOf(ShellPreferencesCodec.restore(initialPreferences)) }
    val state = controlledState ?: localState
    val sharedScreen = state.shared
    val availableLayouts = GalleryLayout.entries.filter { it != GalleryLayout.JUSTIFIED || fitThumbnail != null }
    fun dispatch(action: ShellAction) {
        if (onShellAction != null) {
            onShellAction(action)
        } else {
            val previous = ShellPreferencesCodec.fromShell(localState)
            localState = ShellReducer.reduce(localState, action)
            val next = ShellPreferencesCodec.fromShell(localState)
            if (next != previous) onPreferencesChanged(next)
        }
    }

    val library = libraryView.library.takeIf {
        libraryView.status == LibraryStatus.READY || libraryView.status == LibraryStatus.PARTIAL
    }
    val revision = libraryView.revision
    val diagnostics = libraryView.diagnostics.takeIf { library != null && revision != null }
    var showDiagnostics by remember(libraryView, state.root, sharedScreen) { mutableStateOf(false) }
    val media = remember(library, state.filter, galleryOrder, fileFacts) {
        library?.gallery(state.filter)?.let { galleryOrder.arrange(it, fileFacts) }
    }
    val orderedIds = remember(media) { media.orEmpty().map { it.id } }
    val rootScreen = sharedScreen == null && !state.onboarding
    val canAdd = rootScreen && onChooseFolder != null && state.root in listOf(Root.GALLERY, Root.FILES)
    val scrollState = rememberSaveableStateHolder()
    fun choose() {
        dispatch(ShellAction.Back)
        onChooseFolder?.invoke()
    }

    VrstkTheme(state.theme) {
        Scaffold(
            topBar = {
                if (!state.onboarding) {
                    TopAppBar(
                        title = {
                            Text(sharedScreen?.title() ?: state.root.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        navigationIcon = {
                            if (!rootScreen) GalleryIconButton(R.drawable.vrstk_back, "Назад") { dispatch(ShellAction.Back) }
                        },
                        actions = {
                            if (rootScreen) {
                                if (state.root == Root.GALLERY && onRefresh != null &&
                                    (hasSelectedFolder || libraryView.status in setOf(LibraryStatus.CONFLICT,
                                        LibraryStatus.UNAVAILABLE, LibraryStatus.CANCELED))) {
                                    GalleryIconButton(R.drawable.vrstk_refresh, "Обновить папку", enabled = !loading, onClick = onRefresh)
                                }
                                if (state.root == Root.GALLERY) {
                                    GalleryIconButton(R.drawable.vrstk_layout, "Вид и сортировка галереи") { dispatch(ShellAction.OpenOverlay(ShellOverlay.SORT)) }
                                }
                                GalleryIconButton(R.drawable.vrstk_menu, "Меню") { dispatch(ShellAction.OpenOverlay(ShellOverlay.MENU)) }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                }
            },
            bottomBar = {
                if (rootScreen) {
                    val colors = MaterialTheme.colorScheme
                    NavigationBar(containerColor = colors.surface) {
                        Root.entries.forEach { root ->
                            NavigationBarItem(
                                selected = root == state.root,
                                onClick = { dispatch(ShellAction.SelectRoot(root)) },
                                icon = { GalleryIcon(root.icon()) },
                                label = { Text(root.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = colors.primary,
                                    selectedIconColor = colors.onPrimary,
                                    selectedTextColor = colors.onSurface,
                                    unselectedIconColor = colors.onSurfaceVariant,
                                    unselectedTextColor = colors.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (canAdd) {
                    FloatingActionButton(
                        onClick = { dispatch(ShellAction.OpenOverlay(ShellOverlay.ADD)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) { GalleryIcon(R.drawable.vrstk_plus, "Добавить") }
                }
            }
        ) { padding ->
            scrollState.SaveableStateProvider(sharedScreen?.name ?: state.root.name) {
                val body = Modifier.padding(padding).fillMaxSize()
                when {
                    state.onboarding -> Column(body.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("VRSTK GALLERY", style = MaterialTheme.typography.headlineSmall)
                        Text("Фотографии из выбранной папки")
                        if (onChooseFolder != null) Button(onClick = onChooseFolder) { Text("Выбрать папку") }
                        TextButton(onClick = { dispatch(ShellAction.SkipOnboarding) }) { Text("Пропустить") }
                    }
                    sharedScreen != null -> Column(
                        body.verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (sharedScreen) {
                            SharedScreen.SETTINGS -> {
                                Text("Оформление", style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface)
                                SettingPicker("Тема приложения", state.theme, ThemeMode.entries, { it.label() }) {
                                    dispatch(ShellAction.SetTheme(it))
                                }
                                HorizontalDivider()
                                Text("Галерея", style = MaterialTheme.typography.titleMedium)
                                SettingPicker("Вид галереи", state.layout, availableLayouts, { it.label() }) {
                                    dispatch(ShellAction.SetLayout(it))
                                }
                                if (onThumbnailSize != null) {
                                    SettingPicker("Размер миниатюр", thumbnailSize, ThumbnailSize.entries,
                                        { it.label() }, onSelected = onThumbnailSize)
                                }
                                if (onGalleryOrder != null) {
                                    SettingPicker("Сортировка", galleryOrder, GalleryOrder.entries,
                                        { it.label() },
                                        note = "Дата изменения файла, не дата съёмки. Неизвестные значения — в конце.",
                                        onSelected = onGalleryOrder)
                                }
                                if (onShowFilenames != null) {
                                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                        .toggleable(value = showFilenames, role = Role.Switch,
                                            onValueChange = onShowFilenames).padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Названия файлов", style = MaterialTheme.typography.bodyLarge)
                                            Text("Под миниатюрами в сетке", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Switch(checked = showFilenames, onCheckedChange = null)
                                    }
                                }
                            }
                            SharedScreen.DOWNLOADS -> Text("Локальная галерея не создаёт загрузок.")
                            SharedScreen.ABOUT -> {
                                Text("VRSTK GALLERY 0.1.3", style = MaterialTheme.typography.titleLarge)
                                Text("Developer Preview")
                                Text("Приложение читает фотографии из выбранной локальной папки. В этой версии доступны галерея, поиск по именам и просмотр.")
                            }
                        }
                    }
                    else -> Column(body) {
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                        message?.let { Text(it, Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) }
                        when (state.root) {
                            Root.GALLERY -> {
                                if (availableFilters.any { it != MediaFilter.ALL && it != MediaFilter.PHOTO }) {
                                    Column(Modifier.padding(horizontal = 8.dp)) {
                                        availableFilters.chunked(2).forEach { group ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                group.forEach { filter ->
                                                    FilterChip(selected = state.filter == filter,
                                                        onClick = { dispatch(ShellAction.SetFilter(filter)) },
                                                        label = { Text(filter.label()) },
                                                        modifier = Modifier.heightIn(min = 48.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                if (media != null) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text("Фото: ${media.size}", Modifier.weight(1f),
                                            style = MaterialTheme.typography.labelLarge)
                                        if (diagnostics != null) {
                                            TextButton(onClick = { showDiagnostics = true }) { Text("Диагностика") }
                                        }
                                    }
                                    if (showDiagnostics && diagnostics != null) {
                                        ScanDiagnosticsDialog(diagnostics, media.size, libraryView.status) { showDiagnostics = false }
                                    }
                                }
                                val status = when (libraryView.status) {
                                    LibraryStatus.NOT_LOADED -> when {
                                        loading -> "Читаю фотографии…"
                                        hasSelectedFolder -> "Обновите список фотографий."
                                        else -> "Выберите папку с фотографиями."
                                    }
                                    LibraryStatus.READY -> if (media.isNullOrEmpty()) "В этой папке нет фотографий." else null
                                    LibraryStatus.PARTIAL -> "Показаны фотографии из доступной части папки."
                                    LibraryStatus.DENIED -> "Доступ к папке отозван. Выберите папку снова."
                                    LibraryStatus.CANCELED -> "Чтение папки отменено."
                                    LibraryStatus.UNAVAILABLE -> "Папка недоступна. Обновите список или выберите другую папку."
                                    LibraryStatus.CONFLICT -> "Обновите список фотографий."
                                }
                                status?.let { Text(it, Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) }
                                if (media != null && media.isNotEmpty()) {
                                    val select: ((AssetId) -> Unit)? = if (onSelectMedia == null || revision == null) null
                                    else { id -> onSelectMedia(id, revision, state.filter, orderedIds) }
                                    if (state.layout == GalleryLayout.JUSTIFIED && aspectRatios == null && fitThumbnail != null) {
                                        Text("Определяю пропорции фотографий…", Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge)
                                    }
                                    MediaGrid(media, state.layout, Modifier.weight(1f), select, thumbnail,
                                        bottomPadding = if (canAdd) 80.dp else 3.dp,
                                        aspectRatios = aspectRatios, fitThumbnail = fitThumbnail,
                                        thumbnailSize = thumbnailSize, showFilenames = showFilenames)
                                } else if (!loading && onChooseFolder != null && libraryView.status in
                                    listOf(LibraryStatus.NOT_LOADED, LibraryStatus.DENIED, LibraryStatus.UNAVAILABLE,
                                        LibraryStatus.CONFLICT, LibraryStatus.CANCELED)) {
                                    TextButton(onClick = onChooseFolder, modifier = Modifier.padding(horizontal = 8.dp)) { Text("Выбрать папку") }
                                }
                            }
                            Root.ALBUMS -> {
                                val albums = library?.albums().orEmpty()
                                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                                    if (albums.isEmpty()) item { Text("В этой версии альбомы пока недоступны.") }
                                    items(albums, key = { it.id.value }) { album ->
                                        ListItem(supportingContent = { Text("Фото: ${album.members.size}") }) { Text(album.title) }
                                    }
                                }
                            }
                            Root.SEARCH -> {
                                OutlinedTextField(
                                    value = state.searchQuery,
                                    onValueChange = { dispatch(ShellAction.SetSearch(it)) },
                                    label = { Text("Поиск по медиатеке") },
                                    leadingIcon = { GalleryIcon(R.drawable.vrstk_search) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                                val query = state.searchQuery
                                val results = remember(library, query) { if (query.isBlank()) emptyList() else library?.search(query).orEmpty() }
                                val searchIds = remember(results) { results.map { it.id } }
                                val albums = remember(library, query) { if (query.isBlank()) emptyList() else library?.searchAlbums(query).orEmpty() }
                                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                                    when {
                                        loading -> item { Text("Индексирую фотографии…") }
                                        library == null -> item { Text("Выберите папку в галерее, чтобы искать фотографии.") }
                                        query.isBlank() -> item { Text("Введите название фотографии.") }
                                        results.isEmpty() && albums.isEmpty() -> item { Text("Ничего не найдено.") }
                                        else -> {
                                            items(albums, key = { "album:" + it.id.value }) { Text(it.title) }
                                            items(results, key = { "media:" + it.id.value }) { photo ->
                                                val open = if (onSelectSearchMedia == null || revision == null) Modifier
                                                else Modifier.clickable(role = Role.Button, onClickLabel = "Открыть фотографию") {
                                                    onSelectSearchMedia(photo.id, revision, query, searchIds)
                                                }
                                                ListItem(modifier = open, leadingContent = thumbnail?.let { thumb ->
                                                    { thumb(photo, Modifier.size(48.dp)) }
                                                }) { Text(photo.title, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                                            }
                                        }
                                    }
                                }
                            }
                            Root.FILES -> Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp)) {
                                Text("Подключённая папка", style = MaterialTheme.typography.titleLarge)
                                when {
                                    folderName != null && library != null -> ListItem(
                                        supportingContent = { Text("Чтение фотографий") },
                                        leadingContent = { GalleryIcon(R.drawable.vrstk_folder) }
                                    ) { Text(folderName) }
                                    loading -> Text("Проверяю доступ к папке…", Modifier.padding(vertical = 8.dp))
                                    libraryView.status == LibraryStatus.DENIED -> Text("Доступ к папке отозван.", Modifier.padding(vertical = 8.dp))
                                    library != null -> Text("Локальная папка доступна для чтения.", Modifier.padding(vertical = 8.dp))
                                    hasSelectedFolder -> Text("Выбранная папка недоступна.", Modifier.padding(vertical = 8.dp))
                                    else -> Text("Выберите локальную папку через кнопку «Добавить».", Modifier.padding(vertical = 8.dp))
                                }
                                if (canAdd) Spacer(Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }

        val overlay = state.overlay
        if (overlay != null) {
            ModalBottomSheet(
                onDismissRequest = { dispatch(ShellAction.Back) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    when (overlay) {
                        ShellOverlay.ADD -> {
                            Text("Добавить", style = MaterialTheme.typography.titleLarge)
                            if (onChooseFolder != null) TextButton(onClick = ::choose) { Text("Выбрать локальную папку") }
                        }
                        ShellOverlay.MENU -> {
                            Text("Меню", style = MaterialTheme.typography.titleLarge)
                            listOf(SharedScreen.SETTINGS, SharedScreen.DOWNLOADS, SharedScreen.ABOUT).forEach { screen ->
                                TextButton(onClick = { dispatch(ShellAction.OpenShared(screen)) }) { Text(screen.title()) }
                            }
                        }
                        ShellOverlay.SORT -> {
                            Text("Вид галереи", style = MaterialTheme.typography.titleLarge)
                            Column(Modifier.selectableGroup()) {
                                availableLayouts.forEach { layout ->
                                    SettingChoice(layout.label(), state.layout == layout) {
                                        dispatch(ShellAction.SetLayout(layout))
                                        dispatch(ShellAction.Back)
                                    }
                                }
                            }
                            if (onGalleryOrder != null) {
                                Text("Сортировка", style = MaterialTheme.typography.titleLarge)
                                Column(Modifier.selectableGroup()) {
                                    GalleryOrder.entries.forEach { order ->
                                        SettingChoice(order.label(), order == galleryOrder) {
                                            onGalleryOrder(order)
                                            dispatch(ShellAction.Back)
                                        }
                                    }
                                }
                                Text("Дата изменения файла, не дата съёмки. Неизвестные значения — в конце.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    TextButton(onClick = { dispatch(ShellAction.Back) }) { Text("Закрыть") }
                }
            }
        }
    }
}

@Composable
internal fun GalleryIcon(resource: Int, description: String? = null) {
    Icon(painterResource(resource), contentDescription = description, modifier = Modifier.size(24.dp))
}

@Composable
internal fun GalleryIconButton(resource: Int, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        GalleryIcon(resource, description)
    }
}

@Composable
private fun <T> SettingPicker(title: String, selected: T, options: List<T>, label: (T) -> String,
                              note: String? = null, onSelected: (T) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    ListItem(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button) { open = true },
        supportingContent = { Text(label(selected)) }
    ) { Text(title) }
    if (open) {
        AlertDialog(onDismissRequest = { open = false },
            title = { Text(title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                    options.forEach { option ->
                        SettingChoice(label(option), option == selected) {
                            open = false
                            onSelected(option)
                        }
                    }
                    note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("Закрыть") } })
    }
}

@Composable
private fun SettingChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, onClick = onClick, role = Role.RadioButton).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null, colors = RadioButtonDefaults.colors(
            selectedColor = if (colors.background.luminance() < 0.5f) colors.primary else colors.onSurface,
            unselectedColor = colors.onSurfaceVariant
        ))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun Root.icon() = when (this) {
    Root.GALLERY -> R.drawable.vrstk_gallery
    Root.ALBUMS -> R.drawable.vrstk_albums
    Root.SEARCH -> R.drawable.vrstk_search
    Root.FILES -> R.drawable.vrstk_folder
}

private fun SharedScreen.title() = when (this) {
    SharedScreen.SETTINGS -> "Настройки"
    SharedScreen.DOWNLOADS -> "Загрузки"
    SharedScreen.ABOUT -> "О приложении"
}

private fun GalleryOrder.label() = when (this) {
    GalleryOrder.NAME_ASC -> "Имя: А → Я"
    GalleryOrder.NAME_DESC -> "Имя: Я → А"
    GalleryOrder.MODIFIED_NEWEST -> "Изменение: сначала новые"
    GalleryOrder.MODIFIED_OLDEST -> "Изменение: сначала старые"
    GalleryOrder.SIZE_LARGEST -> "Размер: сначала большие"
    GalleryOrder.SIZE_SMALLEST -> "Размер: сначала маленькие"
}

private fun ThumbnailSize.label() = when (this) {
    ThumbnailSize.SMALL -> "Мелкие"
    ThumbnailSize.MEDIUM -> "Средние"
    ThumbnailSize.LARGE -> "Крупные"
}
private fun GalleryLayout.label() = when (this) {
    GalleryLayout.GRID -> "Сетка"
    GalleryLayout.LIST -> "Список"
    GalleryLayout.JUSTIFIED -> "Адаптивная (Justified)"
}
private fun ThemeMode.label() = when (this) {
    ThemeMode.SYSTEM -> "Системная"
    ThemeMode.LIGHT -> "Светлая"
    ThemeMode.DARK -> "Тёмная"
}
private fun MediaFilter.label() = when (this) {
    MediaFilter.ALL -> "Все"
    MediaFilter.PHOTO -> "Фото"
    MediaFilter.VIDEO -> "Видео"
    MediaFilter.GIF -> "GIF"
}

@Composable
private fun ScanDiagnosticsDialog(d: ScanDiagnostics, shown: Int, status: LibraryStatus, close: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Диагностика медиатеки") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (status == LibraryStatus.READY) "Сканирование завершено" else "Сканирование неполное")
                val rows = listOf(
                    "Проверено элементов" to d.accounted,
                    "Распознано фотографий" to d.photos,
                    "Показано в текущем виде" to shown,
                    "GIF" to d.gifs,
                    "Видео" to d.videos,
                    "Обычные папки" to d.directories,
                    "Файлы корзины (.trashed-*)" to d.trashedFiles,
                    "Другие скрытые файлы" to d.hiddenFiles,
                    "Скрытые папки" to d.hiddenDirectories,
                    "Неизвестный MIME-тип" to d.unknownMime,
                    "Неподдерживаемый MIME-тип" to d.unsupportedMime,
                    "Некорректные записи" to d.invalidEntries,
                    "Неполные списки папок" to d.partialListings,
                    "Лимит элементов" to d.entryLimit
                )
                rows.forEach { (label, count) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(count.toString(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (d.budgetReached) Text("Достигнут предел сканирования.")
                Text("Содержимое скрытых папок не проверяется и в счётчик не входит. MIME-тип не подтверждает возможность декодирования.",
                    style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = close, colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface)) { Text("Закрыть") }
        }
    )
}
