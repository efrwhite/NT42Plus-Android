// NT42 prototype - trivia round scores.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mycompany.ntwelcomeloginscreen.data.local.entity.TriviaScoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TriviaScoreDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTriviaScore(item: TriviaScoreEntity)

    @Query("SELECT * FROM trivia_scores WHERE userId = :userId ORDER BY completedAt DESC LIMIT 1")
    fun observeLatestScore(userId: String): Flow<TriviaScoreEntity?>

    @Query("SELECT * FROM trivia_scores WHERE userId = :userId ORDER BY completedAt DESC")
    suspend fun getScoresForUser(userId: String): List<TriviaScoreEntity>

    @Query("SELECT COUNT(*) FROM trivia_scores")
    suspend fun countTriviaScores(): Int
}
