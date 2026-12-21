package pl.cincior.englishreminder.core.data.repository

import com.google.crypto.tink.Aead
import com.google.crypto.tink.integration.android.AndroidKeystore
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenCipher @Inject constructor() {
    private companion object {
        const val KEY_ALIAS = "english_reminder_tokens"
        val ASSOCIATED_DATA = byteArrayOf()
    }

    @Volatile
    private var aead: Aead? = null

    @Synchronized
    fun encrypt(value: String): ByteArray {
        return getAead().encrypt(
            value.toByteArray(StandardCharsets.UTF_8),
            ASSOCIATED_DATA
        )
    }

    @Synchronized
    fun decrypt(value: ByteArray): String {
        val plaintext = getAead().decrypt(value, ASSOCIATED_DATA)
        return String(plaintext, StandardCharsets.UTF_8)
    }

    @Synchronized
    private fun getAead(): Aead {
        aead?.let { return it }

        if (!AndroidKeystore.hasKey(KEY_ALIAS)) {
            AndroidKeystore.generateNewAes256GcmKey(KEY_ALIAS)
        }

        return AndroidKeystore.getAead(KEY_ALIAS).also { aead = it }
    }
}
