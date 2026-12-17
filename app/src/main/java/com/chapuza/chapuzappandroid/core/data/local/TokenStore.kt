package com.chapuza.chapuzappandroid.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chapuza.chapuzappandroid.core.security.TokenCipher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

//private val Context.dataStore by preferencesDataStore(name = "auth")

@Singleton
class TokenStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val cipher: TokenCipher,
) {
    //@ApplicationContext private val context: Context) {
    private val tokenKey = stringPreferencesKey("token")
    val token: Flow<String?> = dataStore.data.map { preferences ->
        val encrypted = preferences[tokenKey]
        if(encrypted == null) {
            null
        } else {
            val plain = withContext(Dispatchers.IO) { cipher.decrypt(encrypted) }
            if (plain == null) clearToken()
            plain
        }
    }
    suspend fun saveToken(token: String){
        val encrypted = withContext(Dispatchers.IO) {cipher.encrypt(token)}
        dataStore.edit { preferences -> preferences[tokenKey] = encrypted }
    }
    suspend fun clearToken() {
        dataStore.edit { preferences -> preferences.remove(tokenKey) }
    }
}