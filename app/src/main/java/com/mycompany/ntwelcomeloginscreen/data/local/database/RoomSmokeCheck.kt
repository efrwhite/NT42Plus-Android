// NT42 prototype - temporary check for guide sections 16-17. Remove once Room is verified.
package com.mycompany.ntwelcomeloginscreen.data.local.database

import android.content.Context
import android.util.Log

object RoomSmokeCheck {
    private const val TAG = "NT42Room"

    /**
     * Inserts the mock user (only the first time) and logs every user row.
     * Filter Logcat by "NT42Room". After you close and reopen the app, the same
     * userId should show up again — that means the data persisted.
     */
    suspend fun run(context: Context) {
        try {
            val db = NT42Database.getInstance(context)
            val userId = MockDataSeeder.seedTestUser(db)
            val users = db.userDao().getAllUsers()
            Log.d(TAG, "Database opened. Test userId = $userId. User rows: ${users.size}")
            users.forEach { Log.d(TAG, "  ${it.userId} | ${it.firstName} ${it.lastName} | ${it.email}") }
        } catch (e: Exception) {
            Log.e(TAG, "Room smoke check failed", e)
        }
    }
}
