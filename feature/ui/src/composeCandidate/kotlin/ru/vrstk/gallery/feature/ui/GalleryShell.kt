package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.designsystem.VrstkTheme
import ru.vrstk.gallery.core.domain.ShellAction
import ru.vrstk.gallery.core.domain.ShellReducer
import ru.vrstk.gallery.core.model.*

/**
 * Public shell, not wired to an Activity until native dependencies are admitted.
 * No storage, provider, VAULT or destructive commands are exposed.
 * State is in memory only; process recreation and persistence are later tasks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryShell() {
    var state by remember { mutableStateOf(ShellState()) }
    fun dispatch(action: ShellAction) { state = ShellReducer.reduce(state, action) }
    VrstkTheme(state.theme) {
        if (state.onboarding) {
            Scaffold(bottomBar = {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                        Text("Выбрать папку")
                    }
                    Text("Подключение папок ещё не реализовано.")
                    TextButton(onClick = { dispatch(ShellAction.SkipOnboarding) }) { Text("Пропустить") }
                }
            }) { padding ->
                Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("VRSTK GALLERY", style = MaterialTheme.typography.headlineSmall)
                    Text("Ваши фотографии, видео и коллекции")
                    Text("Аккаунт приложения не требуется. На этом этапе доступ к файлам не запрашивается.")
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
                    Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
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
                                    Text("Индекс медиа не подключён")
                                    Text("Файлы не сканируются. Импорт будет доступен после реализации хранилищ.")
                                }
                                Root.ALBUMS -> {
                                    Text("Альбомы", style = MaterialTheme.typography.headlineSmall)
                                    listOf("Мои альбомы", "Коллекции", "Избранное", "Умные альбомы",
                                        "Теги", "Дубликаты", "История").forEach { label ->
                                        OutlinedCard(Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(16.dp)) { Text(label); Text("Не подключено") }
                                        }
                                    }
                                }
                                Root.SEARCH -> {
                                    Text("Поиск", style = MaterialTheme.typography.headlineSmall)
                                    OutlinedTextField(value = state.searchQuery,
                                        onValueChange = { dispatch(ShellAction.SetSearch(it)) },
                                        label = { Text("Поиск по медиатеке") }, singleLine = true,
                                        modifier = Modifier.fillMaxWidth())
                                    Text("Поисковый индекс ещё не подключён.")
                                }
                                Root.FILES -> {
                                    Text("Файлы", style = MaterialTheme.typography.headlineSmall)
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
