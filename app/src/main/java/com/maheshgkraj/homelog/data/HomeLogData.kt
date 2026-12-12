package com.maheshgkraj.homelog.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

enum class UtilityCategory(val label: String, val unit: String) {
    ELECTRICITY("Electricity", "kWh"),
    GAS("Gas / LPG", "cyl"),
    HOUSE_RENT("House Rent", ""),
    VEGETABLES("Vegetables", "kg"),
    FRUITS("Fruits", "kg"),
    SCHOOL_FEES("School Fees", ""),
    AUTO_FEES("Auto Fees", ""),
    FUEL("Fuel", "L"),
    TRAVEL("Travel", "km"),
    COOKING_STAPLES("Cooking Staples", "kg"),
    WATER("Water", "L"),
    INTERNET("Internet & Mobile", ""),
    HEALTH("Health & Medical", ""),
    HOUSEHOLD("Household & Cleaning", ""),
    OTHER("Other", "")
}

@Entity(tableName = "utility_entries")
data class UtilityEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val amount: Double,
    val reading: Double? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val note: String = "",
    val attachmentPath: String? = null
)

@Dao
interface UtilityDao {
    @Query("SELECT * FROM utility_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<UtilityEntry>>

    @Query("SELECT * FROM utility_entries WHERE dateMillis >= :startOfMonth ORDER BY dateMillis DESC, id DESC")
    fun observeSince(startOfMonth: Long): Flow<List<UtilityEntry>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM utility_entries WHERE dateMillis >= :startOfMonth")
    fun observeMonthlyTotal(startOfMonth: Long): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: UtilityEntry)

    @Delete
    suspend fun delete(entry: UtilityEntry)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE utility_entries ADD COLUMN attachmentPath TEXT")
    }
}

@Database(entities = [UtilityEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun utilityDao(): UtilityDao
}
