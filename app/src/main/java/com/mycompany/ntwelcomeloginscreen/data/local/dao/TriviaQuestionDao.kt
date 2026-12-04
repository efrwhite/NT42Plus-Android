// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaQuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TriviaQuestionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaQuestion(item: TriviaQuestionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaQuestions(items: List<TriviaQuestionEntity>)

    @Update
    suspend fun updateTriviaQuestion(item: TriviaQuestionEntity)

    @Delete
    suspend fun deleteTriviaQuestion(item: TriviaQuestionEntity)

    @Query("SELECT * FROM trivia_questions")
    suspend fun getAllTriviaQuestions(): List<TriviaQuestionEntity>

    @Query("SELECT * FROM trivia_questions")
    fun observeAllTriviaQuestions(): Flow<List<TriviaQuestionEntity>>

    @Query("SELECT * FROM trivia_questions WHERE questionId = :id LIMIT 1")
    suspend fun getTriviaQuestionById(id: String): TriviaQuestionEntity?

    @Query("SELECT COUNT(*) FROM trivia_questions")
    suspend fun countTriviaQuestions(): Int

    @Query("SELECT * FROM trivia_questions WHERE category = :category AND status = :status")
    suspend fun getQuestionsByCategory(category: String, status: String): List<TriviaQuestionEntity>

    /** Active questions in the order they were seeded. */
    @Query("SELECT * FROM trivia_questions WHERE status = 'active' ORDER BY createdAt LIMIT :limit")
    suspend fun getActiveQuestions(limit: Int): List<TriviaQuestionEntity>
}
