package com.macave.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class TypeCount(val label: String, val total: Int)

@Dao
interface BottleDao {

    @Query("SELECT * FROM bottles ORDER BY name COLLATE NOCASE ASC, vintage ASC")
    fun observeAll(): Flow<List<Bottle>>

    @Query("SELECT * FROM bottles WHERE id = :id")
    fun observeById(id: Long): Flow<Bottle?>

    @Query("SELECT * FROM bottles WHERE id = :id")
    suspend fun getById(id: Long): Bottle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bottle: Bottle): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bottles: List<Bottle>)

    @Update
    suspend fun update(bottle: Bottle)

    @Delete
    suspend fun delete(bottle: Bottle)

    @Query("DELETE FROM bottles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT wineType AS label, SUM(quantity) AS total FROM bottles GROUP BY wineType ORDER BY total DESC")
    fun observeCountsByType(): Flow<List<TypeCount>>

    @Query("SELECT region AS label, SUM(quantity) AS total FROM bottles WHERE region != '' GROUP BY region ORDER BY total DESC")
    fun observeCountsByRegion(): Flow<List<TypeCount>>

    @Query("SELECT cepage AS label, SUM(quantity) AS total FROM bottles WHERE cepage != '' GROUP BY cepage ORDER BY total DESC")
    fun observeCountsByCepage(): Flow<List<TypeCount>>

    @Query("SELECT cellar AS label, SUM(quantity) AS total FROM bottles WHERE cellar != '' GROUP BY cellar ORDER BY total DESC")
    fun observeCountsByCellar(): Flow<List<TypeCount>>

    @Query("SELECT SUM(quantity) FROM bottles")
    fun observeTotalBottles(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM bottles")
    suspend fun count(): Int
}
