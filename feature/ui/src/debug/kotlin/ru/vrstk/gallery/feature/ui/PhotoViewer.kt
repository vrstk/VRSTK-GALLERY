package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.model.AssetId

// Candidate UI only. Host must dispose old rendered content and cancel reads upon grant change.
// Rendering and gesture/timer integration are separate; buttons request fresh authorized windows.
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
    val safe = ViewerReducer.revalidate(state,generation)
    val window = safe.window
    val latestOnOpen = rememberUpdatedState(onOpen)
    Surface(color = Color(0xFF09090B), contentColor = Color(0xFFFAFAFA)) {
        Column(Modifier.fillMaxSize().systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) { Text("Назад", color = Color(0xFFFAFAFA)) }
                Text("Просмотр", modifier = Modifier.padding(12.dp))
            }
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
                Column(Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState()).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { window.previous?.let(onOpen) }, enabled = window.previous != null) { Text("Назад") }
                        OutlinedButton(onClick = { window.next?.let(onOpen) }, enabled = window.next != null) { Text("Вперёд") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { onZoom(-1) }, enabled = safe.zoom > 1) { Text("−") }
                        Text("${safe.zoom}×", modifier = Modifier.padding(12.dp))
                        OutlinedButton(onClick = { onZoom(1) }, enabled = safe.zoom < 4) { Text("+") }
                        TextButton(onClick = { onZoom(1 - safe.zoom) }) { Text("Сброс") }
                    }
                    TextButton(onClick = { onSlideshow(!safe.slideshow) },
                        enabled = safe.slideshow || window.next != null) {
                        Text(if (safe.slideshow) "Остановить слайд-шоу" else "Слайд-шоу")
                    }
                }
            }
        }
    }
}
