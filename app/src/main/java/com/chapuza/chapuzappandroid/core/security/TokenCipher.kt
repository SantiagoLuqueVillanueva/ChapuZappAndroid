package com.chapuza.chapuzappandroid.core.security

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Base64

@Singleton
class TokenCipher @Inject constructor(
    @ApplicationContext private val context: Context,
){
    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS_FILE)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    fun encrypt(plainText: String): String {
        val cipherBytes = aead.encrypt(plainText.toByteArray(Charsets.UTF_8), ASSOCIATED_DATA)
        return Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
    }

    fun decrypt(cipherText: String): String? {
        return try {
            val cipherBytes = Base64.decode(cipherText, Base64.NO_WRAP)
            String(aead.decrypt(cipherBytes, ASSOCIATED_DATA), Charsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private companion object {
        const val KEYSET_NAME = "token_keyset"
        const val KEYSET_PREFS_FILE = "token_keyset_prefs"
        const val MASTER_KEY_URI = "android-keystore://token_master_key"
        val ASSOCIATED_DATA = "token".toByteArray(Charsets.UTF_8)
    }
}