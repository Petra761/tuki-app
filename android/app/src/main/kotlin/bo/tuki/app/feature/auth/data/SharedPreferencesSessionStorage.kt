package bo.tuki.app.feature.auth.data

import android.content.Context
import bo.tuki.app.feature.auth.domain.SessionStorage

// Guarda únicamente el JWT y su fecha de expiración; la contraseña nunca se persiste.
class SharedPreferencesSessionStorage(context: Context) : SessionStorage {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveToken(accessToken: String, expiresAtMillis: Long) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putLong(KEY_EXPIRES_AT_MILLIS, expiresAtMillis)
            .apply()
    }

    override fun getValidToken(nowMillis: Long): String? {
        val token = preferences.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val expiresAtMillis = preferences.getLong(KEY_EXPIRES_AT_MILLIS, 0L)
        if (token.isBlank() || expiresAtMillis <= nowMillis) {
            clear()
            return null
        }
        return token
    }

    override fun clear() {
        preferences.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_EXPIRES_AT_MILLIS)
            .apply()
    }

    override fun saveLastUserId(userId: String) {
        preferences.edit()
            .putString(KEY_LAST_USER_ID, userId)
            .apply()
    }

    override fun getLastUserId(): String? = preferences.getString(KEY_LAST_USER_ID, null)

    override fun clearLastUserId() {
        preferences.edit()
            .remove(KEY_LAST_USER_ID)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "tuki_session"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_EXPIRES_AT_MILLIS = "expires_at_millis"
        const val KEY_LAST_USER_ID = "last_user_id"
    }
}
