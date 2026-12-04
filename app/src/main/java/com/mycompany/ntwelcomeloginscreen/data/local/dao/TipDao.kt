// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TipDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTip(item: TipEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTips(items: List<TipEntity>)

    @Update
    suspend fun updateTip(item: TipEntity)

    @Delete
    suspend fun deleteTip(item: TipEntity)

    @Query("SELECT * FROM tips")
    suspend fun getAllTips(): List<TipEntity>

    @Query("SELECT * FROM tips")
    fun observeAllTips(): Flow<List<TipEntity>>

    @Query("SELECT * FROM tips WHERE tipId = :id LIMIT 1")
    suspend fun getTipById(id: String): TipEntity?

    @Query("SELECT COUNT(*) FROM tips")
    suspend fun countTips(): Int

    @Query("SELECT * FROM tips WHERE createdByUserId = :createdByUserId")
    fun observeTipsByCreatedByUserId(createdByUserId: String): Flow<List<TipEntity>>

    @Query("SELECT * FROM tips WHERE releaseWeek <= :studyWeek AND status = :status ORDER BY releaseWeek DESC")
    fun observeReleasedTips(studyWeek: Int, status: String): Flow<List<TipEntity>>

    @Query("SELECT * FROM tips WHERE tipId = :tipId LIMIT 1")
    fun observeTipById(tipId: String): Flow<TipEntity?>
}
