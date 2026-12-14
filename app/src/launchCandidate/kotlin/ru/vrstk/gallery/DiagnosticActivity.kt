package ru.vrstk.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import ru.vrstk.gallery.feature.ui.GalleryShell
import ru.vrstk.gallery.feature.ui.PhotoViewer
import java.util.UUID

/**
 * Isolated diagnostic launcher candidate. Never included in production or active build yet.
 * Real providers, file URIs, permissions, playback, writes and network are not used.
 * Room is in-memory; each run starts with an empty index. No production persistence claim.
 */
class DiagnosticActivity : ComponentActivity() {
    private val gate = PreviewRunGate()
    private var run: Job? = null
    private var view by mutableStateOf(emptyView())
    private var running by mutableStateOf(false)
    private var selection: PreviewSelection? = null
    private var viewer by mutableStateOf(ViewerState())
    // Host-owned in-memory UI state survives removal of GalleryShell during viewing.
    // No persistent search, preference or media storage is introduced.
    private var shellState by mutableStateOf(ShellState(onboarding = false))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VrstkTheme(shellState.theme) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().systemBarsPadding()) {
                        Text("VRSTK GALLERY — диагностика", Modifier.padding(12.dp))
                        Text("Только искусственные записи. Файлы не открываются.",
                            Modifier.padding(horizontal = 12.dp))
                        if (running) Text("Проверка индекса…", Modifier.padding(12.dp))
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            val renderedView = view
                            val renderedViewer = viewer
                            val active = selection
                            val revision = renderedView.revision
                            if (active != null && renderedViewer.window != null && revision != null) {
                                fun current() = selection === active && view === renderedView
                                fun move(id: AssetId) {
                                    if (!current() || viewer != renderedViewer) return
                                    viewer = active.move(viewer, view, view.revision, id)
                                    if (viewer.window == null) closeViewer()
                                }
                                BackHandler { if (current()) closeViewer() }
                                LaunchedEffect(active, renderedViewer.window, renderedViewer.slideshow) {
                                    if (renderedViewer.slideshow) {
                                        delay(3000)
                                        if (current() && viewer.window == renderedViewer.window && viewer.slideshow) {
                                            ViewerReducer.tick(viewer, revision)?.let { id ->
                                                viewer = active.move(viewer, view, view.revision, id)
                                                if (viewer.window == null) closeViewer()
                                            }
                                        }
                                    }
                                }
                                PhotoViewer(
                                    state = renderedViewer,
                                    generation = revision,
                                    onOpen = { move(it) },
                                    onZoom = { delta -> if (current()) viewer = ViewerReducer.zoom(viewer, delta, revision) },
                                    onSlideshow = { enabled -> if (current()) viewer = ViewerReducer.slideshow(viewer, enabled, revision) },
                                    onBack = { if (current()) closeViewer() },
                                    imageContent = { id, zoom ->
                                        val item = renderedView.library?.gallery()?.firstOrNull { it.id == id }
                                        Text("Тестовая запись: ${item?.title ?: "недоступна"} · ${zoom}×. Без декодирования файла.")
                                    }
                                )
                            } else {
                                GalleryShell(
                                    libraryView = renderedView,
                                    controlledState = shellState,
                                    onShellAction = { action ->
                                        if (view === renderedView && viewer.window == null) {
                                            shellState = ShellReducer.reduce(shellState, action)
                                        }
                                    },
                                    onRefresh = { refresh() },
                                    onSelectMedia = { id, expectedRevision, filter ->
                                        if (view === renderedView && revision == expectedRevision &&
                                            viewer.window == null && shellState.root == Root.GALLERY &&
                                            shellState.filter == filter && shellState.shared == null &&
                                            shellState.overlay == null && (renderedView.status == LibraryStatus.READY ||
                                            renderedView.status == LibraryStatus.PARTIAL)) {
                                            val ids = renderedView.library?.gallery(filter)?.map { it.id }.orEmpty()
                                            val candidate = PreviewSelection(renderedView, expectedRevision, ids)
                                            val opened = candidate.open(view, view.revision, id)
                                            if (opened.window != null) {
                                                selection = candidate
                                                viewer = opened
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
        run?.cancel()
        run = null
        closeViewer()
        shellState = shellState.copy(searchQuery = "", overlay = null)
        view = emptyView()
        running = false
        super.onStop()
    }

    private fun refresh() {
        val ticket = gate.begin() ?: return
        closeViewer()
        view = emptyView()
        running = true
        run = lifecycleScope.launch {
            val result = try {
                withContext(Dispatchers.IO) { runFixture() }
            } catch (e: CancellationException) {
                // A canceled live request must not leave the preview permanently busy.
                // A stopped host or a newer ticket is never changed by an old request.
                if (gate.cancel(ticket)) {
                    view = LibraryView(LibraryStatus.CANCELED, null, null)
                    running = false
                }
                throw e
            } catch (_: Exception) {
                LibraryView(LibraryStatus.UNAVAILABLE, null, null)
            }
            if (gate.accept(ticket)) {
                view = result
                running = false
            }
        }
    }

    private suspend fun runFixture(): LibraryView {
        val context = currentCoroutineContext()
        context.ensureActive()
        val grant = ReadGrant(RootId("diagnostic-root"), 1)
        val root = DocumentId("fixture")
        val entries = listOf(
            StorageEntry(DocumentId("fixture-photo"), root, "Тестовое фото.jpg", "image/jpeg", false),
            StorageEntry(DocumentId("fixture-video"), root, "Тестовое видео.mp4", "video/mp4", false),
            StorageEntry(DocumentId("fixture-gif"), root, "Тестовая анимация.gif", "image/gif", false)
        )
        val tree = object : ReadOnlyTree {
            override fun isCurrent(candidate: ReadGrant) = candidate == grant && context.isActive
            override fun children(candidate: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing {
                if (!isCurrent(candidate) || parent != root)
                    return DirectoryListing(emptyList(), ListingStatus.DENIED)
                return DirectoryListing(entries.take(limit),
                    if (entries.size > limit) ListingStatus.PARTIAL else ListingStatus.COMPLETE)
            }
        }
        val database = Room.inMemoryDatabaseBuilder(applicationContext, PublicIndexDatabase::class.java).build()
        try {
            val dao = database.index()
            dao.registerRoot(IndexRootEntity(grant.root.value, grant.generation, 0))
            val allowed = entries.map { it.id }.toSet()
            val session = LibrarySession(tree, grant, root, RoomPublicIndexStore(dao),
                { row -> row.entry.id in allowed && context.isActive },
                { AssetId(UUID.randomUUID().toString()) to LocationId(UUID.randomUUID().toString()) })
            return try {
                session.refresh(0L) { !context.isActive }
            } finally { session.close() }
        } finally { database.close() }
    }

    private fun closeViewer() {
        selection = null
        viewer = ViewerState()
    }

    private fun emptyView() = LibraryView(LibraryStatus.NOT_LOADED, null, null)
}
