package pl.cincior.englishreminder.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.cincior.englishreminder.core.domain.repository.TokenStorage
import javax.inject.Inject
import javax.inject.Singleton

private val KEY_AUTH_TOKEN = byteArrayPreferencesKey("auth_token_tink")
private val KEY_REFRESH_TOKEN = byteArrayPreferencesKey("refresh_token_tink")
private val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

@Singleton
class TokenStorageImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val tokenCipher: TokenCipher
) : TokenStorage {
    override fun getAuthToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[KEY_AUTH_TOKEN]?.let(tokenCipher::decrypt)
        }
    }

    override suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_AUTH_TOKEN] = tokenCipher.encrypt(token)
        }
    }

    override suspend fun clearAuthToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_AUTH_TOKEN)
        }
    }

    override fun getRefreshToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[KEY_REFRESH_TOKEN]?.let(tokenCipher::decrypt)
        }
    }

    override suspend fun saveRefreshToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_REFRESH_TOKEN] = tokenCipher.encrypt(token)
        }
    }

    override suspend fun clearRefreshToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_REFRESH_TOKEN)
        }
    }

    override fun getRememberMe(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[KEY_REMEMBER_ME] ?: false
        }
    }

    override suspend fun saveRememberMe(rememberMe: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_REMEMBER_ME] = rememberMe
        }
    }

    override suspend fun clearRememberMe() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_REMEMBER_ME)
        }
    }
}