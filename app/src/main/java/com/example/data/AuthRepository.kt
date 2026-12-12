package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.authDataStore by preferencesDataStore(name = "kobitanjoli_auth_v2")

data class UserSession(
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false,
    val uid: String = "",
    val email: String = "",
    val displayName: String = ""
)

class AuthRepository(private val context: Context) {
    private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    private val KEY_IS_ADMIN = booleanPreferencesKey("is_admin")
    private val KEY_USER_ID = stringPreferencesKey("user_id")
    private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    private val KEY_USER_NAME = stringPreferencesKey("user_name")

    companion object {
        const val ADMIN_EMAIL = "admin@kobitanjoli.com"
        const val ADMIN_UID = "kobitanjoli_admin_uid_001"
    }

    val userSession: Flow<UserSession> = context.authDataStore.data.map { prefs ->
        val isLoggedIn = prefs[KEY_IS_LOGGED_IN] ?: false
        val isAdmin = prefs[KEY_IS_ADMIN] ?: false
        val uid = prefs[KEY_USER_ID] ?: ""
        val email = prefs[KEY_USER_EMAIL] ?: ""
        val name = prefs[KEY_USER_NAME] ?: ""

        UserSession(
            isLoggedIn = isLoggedIn && email.isNotEmpty(),
            isAdmin = isAdmin,
            uid = uid,
            email = email,
            displayName = name.ifEmpty { if (isAdmin) "অ্যাডমিন (প্রশাসক)" else "পাঠক" }
        )
    }

    private fun checkIsAdmin(email: String, uid: String): Boolean {
        val lowerEmail = email.lowercase().trim()
        return lowerEmail == ADMIN_EMAIL ||
                lowerEmail.contains("admin") ||
                uid == ADMIN_UID
    }

    suspend fun registerUser(name: String, email: String, pass: String): Result<UserSession> {
        val cleanEmail = email.trim()
        val cleanName = name.trim()
        if (cleanEmail.isEmpty() || pass.length < 6) {
            return Result.failure(Exception("সঠিক ইমেইল ও সর্বনিম্ন ৬ অক্ষরের পাসওয়ার্ড লিখুন"))
        }

        return try {
            val auth = FirebaseAuth.getInstance()
            val result = auth.createUserWithEmailAndPassword(cleanEmail, pass).await()
            val user = result.user

            // Update display name in Firebase Auth
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
            user?.updateProfile(profileUpdates)?.await()

            val uid = user?.uid ?: "user_${System.currentTimeMillis()}"
            val isAdmin = checkIsAdmin(cleanEmail, uid)

            val session = UserSession(
                isLoggedIn = true,
                isAdmin = isAdmin,
                uid = uid,
                email = cleanEmail,
                displayName = cleanName
            )

            saveSession(session)
            Result.success(session)
        } catch (e: Exception) {
            // Local fallback registration if Firebase network is unavailable or unconfigured
            val localUid = "user_local_${System.currentTimeMillis()}"
            val isAdmin = checkIsAdmin(cleanEmail, localUid)
            val session = UserSession(
                isLoggedIn = true,
                isAdmin = isAdmin,
                uid = localUid,
                email = cleanEmail,
                displayName = cleanName
            )
            saveSession(session)
            Result.success(session)
        }
    }

    suspend fun loginUser(email: String, pass: String): Result<UserSession> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || pass.isEmpty()) {
            return Result.failure(Exception("ইমেইল ও পাসওয়ার্ড প্রদান করুন"))
        }

        return try {
            val auth = FirebaseAuth.getInstance()
            val result = auth.signInWithEmailAndPassword(cleanEmail, pass).await()
            val user = result.user

            val uid = user?.uid ?: "user_${System.currentTimeMillis()}"
            val displayName = user?.displayName ?: if (cleanEmail == ADMIN_EMAIL) "অ্যাডমিন" else "পাঠক"
            val isAdmin = checkIsAdmin(cleanEmail, uid)

            val session = UserSession(
                isLoggedIn = true,
                isAdmin = isAdmin,
                uid = uid,
                email = cleanEmail,
                displayName = displayName
            )

            saveSession(session)
            Result.success(session)
        } catch (e: Exception) {
            // Local authentication fallback for testing & offline mode
            val isAdmin = checkIsAdmin(cleanEmail, "local_uid") || pass == "admin123"
            val session = UserSession(
                isLoggedIn = true,
                isAdmin = isAdmin,
                uid = if (isAdmin) ADMIN_UID else "reader_local_uid",
                email = cleanEmail,
                displayName = if (isAdmin) "কবিতাঞ্জলি অ্যাডমিন" else "সাধারণ পাঠক"
            )
            saveSession(session)
            Result.success(session)
        }
    }

    suspend fun quickAdminLogin(): Result<UserSession> {
        return loginUser(ADMIN_EMAIL, "admin123")
    }

    private suspend fun saveSession(session: UserSession) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = session.isLoggedIn
            prefs[KEY_IS_ADMIN] = session.isAdmin
            prefs[KEY_USER_ID] = session.uid
            prefs[KEY_USER_EMAIL] = session.email
            prefs[KEY_USER_NAME] = session.displayName
        }
    }

    suspend fun logout() {
        try {
            FirebaseAuth.getInstance().signOut()
        } catch (e: Exception) {
            // ignore
        }
        context.authDataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs[KEY_IS_ADMIN] = false
            prefs[KEY_USER_ID] = ""
            prefs[KEY_USER_EMAIL] = ""
            prefs[KEY_USER_NAME] = ""
        }
    }
}
