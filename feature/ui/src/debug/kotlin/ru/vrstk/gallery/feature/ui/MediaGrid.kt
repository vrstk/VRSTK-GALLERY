package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.model.AssetId
import ru.vrstk.gallery.core.model.GalleryLayout
import ru.vrstk.gallery.core.model.MediaKind
import ru.vrstk.gallery.core.model.PublicMedia

// Only already-authorized public projections may reach this component.
// Thumbnail rendering and opening files require separately verified ports.
// No fake images, file handles or network access.
@Composable
fun MediaGrid(items: List<PublicMedia>, layout: GalleryLayout, modifier: Modifier = Modifier,
              onSelect: ((AssetId) -> Unit)? = null,
              thumbnail: (@Composable (PublicMedia, Modifier) -> Unit)? = null) {
    if (items.isEmpty()) {
        Box(modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Нет доступных медиа")
        }
        return
    }
    if (layout == GalleryLayout.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            modifier = modifier,
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items, key = { it.id.value }) { item ->
                OutlinedCard(Modifier.fillMaxWidth().then(
                    if (onSelect == null) Modifier else Modifier.clickable { onSelect(item.id) }
                )) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(Modifier.fillMaxWidth().aspectRatio(1f), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Box(contentAlignment = Alignment.Center) {
                                if (thumbnail == null) Text(kindLabel(item.kind), style = MaterialTheme.typography.labelMedium)
                                else thumbnail(item, Modifier.fillMaxSize())
                            }
                        }
                        Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    } else {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(items, key = { it.id.value }) { item ->
                OutlinedCard(Modifier.fillMaxWidth().then(
                    if (onSelect == null) Modifier else Modifier.clickable { onSelect(item.id) }
                )) {
                    Row(Modifier.padding(12.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (thumbnail == null) Text(kindLabel(item.kind), style = MaterialTheme.typography.labelMedium)
                        else thumbnail(item, Modifier.size(56.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(item.title, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private fun kindLabel(kind: MediaKind) = when (kind) {
    MediaKind.PHOTO -> "Фото"
    MediaKind.VIDEO -> "Видео"
    MediaKind.GIF -> "GIF"
}
