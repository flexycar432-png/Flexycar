package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.GameEntity
import com.example.data.model.SeedCatalog
import com.example.data.model.SessionHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY isFeatured DESC, isPopular DESC, rating DESC")
    fun observeAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :gameId LIMIT 1")
    fun observeGame(gameId: String): Flow<GameEntity?>

    @Query("SELECT * FROM games WHERE steamAppId = :appId LIMIT 1")
    suspend fun findBySteamAppId(appId: Int): GameEntity?

    @Query("SELECT * FROM games")
    suspend fun getAllOnce(): List<GameEntity>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun countGames(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(game: GameEntity)

    @Query("UPDATE games SET isFavorite = :favorite WHERE id = :gameId")
    suspend fun setFavorite(gameId: String, favorite: Boolean)

    @Query("UPDATE games SET isSteamOwned = :owned, playtimeMinutes = :playtime WHERE id = :gameId")
    suspend fun updateSteamOwnership(gameId: String, owned: Boolean, playtime: Int)

    @Query("UPDATE games SET lastPlayedTimestamp = :timestamp, playtimeMinutes = playtimeMinutes + :addedMinutes WHERE id = :gameId")
    suspend fun recordGamePlayed(gameId: String, timestamp: Long, addedMinutes: Int)

    @Query("SELECT * FROM session_history ORDER BY timestamp DESC LIMIT 50")
    fun observeSessionHistory(): Flow<List<SessionHistoryEntity>>

    @Insert
    suspend fun insertSession(session: SessionHistoryEntity)

    @Query("DELETE FROM session_history")
    suspend fun clearHistory()
}

@Database(
    entities = [GameEntity::class, SessionHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "play_verse.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class PlayVerseRepository(private val gameDao: GameDao) {
    val allGames: Flow<List<GameEntity>> = gameDao.observeAllGames()
    val sessionHistory: Flow<List<SessionHistoryEntity>> = gameDao.observeSessionHistory()

    fun observeGame(gameId: String): Flow<GameEntity?> = gameDao.observeGame(gameId)

    suspend fun ensureSeeded() {
        val existingById = gameDao.getAllOnce().associateBy { it.id }
        val merged = SeedCatalog.games.map { seed ->
            val old = existingById[seed.id]
            if (old != null) {
                seed.copy(
                    isFavorite = old.isFavorite,
                    isSteamOwned = old.isSteamOwned,
                    playtimeMinutes = old.playtimeMinutes,
                    lastPlayedTimestamp = old.lastPlayedTimestamp
                )
            } else {
                seed
            }
        }
        gameDao.upsertAll(merged)
    }

    suspend fun toggleFavorite(gameId: String, currentlyFavorite: Boolean) {
        gameDao.setFavorite(gameId, !currentlyFavorite)
    }

    suspend fun markSteamOwned(appId: Int, title: String, playtimeMinutes: Int) {
        val existing = gameDao.findBySteamAppId(appId)
        if (existing != null) {
            gameDao.updateSteamOwnership(existing.id, true, maxOf(existing.playtimeMinutes, playtimeMinutes))
        } else {
            val imported = GameEntity(
                id = "steam_$appId",
                title = title,
                subtitle = "Synced from Steam Library",
                category = "OPEN_WORLD",
                platform = "PC",
                artworkKey = listOf("coastal_heist", "horizon_race", "western_frontier", "cyber_night")[kotlin.math.abs(appId) % 4],
                description = "Imported directly from your connected Steam Web API library (AppID $appId). Launch remotely via Steam Link or pair with a Sunshine/Moonlight cloud host.",
                rating = 4.6f,
                releaseYear = 2024,
                publisher = "Steam Library",
                recommendedSpec = "1080p 60FPS • Steam Link",
                supportedDevices = "Controller|Keyboard & Mouse|Touch Controls",
                steamAppId = appId,
                androidPackage = null,
                sunshineAppName = title,
                isFeatured = false,
                isPopular = false,
                isFavorite = false,
                isSteamOwned = true,
                playtimeMinutes = playtimeMinutes,
                badgeText = "STEAM OWNED",
                accentHex = 0xFF29B6F6
            )
            gameDao.upsertGame(imported)
        }
    }

    suspend fun logSession(
        gameId: String,
        gameTitle: String,
        mode: String,
        qualityLabel: String,
        durationSeconds: Int,
        isDemo: Boolean
    ) {
        val now = System.currentTimeMillis()
        gameDao.insertSession(
            SessionHistoryEntity(
                gameId = gameId,
                gameTitle = gameTitle,
                mode = mode,
                qualityLabel = qualityLabel,
                timestamp = now,
                durationSeconds = durationSeconds,
                isDemo = isDemo
            )
        )
        val addedMinutes = (durationSeconds / 60).coerceAtLeast(1)
        gameDao.recordGamePlayed(gameId, now, addedMinutes)
    }

    suspend fun clearHistory() {
        gameDao.clearHistory()
    }
}
