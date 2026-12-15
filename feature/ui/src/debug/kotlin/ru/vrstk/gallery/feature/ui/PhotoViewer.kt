package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.model.AssetId

@Composable
fun PhotoViewer(
    state: ViewerState,
    generation: Long,
    onOpen: (AssetId) -> Unit,
    onZoom: (Int) -> Unit,
    onSlideshow: (Boolean) -> Unit,
    onBack: () -> Unit,
    imageContent: @Composable (AssetId, Int) -> Unit
) {
    val safe = ViewerReducer.revalidate(state, generation)
    val window = safe.window
    val latestOnOpen = rememberUpdatedState(onOpen)
    Surface(color = Color(0xFF09090B), contentColor = Color(0xFFFAFAFA)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            GalleryIconButton(R.drawable.vrstk_back, "Вернуться в галерею", onClick = onBack)
            val swipe = Modifier.pointerInput(window) {
                val threshold = 48.dp.toPx()
                var distance = 0f
                detectHorizontalDragGestures(
                    onDragStart = { distance = 0f },
                    onDragEnd = {
                        if (distance > threshold) window?.previous?.let(latestOnOpen.value)
                        if (distance < -threshold) window?.next?.let(latestOnOpen.value)
                    }
                ) { change, amount ->
                    change.consume()
                    distance += amount
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().then(swipe), contentAlignment = Alignment.Center) {
                if (window == null) Text("Нет доступного изображения")
                else imageContent(window.current, safe.zoom)
            }
            if (window != null) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth >= 336.dp) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            NavigationControls(window, safe, onOpen, onSlideshow)
                            ZoomControls(safe.zoom, onZoom)
                        }
                    } else {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row { NavigationControls(window, safe, onOpen, onSlideshow) }
                            Row { ZoomControls(safe.zoom, onZoom) }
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
private fun ZoomControls(zoom: Int, onZoom: (Int) -> Unit) {
    GalleryIconButton(R.drawable.vrstk_minus, "Уменьшить масштаб", zoom > 1) { onZoom(-1) }
    GalleryIconButton(R.drawable.vrstk_plus, "Увеличить масштаб", zoom < 4) { onZoom(1) }
    GalleryIconButton(R.drawable.vrstk_reset, "Сбросить масштаб", zoom > 1) { onZoom(1 - zoom) }
}
