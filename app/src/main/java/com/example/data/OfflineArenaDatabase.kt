package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "match_records")
data class MatchRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameId: String,
    val score: Int,
    val eliminations: Int,
    val won: Boolean,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_games")
data class FavoriteGame(
    @PrimaryKey val gameId: String
)

@Dao
interface GameArenaDao {
    @Query("SELECT * FROM match_records ORDER BY timestamp DESC")
    fun getAllMatches(): Flow<List<MatchRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(record: MatchRecord)

    @Query("DELETE FROM match_records")
    suspend fun clearAllMatches()

    @Query("SELECT * FROM favorite_games")
    fun getAllFavorites(): Flow<List<FavoriteGame>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteGame)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun removeFavorite(gameId: String)
}

@Database(
    entities = [MatchRecord::class, FavoriteGame::class],
    version = 1,
    exportSchema = false
)
abstract class OfflineArenaDatabase : RoomDatabase() {
    abstract fun gameArenaDao(): GameArenaDao

    companion object {
        @Volatile
        private var INSTANCE: OfflineArenaDatabase? = null

        fun getInstance(context: Context): OfflineArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OfflineArenaDatabase::class.java,
                    "offline_arena_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
