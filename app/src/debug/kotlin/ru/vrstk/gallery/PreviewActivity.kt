package ru.vrstk.gallery

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.*
import ru.vrstk.gallery.core.database.IndexRootEntity
import ru.vrstk.gallery.core.database.PublicIndexDatabase
import ru.vrstk.gallery.core.database.RoomPublicIndexStore
import ru.vrstk.gallery.core.designsystem.VrstkTheme
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.storage.SafFolderPicker
import ru.vrstk.gallery.core.storage.SafReadOnlyTree
import ru.vrstk.gallery.feature.ui.GalleryShell
import ru.vrstk.gallery.feature.ui.PhotoViewer
import java.util.UUID

class PreviewActivity : ComponentActivity() {
    private val gate = PreviewRunGate()
    private val preferences by lazy { getSharedPreferences("developer-preview", MODE_PRIVATE) }
    private var run: Job? = null
    private var activeTicket: PreviewRunGate.Ticket? = null
    private var cancellation: CancellationSignal? = null
    private var root: Uri? = null
    private var snapshot by mutableStateOf(PreviewFolder())
    private var status by mutableStateOf<String?>(null)
    private var selection: PreviewSelection? = null
    private var viewer by mutableStateOf(ViewerState())
    private var shellState by mutableStateOf(ShellState(onboarding = false))
    private val folderPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data ?: return@registerForActivityResult
        if (!isLocalFolder(uri)) {
            status = "Выберите папку во внутренней памяти или на SD-карте"
            return@registerForActivityResult
        }
        val granted = SafFolderPicker.persistReadGrant(contentResolver, result.resultCode, result.data)
        if (granted == null) {
            status = "Не удалось получить доступ к папке"
            return@registerForActivityResult
        }
        val previous = root
        stopRefresh()
        snapshot = PreviewFolder()
        root = granted
        preferences.edit().putString("local-folder", granted.toString()).apply()
        if (previous != null && previous != granted) {
            try {
                contentResolver.releasePersistableUriPermission(previous, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Android may already have revoked this grant.
            }
        }
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = preferences.getString("local-folder", null)?.let(Uri::parse)?.takeIf(::isLocalFolder)
        val theme = ThemeMode.values().firstOrNull { it.name == preferences.getString("theme", null) }
        shellState = shellState.copy(theme = theme ?: ThemeMode.SYSTEM)
        setContent {
            VrstkTheme(shellState.theme) {
                Surface(Modifier.fillMaxSize()) {
                    val rendered = snapshot
                    val renderedView = rendered.view
                    val revision = renderedView.revision
                    val opened = viewer
                    val active = selection
                    if (active != null && opened.window != null && revision != null) {
                        fun current() = selection === active && snapshot === rendered
                        fun move(id: AssetId) {
                            if (!current() || viewer != opened) return
                            viewer = active.move(viewer, renderedView, revision, id)
                            if (viewer.window == null) closeViewer()
                        }
                        BackHandler { if (current()) closeViewer() }
                        LaunchedEffect(active, opened.window, opened.slideshow) {
                            if (opened.slideshow) {
                                delay(3000)
                                if (current() && viewer == opened) ViewerReducer.tick(viewer, revision)?.let(::move)
                            }
                        }
                        PhotoViewer(
                            state = opened, generation = revision, onOpen = ::move,
                            onZoom = { if (current()) viewer = ViewerReducer.zoom(viewer, it, revision) },
                            onSlideshow = { if (current()) viewer = ViewerReducer.slideshow(viewer, it, revision) },
                            onBack = ::closeViewer,
                            imageContent = { id, zoom ->
                                FolderImage(rendered, id, 1600, Modifier.fillMaxSize().graphicsLayer {
                                    scaleX = zoom.toFloat()
                                    scaleY = zoom.toFloat()
                                }, ContentScale.Fit)
                            }
                        )
                    } else {
                        BackHandler(enabled = shellState.overlay != null || shellState.shared != null) {
                            shellState = ShellReducer.reduce(shellState, ShellAction.Back)
                        }
                        Column(Modifier.fillMaxSize()) {
                            status?.let {
                                Text(it, Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 6.dp))
                            }
                            Box(Modifier.weight(1f)) {
                                GalleryShell(
                                    libraryView = renderedView,
                                    controlledState = shellState,
                                    onShellAction = { action ->
                                        if (snapshot === rendered && viewer.window == null) {
                                            val next = ShellReducer.reduce(shellState, action)
                                            if (next.theme != shellState.theme) {
                                                preferences.edit().putString("theme", next.theme.name).apply()
                                            }
                                            shellState = next
                                        }
                                    },
                                    onChooseFolder = {
                                        try {
                                            folderPicker.launch(SafFolderPicker.intent())
                                        } catch (_: android.content.ActivityNotFoundException) {
                                            status = "Системный выбор папки недоступен"
                                        }
                                    },
                                    availableFilters = listOf(MediaFilter.ALL, MediaFilter.PHOTO),
                                    onRefresh = { refresh() },
                                    thumbnail = { photo, modifier ->
                                        FolderImage(rendered, photo.id, 256, modifier, ContentScale.Crop)
                                    },
                                    onSelectMedia = { id, expectedRevision, filter ->
                                        if (snapshot === rendered && revision == expectedRevision &&
                                            viewer.window == null && shellState.root == Root.GALLERY &&
                                            shellState.filter == filter && shellState.shared == null && shellState.overlay == null &&
                                            rendered.hasGrant(contentResolver)) {
                                            val ids = renderedView.library?.gallery(filter)?.map { it.id }.orEmpty()
                                            val candidate = PreviewSelection(renderedView, expectedRevision, ids)
                                            val result = candidate.open(renderedView, revision, id)
                                            if (result.window != null) {
                                                selection = candidate
                                                viewer = result
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        gate.start()
        refresh()
    }

    override fun onStop() {
        gate.stop()
        stopRefresh()
        closeViewer()
        shellState = shellState.copy(searchQuery = "", overlay = null)
        snapshot = PreviewFolder()
        super.onStop()
    }

    private fun stopRefresh() {
        activeTicket?.let(gate::cancel)
        activeTicket = null
        cancellation?.cancel()
        run?.cancel()
        cancellation = null
        run = null
    }

    private fun refresh() {
        val uri = root
        if (uri == null) {
            status = null
            return
        }
        val ticket = gate.begin() ?: return
        val signal = CancellationSignal()
        activeTicket = ticket
        cancellation = signal
        closeViewer()
        snapshot = PreviewFolder()
        status = "Читаю фотографии из выбранной папки…"
        run = lifecycleScope.launch {
            val result = try {
                withContext(Dispatchers.IO) { readFolder(uri, signal) }
            } catch (e: CancellationException) {
                if (gate.cancel(ticket)) {
                    activeTicket = null
                    status = null
                }
                throw e
            } catch (_: Exception) {
                PreviewFolder(LibraryView(LibraryStatus.UNAVAILABLE, null, null))
            }
            if (gate.accept(ticket)) {
                activeTicket = null
                cancellation = null
                snapshot = result.takeIf { it.uri == null || it.hasGrant(contentResolver) }
                    ?: PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null))
                status = null
            }
        }
    }

    private suspend fun readFolder(uri: Uri, signal: CancellationSignal): PreviewFolder {
        val grant = ReadGrant(RootId(UUID.randomUUID().toString()), 1)
        val tree = SafReadOnlyTree(contentResolver, uri, grant, { grant.takeUnless { signal.isCanceled } }, signal)
        val database = Room.inMemoryDatabaseBuilder(applicationContext, PublicIndexDatabase::class.java).build()
        try {
            val dao = database.index()
            dao.registerRoot(IndexRootEntity(grant.root.value, grant.generation, 0))
            val store = RoomPublicIndexStore(dao)
            val session = LibrarySession(tree, grant, tree.rootDocument, store,
                { it.kind == MediaKind.PHOTO }, { AssetId(UUID.randomUUID().toString()) to LocationId(UUID.randomUUID().toString()) })
            return try {
                val view = session.refresh(System.currentTimeMillis()) { signal.isCanceled }
                val photos = store.load(grant)?.rows.orEmpty().filter {
                    it.kind == MediaKind.PHOTO && it.availability == Availability.AVAILABLE
                }.associateBy { it.assetId }
                PreviewFolder(view, uri, photos)
            } finally { session.close() }
        } finally { database.close() }
    }

    @Composable
    private fun FolderImage(folder: PreviewFolder, id: AssetId, edge: Int, modifier: Modifier, scale: ContentScale) {
        key(folder, id, edge) {
            val image by produceState<android.graphics.Bitmap?>(null) {
                value = withContext(PhotoDecodeDispatcher) { folder.decode(contentResolver, id, edge) }
            }
            image?.let { bitmap ->
                Image(bitmap.asImageBitmap(), folder.photos[id]?.entry?.name, modifier, contentScale = scale)
            }
        }
    }

    private fun closeViewer() {
        selection = null
        viewer = ViewerState()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private val PhotoDecodeDispatcher = Dispatchers.IO.limitedParallelism(2)

private fun isLocalFolder(uri: Uri): Boolean =
    uri.scheme == ContentResolver.SCHEME_CONTENT && uri.authority in setOf(
        "com.android.externalstorage.documents",
        "com.android.providers.downloads.documents",
        "com.android.providers.media.documents"
    ) && DocumentsContract.isTreeUri(uri) && uri.pathSegments.size == 2
