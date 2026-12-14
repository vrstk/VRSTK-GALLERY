package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.designsystem.VrstkTheme
import ru.vrstk.gallery.core.domain.ShellAction
import ru.vrstk.gallery.core.domain.ShellReducer
import ru.vrstk.gallery.core.domain.LibraryView
import ru.vrstk.gallery.core.domain.LibraryStatus
import ru.vrstk.gallery.core.domain.ShellPreferences
import ru.vrstk.gallery.core.domain.ShellPreferencesCodec
import ru.vrstk.gallery.core.model.*

/**
 * Public shell, not wired to an Activity until native dependencies are admitted.
 * No storage, provider, VAULT or destructive commands are exposed.
 * The composition root supplies a fresh public projection and loaded preferences.
 * Disk I/O and authorization revalidation belong to that root, not this UI.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryShell(
    libraryView: LibraryView = LibraryView(LibraryStatus.NOT_LOADED, null, null),
    initialPreferences: ShellPreferences = ShellPreferences(),
    onPreferencesChanged: (ShellPreferences) -> Unit = {},
    onChooseFolder: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    onSelectMedia: ((AssetId, Long, MediaFilter) -> Unit)? = null,
    controlledState: ShellState? = null,
    onShellAction: ((ShellAction) -> Unit)? = null
) {
    // Host revalidates the session and revision before serving any selected media.
    val library = libraryView.library.takeIf { libraryView.status == LibraryStatus.READY || libraryView.status == LibraryStatus.PARTIAL }
    val revision = libraryView.revision
    require((controlledState == null) == (onShellAction == null))
    var localState by remember { mutableStateOf(ShellPreferencesCodec.restore(initialPreferences)) }
    val state = controlledState ?: localState
    fun dispatch(action: ShellAction) {
        if (onShellAction != null) {
            onShellAction(action)
            return
        }
        val next = ShellReducer.reduce(localState, action)
        val previousPreferences = ShellPreferencesCodec.fromShell(localState)
        val nextPreferences = ShellPreferencesCodec.fromShell(next)
        localState = next
        if (nextPreferences != previousPreferences) onPreferencesChanged(nextPreferences)
    }
    VrstkTheme(state.theme) {
        if (state.onboarding) {
            Scaffold(bottomBar = {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    Button(onClick = { onChooseFolder?.invoke() }, enabled = onChooseFolder != null, modifier = Modifier.fillMaxWidth()) {
                        Text("Выбрать папку")
                    }
                    if (onChooseFolder == null) Text("Подключение папок ещё не реализовано.")
                    TextButton(onClick = { dispatch(ShellAction.SkipOnboarding) }) { Text("Пропустить") }
                }
            }) { padding ->
                Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("VRSTK GALLERY", style = MaterialTheme.typography.headlineSmall)
                    Text("Ваши фотографии, видео и коллекции")
                    Text("Аккаунт приложения не требуется. Доступ предоставляется только к выбранной папке.")
                }
            }
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(when (state.shared) {
                            SharedScreen.SETTINGS -> "Настройки"
                            SharedScreen.DOWNLOADS -> "Загрузки"
                            SharedScreen.ABOUT -> "О приложении"
                            null -> "VRSTK GALLERY"
                        }) },
                        navigationIcon = {
                            if (state.shared != null) TextButton(onClick = { dispatch(ShellAction.Back) }) {
                                Text("Назад")
                            }
                        },
                        actions = {
                            if (state.shared == null) {
                                TextButton(onClick = { dispatch(ShellAction.OpenShared(SharedScreen.DOWNLOADS)) }) {
                                    Text("Загрузки")
                                }
                                TextButton(onClick = { dispatch(ShellAction.OpenOverlay(ShellOverlay.MENU)) }) {
                                    Text("Меню")
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (state.shared == null) Column(Modifier.fillMaxWidth()) {
                        // Add is a separate action; it does not change the active root.
                        Button(onClick = { dispatch(ShellAction.OpenOverlay(ShellOverlay.ADD)) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                .fillMaxWidth().heightIn(min = 56.dp)) { Text("Добавить") }
                        NavigationBar {
                            Root.values().forEach { root ->
                                NavigationBarItem(selected = state.root == root,
                                    onClick = { dispatch(ShellAction.SelectRoot(root)) },
                                    icon = { Text(when (root) {
                                        Root.GALLERY -> "▧"
                                        Root.ALBUMS -> "▤"
                                        Root.SEARCH -> "⌕"
                                        Root.FILES -> "▱"
                                    }) },
                                    label = { Text(root.label) })
                            }
                        }
                    }
                }
            ) { padding ->
                key(state.root, state.shared) {
                    val lazyContent = library != null && state.shared == null &&
                        (state.root == Root.GALLERY || state.root == Root.SEARCH || state.root == Root.ALBUMS)
                    val body = Modifier.padding(padding).fillMaxSize()
                    Column((if (lazyContent) body else body.verticalScroll(rememberScrollState()))
                        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (state.shared) {
                            SharedScreen.SETTINGS -> {
                                Text("Оформление", style = MaterialTheme.typography.titleLarge)
                                ThemeMode.values().forEach { mode ->
                                    Row {
                                        RadioButton(selected = state.theme == mode,
                                            onClick = { dispatch(ShellAction.SetTheme(mode)) })
                                        Text(when (mode) {
                                            ThemeMode.SYSTEM -> "Системная"
                                            ThemeMode.LIGHT -> "Светлая"
                                            ThemeMode.DARK -> "Тёмная"
                                        }, modifier = Modifier.padding(top = 12.dp))
                                    }
                                }
                                Text("Другие параметры и сохранение настроек ещё не подключены.")
                            }
                            SharedScreen.DOWNLOADS -> Text("Очередь передач ещё не подключена.")
                            SharedScreen.ABOUT -> Text("VRSTK GALLERY — начальная разработка. Доступ к данным отключён.")
                            null -> when (state.root) {
                                Root.GALLERY -> {
                                    Text("Галерея", style = MaterialTheme.typography.headlineSmall)
                                    Column {
                                        MediaFilter.values().toList().chunked(2).forEach { group ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                group.forEach { filter ->
                                                    FilterChip(selected = state.filter == filter,
                                                        onClick = { dispatch(ShellAction.SetFilter(filter)) },
                                                        label = { Text(when (filter) {
                                                            MediaFilter.ALL -> "Все"
                                                            MediaFilter.PHOTO -> "Фото"
                                                            MediaFilter.VIDEO -> "Видео"
                                                            MediaFilter.GIF -> "GIF"
                                                        }) }, modifier = Modifier.heightIn(min = 48.dp))
                                                }
                                            }
                                        }
                                    }
                                    OutlinedButton(onClick = { dispatch(ShellAction.OpenOverlay(ShellOverlay.SORT)) }) {
                                        Text(if (state.layout == GalleryLayout.GRID) "Сетка · Вид" else "Список · Вид")
                                    }
                                    Text(when (libraryView.status) {
                                        LibraryStatus.NOT_LOADED -> "Выберите папку для индексации"
                                        LibraryStatus.READY -> "Индекс обновлён"
                                        LibraryStatus.PARTIAL -> "Индекс обновлён частично"
                                        LibraryStatus.DENIED -> "Доступ к папке отозван"
                                        LibraryStatus.CANCELED -> "Сканирование отменено"
                                        LibraryStatus.UNAVAILABLE -> "Хранилище недоступно"
                                        LibraryStatus.CONFLICT -> "Требуется повторная сверка индекса"
                                    })
                                    if (onRefresh != null && libraryView.status != LibraryStatus.DENIED) {
                                        TextButton(onClick = { onRefresh() }) { Text("Обновить") }
                                    }
                                    if (library != null) {
                                        val select: ((AssetId) -> Unit)? = if (onSelectMedia == null || revision == null) null
                                            else { id -> onSelectMedia(id, revision, state.filter) }
                                        MediaGrid(library.gallery(state.filter), state.layout, Modifier.weight(1f), select)
                                    }
                                }
                                Root.ALBUMS -> {
                                    Text("Альбомы", style = MaterialTheme.typography.headlineSmall)
                                    if (library == null) {
                                        listOf("Мои альбомы", "Коллекции", "Избранное", "Умные альбомы",
                                            "Теги", "Дубликаты", "История").forEach { label ->
                                            OutlinedCard(Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(16.dp)) { Text(label); Text("Не подключено") }
                                            }
                                        }
                                    } else {
                                        val albums = library.albums()
                                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (albums.isEmpty()) item { Text("Нет доступных альбомов") }
                                            items(albums, key = { it.id.value }) { album ->
                                                OutlinedCard(Modifier.fillMaxWidth()) {
                                                    Column(Modifier.padding(16.dp)) { Text(album.title); Text("Доступных объектов: ${album.members.size}") }
                                                }
                                            }
                                        }
                                    }
                                }
                                Root.SEARCH -> {
                                    Text("Поиск", style = MaterialTheme.typography.headlineSmall)
                                    OutlinedTextField(value = state.searchQuery,
                                        onValueChange = { dispatch(ShellAction.SetSearch(it)) },
                                        label = { Text("Поиск по медиатеке") }, singleLine = true,
                                        modifier = Modifier.fillMaxWidth())
                                    if (library == null) Text("Поисковый индекс ещё не подключён.")
                                    else if (state.searchQuery.isBlank()) Text("Введите название или тег")
                                    else {
                                        val albums = library.searchAlbums(state.searchQuery)
                                        val media = library.search(state.searchQuery)
                                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (albums.isEmpty() && media.isEmpty()) item { Text("Ничего не найдено") }
                                            if (albums.isNotEmpty()) item { Text("Альбомы") }
                                            items(albums, key = { "album:" + it.id.value }) { Text(it.title) }
                                            if (media.isNotEmpty()) item { Text("Медиа") }
                                            items(media, key = { "media:" + it.id.value }) { Text(it.title) }
                                        }
                                    }
                                }
                                Root.FILES -> {
                                    Text("Файлы", style = MaterialTheme.typography.headlineSmall)
                                    if (onChooseFolder != null) TextButton(onClick = { onChooseFolder() }) { Text("Выбрать локальную папку") }
                                    listOf("Устройство", "Google Drive", "Mail WebDAV").forEach { name ->
                                        OutlinedCard(Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(16.dp)) { Text(name); Text("Доступ не подключён") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (state.overlay != null) {
                ModalBottomSheet(onDismissRequest = { dispatch(ShellAction.Back) }) {
                    Column(Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        when (state.overlay) {
                            ShellOverlay.ADD -> {
                                Text("Добавить", style = MaterialTheme.typography.titleLarge)
                                if (onChooseFolder != null) TextButton(onClick = {
                                    dispatch(ShellAction.Back)
                                    onChooseFolder()
                                }) { Text("Выбрать локальную папку") }
                                listOf("Импорт", "Создать альбом", "Создать папку", "Подключить хранилище", "Копировать")
                                    .forEach { Text("$it — ещё не реализовано") }
                            }
                            ShellOverlay.MENU -> {
                                Text("Меню", style = MaterialTheme.typography.titleLarge)
                                TextButton(onClick = { dispatch(ShellAction.OpenShared(SharedScreen.SETTINGS)) }) { Text("Настройки") }
                                TextButton(onClick = { dispatch(ShellAction.OpenShared(SharedScreen.ABOUT)) }) { Text("О приложении") }
                                Text("Хранилища, VAULT, резервные копии и обновления ещё не подключены.")
                            }
                            ShellOverlay.SORT -> {
                                Text("Вид", style = MaterialTheme.typography.titleLarge)
                                GalleryLayout.values().forEach { layout ->
                                    TextButton(onClick = { dispatch(ShellAction.SetLayout(layout)) }) {
                                        Text((if (state.layout == layout) "✓ " else "") +
                                            if (layout == GalleryLayout.GRID) "Сетка" else "Список")
                                    }
                                }
                                Text("Сортировка будет доступна после подключения индекса.")
                            }
                            null -> Unit
                        }
                        TextButton(onClick = { dispatch(ShellAction.Back) }) { Text("Закрыть") }
                    }
                }
            }
        }
    }
}
