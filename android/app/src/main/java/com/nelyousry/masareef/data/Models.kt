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

@Entity(tableName = "txs")
data class Tx(
    @PrimaryKey val id: String,
    val type: String,
    val amount: Double,
    val catId: String,
    val note: String = "",
    val date: String,
    val createdAt: Long
)

@Dao
interface MasareefDao {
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

@Database(entities = [Cat::class, Tx::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): MasareefDao

    companion object {
        @Volatile
        private var inst: AppDb? = null

        fun get(c: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(c.applicationContext, AppDb::class.java, "masareef.db")
                .build()
                .also { inst = it }
        }
    }
}
