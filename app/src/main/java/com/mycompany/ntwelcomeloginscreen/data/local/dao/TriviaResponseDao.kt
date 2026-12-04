// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaResponseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TriviaResponseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaResponse(item: TriviaResponseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaResponses(items: List<TriviaResponseEntity>)

    @Update
    suspend fun updateTriviaResponse(item: TriviaResponseEntity)

    @Delete
    suspend fun deleteTriviaResponse(item: TriviaResponseEntity)

    @Query("SELECT * FROM trivia_responses ORDER BY createdAt")
    suspend fun getAllTriviaResponses(): List<TriviaResponseEntity>

    @Query("SELECT * FROM trivia_responses ORDER BY createdAt")
    fun observeAllTriviaResponses(): Flow<List<TriviaResponseEntity>>

    @Query("SELECT * FROM trivia_responses WHERE responseId = :id LIMIT 1")
    suspend fun getTriviaResponseById(id: String): TriviaResponseEntity?

    @Query("SELECT COUNT(*) FROM trivia_responses")
    suspend fun countTriviaResponses(): Int

    @Query("SELECT * FROM trivia_responses WHERE optionId = :optionId ORDER BY createdAt")
    fun observeTriviaResponsesByOptionId(optionId: String): Flow<List<TriviaResponseEntity>>

    @Query("SELECT * FROM trivia_responses WHERE userId = :userId ORDER BY createdAt")
    fun observeTriviaResponsesByUserId(userId: String): Flow<List<TriviaResponseEntity>>
}
