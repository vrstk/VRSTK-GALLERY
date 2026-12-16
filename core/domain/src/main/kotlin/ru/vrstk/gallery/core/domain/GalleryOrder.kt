package ru.vrstk.gallery.core.domain

import java.text.CollationKey
import java.text.Collator
import java.util.Locale
import ru.vrstk.gallery.core.model.AssetId
import ru.vrstk.gallery.core.model.PublicMedia

// Only metadata from the already authorized projection; never adds media to it.
data class GalleryFileFacts(val modifiedAtMillis: Long? = null, val sizeBytes: Long? = null)

enum class GalleryOrder {
    NAME_ASC, NAME_DESC, MODIFIED_NEWEST, MODIFIED_OLDEST, SIZE_LARGEST, SIZE_SMALLEST;

    companion object {
        fun restore(name: String?): GalleryOrder = entries.firstOrNull { it.name == name } ?: NAME_ASC
    }

    fun arrange(items: List<PublicMedia>, facts: Map<AssetId, GalleryFileFacts>): List<PublicMedia> {
        val collator = Collator.getInstance(Locale.forLanguageTag("ru"))
        val nameKeys = mutableMapOf<String, CollationKey>()
        fun nameKey(title: String) = nameKeys.getOrPut(title) { collator.getCollationKey(title) }
        val nameComparator = when (this) {
            NAME_ASC, NAME_DESC -> compareBy<PublicMedia> { nameKey(it.title) }
            else -> Comparator<PublicMedia> { a, b -> collator.compare(a.title, b.title) }
        }
        val names = nameComparator.thenBy { it.title }
        val tie = names.thenBy { it.id.value }
        fun date(item: PublicMedia) = facts[item.id]?.modifiedAtMillis?.takeIf { it > 0 }
        fun size(item: PublicMedia) = facts[item.id]?.sizeBytes?.takeIf { it >= 0 }
        val comparator = when (this) {
            NAME_ASC -> tie
            NAME_DESC -> names.reversed().thenBy { it.id.value }
            MODIFIED_NEWEST -> compareBy<PublicMedia> { date(it) == null }.thenByDescending { date(it) }.then(tie)
            MODIFIED_OLDEST -> compareBy<PublicMedia> { date(it) == null }.thenBy { date(it) }.then(tie)
            SIZE_LARGEST -> compareBy<PublicMedia> { size(it) == null }.thenByDescending { size(it) }.then(tie)
            SIZE_SMALLEST -> compareBy<PublicMedia> { size(it) == null }.thenBy { size(it) }.then(tie)
        }
        return items.sortedWith(comparator)
    }
}
