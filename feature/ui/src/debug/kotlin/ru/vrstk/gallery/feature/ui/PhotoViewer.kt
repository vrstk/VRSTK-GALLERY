package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import ru.vrstk.gallery.core.domain.ViewerTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.model.AssetId

@Composable
fun PhotoViewer(
    state: ViewerState,
    generation: Long,
    onOpen: (AssetId) -> Unit,
    onSlideshow: (Boolean) -> Unit,
    onBack: () -> Unit,
    imageContent: @Composable (AssetId, Modifier, (Double) -> Unit) -> Unit
) {
    val safe = ViewerReducer.revalidate(state, generation)
    val window = safe.window
    val latestOnOpen = rememberUpdatedState(onOpen)
    var controlsVisible by remember { mutableStateOf(true) }
    val latestWindow = rememberUpdatedState(window)
    // Dispose the entire gesture/image subtree when its window changes.
    // Keep controls visibility outside this scope so swiping does not reveal controls.
    key(window) {
        var transform by remember { mutableStateOf(ViewerTransform()) }
        var viewport by remember { mutableStateOf(IntSize.Zero) }
        var aspect by remember { mutableStateOf<Double?>(null) }
        val zoomReady = aspect != null
        val bounded = transform.bounded(viewport.width, viewport.height, aspect)
        fun setScale(target: Float, anchor: Offset = Offset(viewport.width / 2f, viewport.height / 2f)) {
            if (aspect == null) return
            transform = transform.change(target.coerceIn(1f, 4f) / transform.scale, 0f, 0f,
                anchor.x - viewport.width / 2f, anchor.y - viewport.height / 2f,
                viewport.width, viewport.height, aspect)
        }
        val latestSetScale = rememberUpdatedState<(Float, Offset) -> Unit> { target, anchor -> setScale(target, anchor) }
        Surface(color = Color(0xFF09090B), contentColor = Color(0xFFFAFAFA)) {
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                if (controlsVisible || window == null) {
                    GalleryIconButton(R.drawable.vrstk_back, "Вернуться в галерею", onClick = onBack)
                }
                val gestures = if (window == null) Modifier else Modifier.pointerInput(window) {
                    val threshold = 48.dp.toPx()
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        var total = Offset.Zero
                        var dragged = false
                        var multiple = false
                        val gestureWindow = latestWindow.value
                        val beganAtFit = transform.scale <= 1f
                        var canceled = false
                        do {
                            // Claim drag movement before the tap recognizer sees the Main pass.
                            // Otherwise its consumption can cancel navigation on later gestures.
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.isConsumed && it.position != it.previousPosition }) {
                                canceled = true
                                break
                            }
                            if (event.changes.count { it.pressed } > 1) multiple = true
                            val pan = event.calculatePan()
                            val zoom = event.calculateZoom()
                            total += pan
                            if (!dragged && (multiple || total.getDistance() > viewConfiguration.touchSlop)) {
                                dragged = true
                            }
                            if (dragged) {
                                if (aspect != null && (multiple || !beganAtFit)) {
                                    val anchor = event.calculateCentroid(useCurrent = false)
                                    if (anchor != Offset.Unspecified) {
                                        transform = transform.change(zoom, pan.x, pan.y,
                                            anchor.x - viewport.width / 2f, anchor.y - viewport.height / 2f,
                                            viewport.width, viewport.height, aspect)
                                    }
                                }
                                // Cancel the tap recognizer even when a second finger lands without moving.
                                event.changes.forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                        if (!canceled && gestureWindow == latestWindow.value && dragged && beganAtFit && !multiple &&
                            abs(total.x) > threshold && abs(total.x) > abs(total.y)) {
                            if (total.x > 0) gestureWindow?.previous?.let(latestOnOpen.value)
                            else gestureWindow?.next?.let(latestOnOpen.value)
                        }
                    }
                }
                val toggleControls = if (window == null) Modifier else Modifier
                    .pointerInput(window, zoomReady) {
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
                    }
                Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()
                    .onSizeChanged { size ->
                        viewport = size
                        transform = transform.bounded(size.width, size.height, aspect)
                    }.then(gestures).then(toggleControls),
                    contentAlignment = Alignment.Center) {
                    if (window == null) Text("Нет доступного изображения")
                    else imageContent(window.current, Modifier.fillMaxSize().graphicsLayer {
                        scaleX = bounded.scale
                        scaleY = bounded.scale
                        translationX = bounded.x
                        translationY = bounded.y
                    }) { ratio ->
                        aspect = ratio
                        transform = transform.bounded(viewport.width, viewport.height, aspect)
                    }
                }
                if (window != null && controlsVisible) {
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
