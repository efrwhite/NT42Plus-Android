// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaOptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TriviaOptionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaOption(item: TriviaOptionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaOptions(items: List<TriviaOptionEntity>)

    @Update
    suspend fun updateTriviaOption(item: TriviaOptionEntity)

    @Delete
    suspend fun deleteTriviaOption(item: TriviaOptionEntity)

    @Query("SELECT * FROM trivia_options")
    suspend fun getAllTriviaOptions(): List<TriviaOptionEntity>

    @Query("SELECT * FROM trivia_options")
    fun observeAllTriviaOptions(): Flow<List<TriviaOptionEntity>>

    @Query("SELECT * FROM trivia_options WHERE optionId = :id LIMIT 1")
    suspend fun getTriviaOptionById(id: String): TriviaOptionEntity?

    @Query("SELECT COUNT(*) FROM trivia_options")
    suspend fun countTriviaOptions(): Int

    @Query("SELECT * FROM trivia_options WHERE questionId = :questionId")
    fun observeTriviaOptionsByQuestionId(questionId: String): Flow<List<TriviaOptionEntity>>

    /** Options for one question in A, B, C, D order (seeded with increasing createdAt). */
    @Query("SELECT * FROM trivia_options WHERE questionId = :questionId ORDER BY createdAt")
    suspend fun getOptionsForQuestion(questionId: String): List<TriviaOptionEntity>
}
