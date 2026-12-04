// NT42 prototype - follows NT42 Android Database Schema & Data Dictionary.
package com.mycompany.ntwelcomeloginscreen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mycompany.ntwelcomeloginscreen.data.local.entity.AppointmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppointment(item: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppointments(items: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(item: AppointmentEntity)

    @Delete
    suspend fun deleteAppointment(item: AppointmentEntity)

    @Query("SELECT * FROM appointments ORDER BY appointmentDate")
    suspend fun getAllAppointments(): List<AppointmentEntity>

    @Query("SELECT * FROM appointments ORDER BY appointmentDate")
    fun observeAllAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE appointmentId = :id LIMIT 1")
    suspend fun getAppointmentById(id: String): AppointmentEntity?

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun countAppointments(): Int

    @Query("SELECT * FROM appointments WHERE enrollmentId = :enrollmentId ORDER BY appointmentDate")
    fun observeAppointmentsByEnrollmentId(enrollmentId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE enrollmentId = :enrollmentId AND appointmentDate >= :fromDate ORDER BY appointmentDate, appointmentTime")
    fun observeUpcomingAppointments(enrollmentId: String, fromDate: Long): Flow<List<AppointmentEntity>>
}
