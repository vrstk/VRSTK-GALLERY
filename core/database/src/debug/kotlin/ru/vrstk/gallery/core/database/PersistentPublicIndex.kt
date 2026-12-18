package ru.vrstk.gallery.core.database

import android.content.Context
import androidx.room.Room

// LG02 candidate: do not activate until binding persistence, worker fencing and
// native transaction/reopen tests pass. The manifest disables application backup.
// Use a new private database (0.1.3 used only in-memory Room); no destructive fallback.
object PersistentPublicIndex {
    fun open(context: Context): PublicIndexDatabase =
        Room.databaseBuilder(context.applicationContext, PublicIndexDatabase::class.java,
            "local-public-index-v1.db").build()
}
