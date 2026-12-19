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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val phoneE164: String,
    val displayName: String,
    val avatarId: Int,
    val chipsBalance: Long,
    val vipXp: Int,
    val roundsPlayed: Int,
    val winsCount: Int,
    val biggestWinChips: Long,
    val bestMultiplier: Double,
    val referralCode: String,
    val redeemedBonusCodesCsv: String,
    val joinedTournamentIdsCsv: String,
    val lastDailyCheckInEpochDay: Long,
    val checkInStreak: Int,
    val onboardingComplete: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ledger_entries")
data class LedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneE164: String,
    val title: String,
    val gameTag: String,
    val deltaChips: Long,
    val balanceAfter: Long,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_progress", primaryKeys = ["phoneE164", "missionId", "epochDay"])
data class MissionProgressEntity(
    val phoneE164: String,
    val missionId: String,
    val epochDay: Long,
    val title: String,
    val description: String,
    val currentValue: Int,
    val targetValue: Int,
    val rewardChips: Long,
    val claimed: Boolean
)

@Entity(tableName = "tournament_scores", primaryKeys = ["phoneE164", "tournamentId"])
data class TournamentScoreEntity(
    val phoneE164: String,
    val tournamentId: String,
    val scoreChips: Long
)

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players WHERE phoneE164 = :phone LIMIT 1")
    fun observePlayer(phone: String): Flow<PlayerEntity?>

    @Query("SELECT * FROM players WHERE phoneE164 = :phone LIMIT 1")
    suspend fun getPlayer(phone: String): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(player: PlayerEntity)

    @Update
    suspend fun update(player: PlayerEntity)
}

@Dao
interface LedgerDao {
    @Query("SELECT * FROM ledger_entries WHERE phoneE164 = :phone ORDER BY timestampMillis DESC LIMIT 60")
    fun observeLedger(phone: String): Flow<List<LedgerEntity>>

    @Insert
    suspend fun insert(entry: LedgerEntity)
}

@Dao
interface MissionDao {
    @Query("SELECT * FROM mission_progress WHERE phoneE164 = :phone AND epochDay = :epochDay ORDER BY missionId ASC")
    fun observeMissions(phone: String, epochDay: Long): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE phoneE164 = :phone AND epochDay = :epochDay")
    suspend fun getMissions(phone: String, epochDay: Long): List<MissionProgressEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(missions: List<MissionProgressEntity>)

    @Update
    suspend fun update(mission: MissionProgressEntity)
}

@Dao
interface TournamentScoreDao {
    @Query("SELECT * FROM tournament_scores WHERE phoneE164 = :phone")
    fun observeScores(phone: String): Flow<List<TournamentScoreEntity>>

    @Query("SELECT * FROM tournament_scores WHERE phoneE164 = :phone AND tournamentId = :tournamentId LIMIT 1")
    suspend fun getScore(phone: String, tournamentId: String): TournamentScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(score: TournamentScoreEntity)
}

@Database(
    entities = [
        PlayerEntity::class,
        LedgerEntity::class,
        MissionProgressEntity::class,
        TournamentScoreEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun missionDao(): MissionDao
    abstract fun tournamentScoreDao(): TournamentScoreDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "royal_crest_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
