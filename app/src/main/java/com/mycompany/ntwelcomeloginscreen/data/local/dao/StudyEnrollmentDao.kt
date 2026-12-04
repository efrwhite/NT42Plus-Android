// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.StudyEnrollmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyEnrollmentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudyEnrollment(item: StudyEnrollmentEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudyEnrollments(items: List<StudyEnrollmentEntity>)

    @Update
    suspend fun updateStudyEnrollment(item: StudyEnrollmentEntity)

    @Delete
    suspend fun deleteStudyEnrollment(item: StudyEnrollmentEntity)

    @Query("SELECT * FROM study_enrollments")
    suspend fun getAllStudyEnrollments(): List<StudyEnrollmentEntity>

    @Query("SELECT * FROM study_enrollments")
    fun observeAllStudyEnrollments(): Flow<List<StudyEnrollmentEntity>>

    @Query("SELECT * FROM study_enrollments WHERE enrollmentId = :id LIMIT 1")
    suspend fun getStudyEnrollmentById(id: String): StudyEnrollmentEntity?

    @Query("SELECT COUNT(*) FROM study_enrollments")
    suspend fun countStudyEnrollments(): Int

    @Query("SELECT * FROM study_enrollments WHERE userId = :userId")
    fun observeStudyEnrollmentsByUserId(userId: String): Flow<List<StudyEnrollmentEntity>>

    @Query("SELECT * FROM study_enrollments WHERE userId = :userId AND enrollmentStatus = :status LIMIT 1")
    suspend fun getEnrollmentForUserWithStatus(userId: String, status: String): StudyEnrollmentEntity?
}
