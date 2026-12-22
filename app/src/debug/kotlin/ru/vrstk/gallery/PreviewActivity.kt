package ru.vrstk.gallery

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.vrstk.gallery.core.database.PersistentPublicIndex
import ru.vrstk.gallery.core.database.RoomPublicIndexStore
import ru.vrstk.gallery.core.designsystem.VrstkTheme
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.media.ThumbnailResult
import ru.vrstk.gallery.core.media.DecodeFailure
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    private var pendingRoot: Uri? = null
    private var operationLease: ProjectionWorkerFence.Lease? = null
    private var snapshotState by mutableStateOf(PreviewFolder())
    private var snapshot: PreviewFolder
        get() = snapshotState
        set(value) {
            if (snapshotState !== value) {
                snapshotState.close()
                snapshotState = value
            }
        }
    private var pickerMessage by mutableStateOf<String?>(null)
    private var loading by mutableStateOf(false)
    private var selection: PreviewSelection? = null
    private var viewer by mutableStateOf(ViewerState())
    private var shellState by mutableStateOf(ShellState(onboarding = false))
    private var thumbnailSize by mutableStateOf(ThumbnailSize.MEDIUM)
    private var galleryOrder by mutableStateOf(GalleryOrder.NAME_ASC)
    private var showFilenames by mutableStateOf(false)
    private val folderPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != RESULT_OK) return@registerForActivityResult
        val uri = result.data?.data
        if (uri == null) {
            pickerMessage = folderSelectionError("Системный выбор не вернул папку.")
            return@registerForActivityResult
        }
        if (!isLocalFolder(uri)) {
            pickerMessage = folderSelectionError("Поддерживаются только папки во внутренней памяти и на SD-карте.")
            return@registerForActivityResult
        }
        val granted = SafFolderPicker.persistReadGrant(contentResolver, result.resultCode, result.data)
        if (granted == null) {
            pickerMessage = folderSelectionError("Не удалось получить доступ к выбранной папке.")
            return@registerForActivityResult
        }
        pickerMessage = null
        stopRefresh()
        snapshot = PreviewFolder()
        pendingRoot = granted
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val theme = ThemeMode.values().firstOrNull { it.name == preferences.getString("theme", null) }
        val layout = GalleryLayout.entries.firstOrNull { it.name == preferences.getString("gallery-layout", null) }
        shellState = shellState.copy(theme = theme ?: ThemeMode.SYSTEM, layout = layout ?: GalleryLayout.GRID,
            shared = SharedScreen.SETTINGS.takeIf { savedInstanceState?.getBoolean("settings-open") == true })
        thumbnailSize = ThumbnailSize.restore(preferences.getString("thumbnail-size", null))
        galleryOrder = GalleryOrder.restore(preferences.getString("gallery-order", null))
        showFilenames = preferences.getBoolean("show-filenames", false)
        setContent {
            val shellSaveableState = rememberSaveableStateHolder()
            VrstkTheme(shellState.theme) {
                val lightBars = viewer.window == null && MaterialTheme.colorScheme.background.luminance() > 0.5f
                SideEffect {
                    val bars = WindowCompat.getInsetsController(window, window.decorView)
                    bars.isAppearanceLightStatusBars = lightBars
                    bars.isAppearanceLightNavigationBars = lightBars
                }
                Surface(Modifier.fillMaxSize()) {
                    val rendered = snapshot
                    val renderedView = rendered.view
                    val revision = renderedView.revision
                    // Recheck visible grants while the current projection is on screen.
                    // onStop and refresh still clear all media immediately.
                    LaunchedEffect(rendered) {
                        if (rendered.uri != null) {
                            while (snapshot === rendered) {
                                if (!rendered.hasGrant(contentResolver)) {
                                    invalidateProjection(rendered)
                                    break
                                }
                                delay(1000)
                            }
                        }
                    }
                    val order = galleryOrder
                    val fileFacts = remember(rendered) {
                        rendered.photos.mapValues { (_, row) ->
                            GalleryFileFacts(row.entry.modifiedAtMillis, row.entry.sizeBytes)
                        }
                    }
                    // Unknown ratios start with fit cells immediately. Publish small batches
                    // in the actual gallery order; never delay the first grid for a full scan.
                    var aspectRatios by remember(rendered) { mutableStateOf(emptyMap<AssetId, Double>()) }
                    val attemptedAspects = remember(rendered) { mutableSetOf<AssetId>() }
                    val aspectIds = remember(rendered, shellState.filter, order, fileFacts) {
                        renderedView.library?.gallery(shellState.filter)?.let { order.arrange(it, fileFacts) }
                            .orEmpty().map { it.id }
                    }
                    LaunchedEffect(rendered, shellState.layout, shellState.root, shellState.shared, viewer.window != null, aspectIds) {
                        if (shellState.layout == GalleryLayout.JUSTIFIED && revision != null &&
                            shellState.root == Root.GALLERY && shellState.shared == null && viewer.window == null) {
                            for (batch in PreviewWorkPolicy.aspectBatches(aspectIds, attemptedAspects)) {
                                val values = withContext(PhotoAspectDispatcher) {
                                    val worker = currentCoroutineContext()
                                    val found = mutableMapOf<AssetId, Double>()
                                    for (id in batch) {
                                        worker.ensureActive()
                                        if (!rendered.hasGrant(contentResolver)) return@withContext null
                                        rendered.aspectRatio(contentResolver, id) { worker.isActive }?.let { found[id] = it }
                                    }
                                    found.toMap()
                                }
                                if (snapshot !== rendered || shellState.layout != GalleryLayout.JUSTIFIED ||
                                    shellState.root != Root.GALLERY || shellState.shared != null || viewer.window != null) break
                                if (values == null || !rendered.hasGrant(contentResolver)) {
                                    invalidateProjection(rendered)
                                    break
                                }
                                aspectRatios = aspectRatios + values
                                attemptedAspects.addAll(batch)
                                // Give composition and visible decode work a chance between batches.
                                delay(32)
                            }
                        }
                    }
                    val opened = viewer
                    val active = selection
                    if (active != null && opened.window != null && revision != null) {
                        fun current(): Boolean {
                            if (selection !== active || snapshot !== rendered) return false
                            if (!rendered.hasGrant(contentResolver)) {
                                invalidateProjection(rendered)
                                return false
                            }
                            return true
                        }
                        fun move(id: AssetId) {
                            if (!current() || viewer.window != opened.window) return
                            viewer = active.move(viewer, renderedView, revision, id)
                            if (viewer.window == null) closeViewer()
                        }
                        BackHandler { if (current()) closeViewer() }
                        LaunchedEffect(active, opened.window, opened.slideshow) {
                            if (opened.slideshow) {
                                delay(3000)
                                if (current() && viewer.window == opened.window && viewer.slideshow) {
                                    ViewerReducer.tick(viewer, revision)?.let(::move)
                                }
                            }
                        }
                        PhotoViewer(
                            state = opened, generation = revision, onOpen = ::move,
                            onSlideshow = { if (current() && viewer.window == opened.window) viewer = ViewerReducer.slideshow(viewer, it, revision) },
                            onBack = ::closeViewer,
                            imageContent = { id, modifier, reportAspect ->
                                FolderImage(rendered, id, 1600, Modifier.fillMaxSize(), ContentScale.Fit, reportAspect, modifier)
                            }
                        )
                    } else {
                        fun openPhoto(id: AssetId, expectedRevision: Long, orderedIds: List<AssetId>) {
                            if (snapshot !== rendered || revision != expectedRevision || viewer.window != null ||
                                shellState.shared != null || shellState.overlay != null) return
                            if (!rendered.hasGrant(contentResolver)) {
                                invalidateProjection(rendered)
                                return
                            }
                            val candidate = PreviewSelection(renderedView, expectedRevision, orderedIds)
                            val result = candidate.open(renderedView, revision, id)
                            if (result.window != null) {
                                selection = candidate
                                viewer = result
                            }
                        }
                        BackHandler(enabled = shellState.overlay != null || shellState.shared != null) {
                            shellState = ShellReducer.reduce(shellState, ShellAction.Back)
                        }
                        shellSaveableState.SaveableStateProvider("gallery-shell") {
                            GalleryShell(
                                libraryView = renderedView,
                                folderName = rendered.name,
                                loading = loading,
                                message = pickerMessage,
                                hasSelectedFolder = root != null,
                                controlledState = shellState,
                                onShellAction = { action ->
                                    if (snapshot === rendered && viewer.window == null) {
                                        val next = ShellReducer.reduce(shellState, action)
                                        if (next.theme != shellState.theme) {
                                            preferences.edit().putString("theme", next.theme.name).apply()
                                        }
                                        if (next.layout != shellState.layout) {
                                            preferences.edit().putString("gallery-layout", next.layout.name).apply()
                                        }
                                        shellState = next
                                    }
                                },
                                onChooseFolder = {
                                    pickerMessage = null
                                    try {
                                        folderPicker.launch(SafFolderPicker.intent())
                                    } catch (_: android.content.ActivityNotFoundException) {
                                        pickerMessage = "Системный выбор папки недоступен"
                                    }
                                },
                                availableFilters = listOf(MediaFilter.ALL, MediaFilter.PHOTO),
                                onRefresh = {
                                    pickerMessage = null
                                    refresh()
                                },
                                thumbnail = { photo, modifier ->
                                    FolderThumbnail(rendered, photo.id, thumbnailSize.gridEdge, modifier, ContentScale.Crop)
                                },
                                thumbnailSize = thumbnailSize,
                                showFilenames = showFilenames,
                                onShowFilenames = { visible ->
                                    if (snapshot === rendered && viewer.window == null &&
                                        shellState.shared == SharedScreen.SETTINGS && shellState.overlay == null) {
                                        showFilenames = visible
                                        preferences.edit().putBoolean("show-filenames", visible).apply()
                                    }
                                },
                                galleryOrder = order,
                                fileFacts = fileFacts,
                                onGalleryOrder = { value ->
                                    if (snapshot === rendered && viewer.window == null &&
                                        ((shellState.root == Root.GALLERY && shellState.shared == null &&
                                            shellState.overlay == ShellOverlay.SORT) ||
                                         (shellState.shared == SharedScreen.SETTINGS && shellState.overlay == null))) {
                                        galleryOrder = value
                                        preferences.edit().putString("gallery-order", value.name).apply()
                                    }
                                },
                                onThumbnailSize = { size ->
                                    if (snapshot === rendered && viewer.window == null &&
                                        shellState.shared == SharedScreen.SETTINGS && shellState.overlay == null) {
                                        thumbnailSize = size
                                        preferences.edit().putString("thumbnail-size", size.name).apply()
                                    }
                                },
                                aspectRatios = aspectRatios,
                                fitThumbnail = { photo, modifier ->
                                    FolderThumbnail(rendered, photo.id, thumbnailSize.fitEdge, modifier, ContentScale.Fit)
                                },
                                onSelectMedia = { id, expectedRevision, filter, orderedIds ->
                                    if (shellState.root == Root.GALLERY && shellState.filter == filter && galleryOrder == order) {
                                        openPhoto(id, expectedRevision, orderedIds)
                                    }
                                },
                                onSelectSearchMedia = { id, expectedRevision, query, orderedIds ->
                                    if (shellState.root == Root.SEARCH && shellState.searchQuery == query) {
                                        openPhoto(id, expectedRevision, orderedIds)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("settings-open", shellState.shared == SharedScreen.SETTINGS)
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

    private fun folderSelectionError(reason: String): String =
        if (root != null) "$reason Предыдущая папка не изменена." else reason

    private fun invalidateProjection(rendered: PreviewFolder) {
        if (snapshot !== rendered) return
        val revoked = rendered.isCurrentProjection() &&
            rendered.uri?.let { !hasPreviewReadGrant(contentResolver, it) } == true
        stopRefresh()
        closeViewer()
        snapshot = PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null))
        // Observed actual revocation must retire the old journal and index.
        // Supersession by another activity is not a request to steal its lease.
        if (revoked) {
            previewObservedRevokedToken = rendered.uri.toString()
            refresh()
        }
    }

    private fun stopRefresh() {
        operationLease?.let(PreviewProjectionFence::invalidate)
        operationLease = null
        activeTicket?.let(gate::cancel)
        activeTicket = null
        loading = false
        cancellation?.cancel()
        run?.cancel()
        cancellation = null
        run = null
    }

    private fun refresh() {
        val ticket = gate.begin() ?: return
        val explicit = pendingRoot
        val revokedToken = previewObservedRevokedToken
        val signal = CancellationSignal()
        val lease = PreviewProjectionFence.begin()
        operationLease = lease
        activeTicket = ticket
        cancellation = signal
        closeViewer()
        snapshot = PreviewFolder()
        loading = true
        run = lifecycleScope.launch {
            val result = try {
                withContext(Dispatchers.IO) {
                    PreviewIndexWorker.withLock {
                        currentCoroutineContext().ensureActive()
                        PreviewProjectionFence.drain()
                        currentCoroutineContext().ensureActive()
                        if (!lease.isCurrent() || signal.isCanceled) PreviewFolder()
                        else readFolder(explicit, revokedToken, signal, lease)
                    }
                }
            } catch (e: CancellationException) {
                if (gate.cancel(ticket)) {
                    activeTicket = null
                    cancellation = null
                    run = null
                    snapshot = PreviewFolder(LibraryView(LibraryStatus.CANCELED, null, null))
                    loading = false
                }
                throw e
            } catch (_: SecurityException) {
                PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null))
            } catch (_: Exception) {
                PreviewFolder(LibraryView(LibraryStatus.UNAVAILABLE, null, null))
            }
            if (gate.accept(ticket)) {
                activeTicket = null
                cancellation = null
                run = null
                if (pendingRoot == explicit) pendingRoot = null
                if (result.view.status !in setOf(LibraryStatus.CONFLICT, LibraryStatus.UNAVAILABLE, LibraryStatus.CANCELED) &&
                    previewObservedRevokedToken == revokedToken) previewObservedRevokedToken = null
                if (!lease.isCurrent() || (result.uri != null &&
                    (result.view.status == LibraryStatus.DENIED || !hasPreviewReadGrant(contentResolver, result.uri)))) {
                    result.close()
                    root = null
                    snapshot = PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null))
                    if (lease.isCurrent() && result.uri != null) {
                        previewObservedRevokedToken = result.uri.toString()
                        refresh()
                    }
                } else {
                    root = result.uri
                    snapshot = result
                }
                loading = run != null
            } else result.close()
        }
    }

    private suspend fun readFolder(explicit: Uri?, revokedToken: String?, signal: CancellationSignal,
                                   lease: ProjectionWorkerFence.Lease): PreviewFolder {
        fun active() = lease.isCurrent() && !signal.isCanceled
        fun failure(status: LibraryStatus) = PreviewFolder(LibraryView(status, null, null))
        fun authorized(token: String): Boolean {
            val uri = Uri.parse(token)
            return isLocalFolder(uri) && hasPreviewReadGrant(contentResolver, uri)
        }
        if (!active()) return failure(LibraryStatus.CANCELED)
        val journal = PreviewRootBindingStore(applicationContext)
        val previous = journal.read()
        val uninitialized = journal.isUninitialized()
        val legacy = if (uninitialized) preferences.getString("local-folder", null) else null
        // A private Room database contains only index metadata, never image bytes.
        val database = PersistentPublicIndex.open(applicationContext)
        try {
            val dao = database.index()
            val resolver = RootSelectionCoordinator(journal, ::authorized, dao::forgetRoot) {
                check(active())
                RootId(UUID.randomUUID().toString())
            }
            val activation = resolver.resolve(uninitialized, legacy, explicit?.toString(), revokedToken)
            if (activation !is RootActivation.Ready) return failure(LibraryStatus.CONFLICT)
            if (!active()) return failure(LibraryStatus.CANCELED)
            val binding = activation.binding ?: return failure(
                if (previous is RootJournal.Active || legacy != null) LibraryStatus.DENIED else LibraryStatus.NOT_LOADED)
            val uri = Uri.parse(binding.sourceToken)
            val grant = binding.grant
            if (!authorized(binding.sourceToken)) return PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null), uri, lease = lease)
            // Release only the known retired selection, never enumerate or release unrelated grants.
            if (active() && explicit != null && previous is RootJournal.Active &&
                previous.binding.sourceToken != binding.sourceToken && explicit == uri) {
                try {
                    contentResolver.releasePersistableUriPermission(Uri.parse(previous.binding.sourceToken),
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) { }
                  catch (_: IllegalArgumentException) { }
            }
            if (!dao.ensureRoot(grant)) return failure(LibraryStatus.CONFLICT)
            val tree = SafReadOnlyTree(contentResolver, uri, grant, { grant.takeIf { active() } }, signal)
            val store = RoomPublicIndexStore(dao)
            val session = LibrarySession(tree, grant, tree.rootDocument, store,
                { it.kind == MediaKind.PHOTO }, { AssetId(UUID.randomUUID().toString()) to LocationId(UUID.randomUUID().toString()) })
            return try {
                val view = session.refresh(System.currentTimeMillis()) { !active() }
                val visibleIds = view.library?.gallery(MediaFilter.PHOTO).orEmpty().mapTo(hashSetOf()) { it.id }
                val photos = if (view.revision != null && tree.isCurrent(grant)) {
                    store.load(grant)?.takeIf { it.sequence == view.revision }?.rows.orEmpty().filter {
                        it.assetId in visibleIds && it.kind == MediaKind.PHOTO && it.availability == Availability.AVAILABLE
                    }.associateBy { it.assetId }
                } else emptyMap()
                if (active() && !authorized(binding.sourceToken))
                    return PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null), uri, lease = lease)
                if (photos.keys != visibleIds) return failure(LibraryStatus.CONFLICT)
                val name = if (tree.isCurrent(grant)) readFolderName(uri, signal) else null
                PreviewFolder(view, uri, photos, name, lease)
            } finally { session.close() }
        } finally { database.close() }
    }

    private fun readFolderName(treeUri: Uri, signal: CancellationSignal): String? {
        val document = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        return try {
            contentResolver.query(document, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null, signal)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0)?.takeIf(String::isNotBlank) else null
                }
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    @Composable
    private fun FolderThumbnail(folder: PreviewFolder, id: AssetId, edgeLimit: Int, modifier: Modifier,
                                scale: ContentScale) {
        var viewportEdge by remember { mutableIntStateOf(0) }
        Box(modifier.onSizeChanged { viewportEdge = maxOf(it.width, it.height) }) {
            if (viewportEdge > 0) {
                // Round upward in small buckets to avoid cache fragmentation from minor row reflows.
                val bucket = PreviewWorkPolicy.thumbnailEdge(viewportEdge, edgeLimit)
                FolderImage(folder, id, bucket, Modifier.matchParentSize(), scale, cacheThumbnail = true)
            }
        }
    }

    @Composable
    private fun FolderImage(folder: PreviewFolder, id: AssetId, edge: Int, modifier: Modifier, scale: ContentScale,
                            reportAspect: ((Double) -> Unit)? = null, imageModifier: Modifier = Modifier,
                            cacheThumbnail: Boolean = false) {
        key(folder, id, edge, cacheThumbnail) {
            var retry by remember { mutableIntStateOf(0) }
            val result by produceState<ThumbnailResult?>(null, retry) {
                value = null
                val decoded = withContext(PhotoDecodeDispatcher) {
                    val worker = currentCoroutineContext()
                    folder.decode(contentResolver, id, edge, cacheThumbnail) { worker.isActive }
                }
                if (snapshot !== folder) {
                    // A thumbnail may be shared by multiple renderers or retained by the cache.
                    if (!cacheThumbnail) (decoded as? ThumbnailResult.Ready)?.bitmap?.recycle()
                } else if (!folder.hasGrant(contentResolver)) {
                    // A thumbnail may be shared by multiple renderers or retained by the cache.
                    if (!cacheThumbnail) (decoded as? ThumbnailResult.Ready)?.bitmap?.recycle()
                    invalidateProjection(folder)
                } else {
                    value = decoded
                }
            }
            val currentResult = result
            val bitmap = (currentResult as? ThumbnailResult.Ready)?.bitmap
            val isViewer = reportAspect != null
            if (bitmap != null) {
                LaunchedEffect(bitmap) {
                    reportAspect?.invoke(bitmap.width.toDouble() / bitmap.height)
                }
                Image(bitmap.asImageBitmap(), folder.photos[id]?.entry?.name,
                    modifier.then(imageModifier), contentScale = scale)
            } else {
                val description = when (currentResult) {
                    null -> "Загрузка фотографии…"
                    ThumbnailResult.Denied -> "Нет доступа к фотографии"
                    ThumbnailResult.Unavailable -> "Фотография отсутствует в текущей медиатеке"
                    is ThumbnailResult.Failed -> "${currentResult.reason.label()} (${currentResult.reason.code})"
                    is ThumbnailResult.Ready -> "Фотография недоступна"
                }
                Box(modifier.semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
                    if (result == null) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else if (isViewer) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(description, color = androidx.compose.ui.graphics.Color(0xFFFAFAFA))
                            TextButton(onClick = { retry++ }) { Text("Повторить") }
                        }
                    } else {
                        Text((currentResult as? ThumbnailResult.Failed)?.reason?.code ?: "!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall)
                    }
                }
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

// A single background metadata worker, separate from visible image decodes.
@OptIn(ExperimentalCoroutinesApi::class)
private val PhotoAspectDispatcher = Dispatchers.IO.limitedParallelism(1)

// Shared across activity recreation; root/index writes and scans never overlap.
private val PreviewIndexWorker = Mutex()
private val PreviewProjectionFence = ProjectionWorkerFence()
// Main-thread-only pending observation, shared across activity recreation.
// Not durable until the exclusive worker writes the retirement journal.
private var previewObservedRevokedToken: String? = null

private fun isLocalFolder(uri: Uri): Boolean =
    uri.scheme == ContentResolver.SCHEME_CONTENT && uri.authority in setOf(
        "com.android.externalstorage.documents",
        "com.android.providers.downloads.documents",
        "com.android.providers.media.documents"
    ) && DocumentsContract.isTreeUri(uri) && uri.pathSegments.size == 2 &&
    uri.pathSegments.first() == "tree" && uri.query == null && uri.fragment == null

private fun DecodeFailure.label(): String = when (this) {
    DecodeFailure.NO_SOURCE -> "Источник фотографии отсутствует"
    DecodeFailure.SOURCE_READ -> "Ошибка чтения файла"
    DecodeFailure.INCOMPLETE -> "Файл содержит неполные данные"
    DecodeFailure.MALFORMED -> "Некорректные данные изображения"
    DecodeFailure.SOURCE_DIMENSIONS -> "Размер исходного изображения превышает предел или некорректен"
    DecodeFailure.OUTPUT_DIMENSIONS -> "Размер результата декодирования превышает предел"
    DecodeFailure.DECODER_ARGUMENT -> "Декодер отклонил параметры изображения"
    DecodeFailure.OTHER_DECODE -> "Неизвестная ошибка декодирования"
    DecodeFailure.PROVIDER_STATE -> "Хранилище временно недоступно"
}
