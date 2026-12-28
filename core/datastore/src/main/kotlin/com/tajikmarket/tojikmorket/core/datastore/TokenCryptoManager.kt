package com.tajikmarket.tojikmorket.core.datastore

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

interface TokenCryptoManager {
    fun encrypt(plainText: String): ByteArray

    fun decrypt(cipherText: ByteArray): String
}

@Singleton
internal class TinkTokenCryptoManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : TokenCryptoManager {
        private val aead: Aead by lazy {
            AeadConfig.register()
            AndroidKeysetManager
                .Builder()
                .withSharedPref(context, KEYSET_NAME, PREF_FILE_NAME)
                .withKeyTemplate(KeyTemplates.get(KEY_TEMPLATE_NAME))
                .withMasterKeyUri(MASTER_KEY_URI)
                .build()
                .keysetHandle
                .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        }

        override fun encrypt(plainText: String): ByteArray {
            if (plainText.isEmpty()) {
                return ByteArray(0)
            }
            return aead.encrypt(plainText.toByteArray(Charsets.UTF_8), ASSOCIATED_DATA)
        }

        override fun decrypt(cipherText: ByteArray): String {
            if (cipherText.isEmpty()) {
                return ""
            }
            return try {
                aead.decrypt(cipherText, ASSOCIATED_DATA).toString(Charsets.UTF_8)
            } catch (_: GeneralSecurityException) {
                ""
            }
        }

        private companion object {
            const val KEYSET_NAME = "tojik_morket_token_keyset"
            const val PREF_FILE_NAME = "tojik_morket_token_prefs"
            const val KEY_TEMPLATE_NAME = "AES256_GCM"
            const val MASTER_KEY_URI = "android-keystore://tojik_morket_master_key"
            val ASSOCIATED_DATA = "tojik_morket_token".toByteArray(Charsets.UTF_8)
        }
    }
