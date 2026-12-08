package ru.vrstk.foundation.probe

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

// Synthetic compile-only fixture, never used with real data or an Activity.
@Composable
fun ProbeScreen() {
    val state = remember { mutableStateOf("VRSTK synthetic probe") }
    MaterialTheme { Text(state.value) }
}

@Entity(tableName = "probe_items")
data class ProbeEntity(@PrimaryKey val id: Long, val title: String)

@Dao
interface ProbeDao {
    @Insert
    suspend fun insert(item: ProbeEntity)

    @Query("SELECT * FROM probe_items WHERE id = :id")
    suspend fun find(id: Long): ProbeEntity?
}

@Database(entities = [ProbeEntity::class], version = 1, exportSchema = true)
abstract class ProbeDatabase : RoomDatabase() {
    abstract fun items(): ProbeDao
}
