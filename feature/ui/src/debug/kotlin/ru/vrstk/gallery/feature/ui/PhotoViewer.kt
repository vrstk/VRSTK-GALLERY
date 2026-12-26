package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.collect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.domain.ViewerTransform
import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.model.AssetId

@Composable
fun PhotoViewer(
    state: ViewerState,
    generation: Long,
    position: Int,
    pageCount: Int,
    onOpen: (AssetId) -> Unit,
    onSlideshow: (Boolean) -> Unit,
    onBack: () -> Unit,
    imageContent: @Composable (AssetId, Modifier, (Double) -> Unit) -> Unit
) {
    val safe = ViewerReducer.revalidate(state, generation)
    val window = safe.window
    var controlsVisible by remember { mutableStateOf(true) }
    Surface(color = Color(0xFF09090B), contentColor = Color(0xFFFAFAFA)) {
        if (window == null || position !in 0 until pageCount) {
            Column {
                GalleryIconButton(R.drawable.vrstk_back, "Вернуться в галерею", onClick = onBack)
                Text("Нет доступного изображения")
            }
        } else {
            // Stable pager for the entire scoped selection. Only the three authorized
            // slots may render; the pager never receives the full asset list.
            val pager = rememberPagerState(initialPage = position, pageCount = { pageCount })
            var transform by remember(window.current) { mutableStateOf(ViewerTransform()) }
            var viewport by remember(window.current) { mutableStateOf(IntSize.Zero) }
            var aspect by remember(window.current) { mutableStateOf<Double?>(null) }
            val zoomReady = aspect != null
            val bounded = transform.bounded(viewport.width, viewport.height, aspect)
            fun setScale(target: Float, anchor: Offset = Offset(viewport.width / 2f, viewport.height / 2f)) {
                if (aspect == null) return
                transform = transform.change(target.coerceIn(1f, 4f) / transform.scale, 0f, 0f,
                    anchor.x - viewport.width / 2f, anchor.y - viewport.height / 2f,
                    viewport.width, viewport.height, aspect)
            }
            val latestSetScale = rememberUpdatedState<(Float, Offset) -> Unit> { target, anchor -> setScale(target, anchor) }
            val transformState = rememberTransformableState { centroid, zoom, pan, _ ->
                if (aspect != null) {
                    val anchor = if (centroid.isSpecified) centroid else Offset(viewport.width / 2f, viewport.height / 2f)
                    transform = transform.change(zoom, pan.x, pan.y,
                        anchor.x - viewport.width / 2f, anchor.y - viewport.height / 2f,
                        viewport.width, viewport.height, aspect)
                }
            }
            // External navigation (buttons/slideshow) and settled gestures share
            // the same validated neighbor transition. Restart on authorized position.
            // Capture window and callback together; never mix a stale page index with a new window.
            LaunchedEffect(pager, position, window) {
                if (pager.currentPage != position || pager.settledPage != position) pager.scrollToPage(position)
                snapshotFlow { pager.settledPage }.collect { page ->
                    val target = when (page) {
                        position - 1 -> window.previous
                        position + 1 -> window.next
                        else -> null
                    }
                    if (target != null) onOpen(target)
                    else if (page != position) pager.scrollToPage(position)
                }
            }
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                if (controlsVisible) {
                    GalleryIconButton(R.drawable.vrstk_back, "Вернуться в галерею", onClick = onBack)
                }
                HorizontalPager(
                    state = pager,
                    userScrollEnabled = bounded.scale <= 1f,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { page ->
                    val id = when (page) {
                        position - 1 -> window.previous
                        position -> window.current
                        position + 1 -> window.next
                        else -> null
                    }
                    val active = page == position
                    Box(Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
                        if (id != null) {
                            if (active) {
                                Box(Modifier.fillMaxSize()
                                    .onSizeChanged { size ->
                                        viewport = size
                                        transform = transform.bounded(size.width, size.height, aspect)
                                    }
                                    .transformable(transformState, canPan = { bounded.scale > 1f })
                                    .pointerInput(id, zoomReady) {
                                        detectTapGestures(
                                            onTap = { controlsVisible = !controlsVisible },
                                            onDoubleTap = if (zoomReady) { point ->
                                                latestSetScale.value(if (transform.scale > 1f) 1f else 2f, point)
                                            } else null
                                        )
                                    }
                                    .semantics {
                                        onClick(label = if (controlsVisible) "Скрыть управление" else "Показать управление") {
                                            controlsVisible = !controlsVisible
                                            true
                                        }
                                    }, contentAlignment = Alignment.Center) {
                                    imageContent(id, Modifier.fillMaxSize().graphicsLayer {
                                        scaleX = bounded.scale
                                        scaleY = bounded.scale
                                        translationX = bounded.x
                                        translationY = bounded.y
                                    }) { ratio ->
                                        aspect = ratio
                                        transform = transform.bounded(viewport.width, viewport.height, aspect)
                                    }
                                }
                            } else {
                                imageContent(id, Modifier.fillMaxSize()) { }
                            }
                        }
                    }
                }
                if (controlsVisible) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth >= 336.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                NavigationControls(window, safe, onOpen, onSlideshow)
                                ZoomControls(bounded.scale, zoomReady) { setScale(it) }
                            }
                        } else {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Row { NavigationControls(window, safe, onOpen, onSlideshow) }
                                Row { ZoomControls(bounded.scale, zoomReady) { setScale(it) } }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationControls(
    window: ru.vrstk.gallery.core.domain.ViewerWindow,
    state: ViewerState,
    onOpen: (AssetId) -> Unit,
    onSlideshow: (Boolean) -> Unit
) {
    GalleryIconButton(R.drawable.vrstk_back, "Предыдущая фотография", window.previous != null) {
        window.previous?.let(onOpen)
    }
    GalleryIconButton(R.drawable.vrstk_next, "Следующая фотография", window.next != null) {
        window.next?.let(onOpen)
    }
    GalleryIconButton(
        if (state.slideshow) R.drawable.vrstk_pause else R.drawable.vrstk_play,
        if (state.slideshow) "Остановить слайд-шоу" else "Начать слайд-шоу",
        state.slideshow || window.next != null
    ) { onSlideshow(!state.slideshow) }
}

@Composable
private fun ZoomControls(zoom: Float, ready: Boolean, onZoom: (Float) -> Unit) {
    GalleryIconButton(R.drawable.vrstk_minus, "Уменьшить масштаб", ready && zoom > 1f) { onZoom((zoom - 1f).coerceAtLeast(1f)) }
    GalleryIconButton(R.drawable.vrstk_plus, "Увеличить масштаб", ready && zoom < 4f) { onZoom((zoom + 1f).coerceAtMost(4f)) }
    GalleryIconButton(R.drawable.vrstk_reset, "Сбросить масштаб", ready && zoom > 1f) { onZoom(1f) }
}
