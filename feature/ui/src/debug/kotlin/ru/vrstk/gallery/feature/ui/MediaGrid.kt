package ru.vrstk.gallery.feature.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import ru.vrstk.gallery.core.domain.JustifiedLayout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.vrstk.gallery.core.model.AssetId
import ru.vrstk.gallery.core.model.GalleryLayout
import ru.vrstk.gallery.core.model.PublicMedia
import ru.vrstk.gallery.core.model.ThumbnailSize

@Composable
fun MediaGrid(
    items: List<PublicMedia>,
    layout: GalleryLayout,
    modifier: Modifier = Modifier,
    onSelect: ((AssetId) -> Unit)? = null,
    thumbnail: (@Composable (PublicMedia, Modifier) -> Unit)? = null,
    bottomPadding: Dp = 3.dp,
    aspectRatios: Map<AssetId, Double>? = null,
    fitThumbnail: (@Composable (PublicMedia, Modifier) -> Unit)? = null,
    thumbnailSize: ThumbnailSize = ThumbnailSize.MEDIUM,
    showFilenames: Boolean = false
) {
    val padding = PaddingValues(start = 3.dp, end = 3.dp, top = 3.dp, bottom = bottomPadding)
    val tile = RoundedCornerShape(4.dp)
    if (layout == GalleryLayout.JUSTIFIED && aspectRatios != null && fitThumbnail != null) {
        BoxWithConstraints(modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val side = with(density) { 3.dp.roundToPx() }
            val width = (constraints.maxWidth - 2 * side).coerceIn(1, 100_000)
            val height = with(density) { thumbnailSize.rowDp.dp.roundToPx() }.coerceIn(1, 100_000)
            val gap = side.coerceIn(0, width)
            val rows = remember(items, aspectRatios, width, height, gap) {
                JustifiedLayout.rows(items.map { aspectRatios[it.id] }, width, height, gap)
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items(rows, key = { items[it.first].id.value }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(with(density) { gap.toDp() })) {
                        row.widths.forEachIndexed { index, cellWidth ->
                            val photo = items[row.first + index]
                            Column(Modifier.width(with(density) { cellWidth.toDp() }).openPhoto(photo, onSelect)) {
                                Box(Modifier.fillMaxWidth().height(with(density) { row.height.toDp() })
                                    .clip(tile).background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center) {
                                    fitThumbnail(photo, Modifier.fillMaxSize())
                                }
                                if (showFilenames) TileFilename(photo)
                            }
                        }
                    }
                }
            }
        }
    } else if (layout != GalleryLayout.LIST) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = thumbnailSize.gridDp.dp), modifier = modifier,
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(items, key = { it.id.value }) { photo ->
                Column(Modifier.fillMaxWidth().openPhoto(photo, onSelect)) {
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(1f).clip(tile)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbnail == null) GalleryIcon(R.drawable.vrstk_gallery, photo.title)
                        else thumbnail(photo, Modifier.fillMaxSize())
                    }
                    if (showFilenames) TileFilename(photo)
                }
            }
        }
    } else {
        LazyColumn(modifier, contentPadding = padding, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            items(items, key = { it.id.value }) { photo ->
                Row(
                    Modifier.fillMaxWidth().clip(tile).background(MaterialTheme.colorScheme.surface)
                        .openPhoto(photo, onSelect).heightIn(min = 60.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (thumbnail != null) thumbnail(photo, Modifier.size(52.dp).clip(tile))
                    else GalleryIcon(R.drawable.vrstk_gallery)
                    Text(photo.title, Modifier.padding(start = 12.dp).weight(1f),
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun TileFilename(photo: PublicMedia) {
    Text(photo.title, Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

private fun Modifier.openPhoto(photo: PublicMedia, onSelect: ((AssetId) -> Unit)?): Modifier =
    if (onSelect == null) this else clickable(role = Role.Button, onClickLabel = "Открыть фотографию") { onSelect(photo.id) }
