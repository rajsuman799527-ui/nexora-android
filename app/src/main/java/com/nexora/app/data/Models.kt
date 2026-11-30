package com.nexora.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/** A World = one complete phone environment. */
@Entity(tableName = "worlds")
data class WorldEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,          // key resolved in WorldIcons
    val accent: Long,          // ARGB
    val packages: String,      // comma separated app package names
    val sortOrder: Int,
    val lastTaskNote: String = "",   // World Memory: last context saved for this World
    val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface WorldDao {
    @Query("SELECT * FROM worlds ORDER BY sortOrder")
    fun observeAll(): Flow<List<WorldEntity>>
    @Query("SELECT COUNT(*) FROM worlds") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(w: WorldEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertAll(w: List<WorldEntity>)
    @Delete suspend fun delete(w: WorldEntity)
}

@Database(entities = [WorldEntity::class], version = 1, exportSchema = false)
abstract class NexoraDb : RoomDatabase() {
    abstract fun worlds(): WorldDao
    companion object {
        @Volatile private var inst: NexoraDb? = null
        fun get(ctx: android.content.Context): NexoraDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, NexoraDb::class.java, "nexora.db").build().also { inst = it }
        }
    }
}
