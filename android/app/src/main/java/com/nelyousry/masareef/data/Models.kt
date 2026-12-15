package com.nelyousry.masareef.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cats")
data class Cat(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String = "\uD83C\uDFF7\uFE0F",
    val color: Long = 0xFF94A3B8,
    val budget: Double = 0.0,
    val archived: Boolean = false
)

@Entity(tableName = "wallets")
data class Wallet(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String = "\uD83D\uDCB5",
    val color: Long = 0xFF2DD4A7,
    val opening: Double = 0.0,
    val archived: Boolean = false
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey val id: String,
    val name: String,
    val target: Double = 0.0,
    val saved: Double = 0.0,
    val icon: String = "\uD83C\uDFAF",
    val archived: Boolean = false
)

@Entity(tableName = "txs")
data class Tx(
    @PrimaryKey val id: String,
    val type: String,
    val amount: Double,
    val catId: String,
    val note: String = "",
    val walletId: String = "",
    val goalId: String = "",
    val date: String,
    val createdAt: Long
)

@Dao
interface MasareefDao {
    @Query("SELECT * FROM goals WHERE archived = 0 ORDER BY name")
    fun goals(): Flow<List<Goal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(g: Goal)

    @Query("SELECT * FROM wallets WHERE archived = 0 ORDER BY name")
    fun wallets(): Flow<List<Wallet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(w: Wallet)

    @Query("SELECT * FROM cats WHERE archived = 0 ORDER BY name")
    fun cats(): Flow<List<Cat>>

    @Query("SELECT * FROM txs WHERE date LIKE :month || '%' ORDER BY date DESC, createdAt DESC")
    fun monthTxs(month: String): Flow<List<Tx>>

    @Query("SELECT * FROM txs ORDER BY date DESC, createdAt DESC LIMIT 300")
    fun allTxs(): Flow<List<Tx>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCat(c: Cat)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTx(t: Tx)

    @Update
    suspend fun updateTx(t: Tx)

    @Delete
    suspend fun deleteTx(t: Tx)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCats(list: List<Cat>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTxs(list: List<Tx>)

    @Query("DELETE FROM txs")
    suspend fun clearTxs()

    @Query("DELETE FROM cats")
    suspend fun clearCats()
}

@Database(entities = [Cat::class, Tx::class, Wallet::class, Goal::class], version = 4, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): MasareefDao

    companion object {
        @Volatile
        private var inst: AppDb? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `wallets` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`icon` TEXT NOT NULL, `color` INTEGER NOT NULL, `opening` REAL NOT NULL, " +
                        "`archived` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL("ALTER TABLE `txs` ADD COLUMN `walletId` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `goals` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`target` REAL NOT NULL, `saved` REAL NOT NULL, `icon` TEXT NOT NULL, " +
                        "`archived` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `txs` ADD COLUMN `goalId` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(c: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "masareef.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                .also { inst = it }
        }
    }
}
