package com.rahul2327.cardledger.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.model.CardColorToken
import com.rahul2327.cardledger.model.CardNetwork
import com.rahul2327.cardledger.model.VaultCard
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

sealed class VaultLoadResult {
    data class Success(val cards: List<VaultCard>) : VaultLoadResult()
    data class Error(val message: String) : VaultLoadResult()
}

/**
 * Hardware-backed Android Keystore AES-256-GCM encrypted storage for sensitive card details.
 *
 * Security guarantees:
 * - Master key is randomly generated and sealed inside AndroidKeyStore (non-exportable, bound strictly to this app UID).
 * - Every write uses a fresh cryptographically random 96-bit IV (randomized encryption enforced by Keystore) and 128-bit GCM auth tag.
 * - Authenticated Associated Data (AAD) binds ciphertext to this app package & schema version.
 * - Stored in Context.noBackupFilesDir so Android Auto Backup / ADB / Drive backup never copies it off the device.
 * - Completely isolated from plain JSON backup/export files.
 */
class CardVaultStorage(context: Context) {
    private val appContext = context.applicationContext
    private val vaultFile = File(appContext.noBackupFilesDir, VAULT_FILENAME)
    private val tempFile = File(appContext.noBackupFilesDir, "$VAULT_FILENAME.tmp")

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "cardledger_vault_aes256_gcm_v1"
        private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val ENVELOPE_VERSION: Byte = 1
        private const val VAULT_FILENAME = "card_vault.enc"
        private val AAD_BYTES = "com.rahul2327.cardledger:vault:v1".toByteArray(Charsets.UTF_8)
    }

    fun hasVaultData(): Boolean = vaultFile.exists() && vaultFile.length() > 16L

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encryptBytes(plaintext: ByteArray): ByteArray {
        val secretKey = getOrCreateMasterKey()
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        cipher.updateAAD(AAD_BYTES)
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext)

        val out = ByteArrayOutputStream(2 + iv.size + ciphertext.size)
        out.write(ENVELOPE_VERSION.toInt())
        out.write(iv.size)
        out.write(iv)
        out.write(ciphertext)
        return out.toByteArray()
    }

    private fun decryptBytes(envelope: ByteArray): ByteArray {
        if (envelope.size < 3) {
            throw IllegalStateException("Encrypted vault file is corrupted.")
        }
        val version = envelope[0]
        if (version != ENVELOPE_VERSION) {
            throw IllegalStateException("Unsupported encrypted vault format.")
        }
        val ivLen = envelope[1].toInt() and 0xFF
        if (ivLen < 12 || envelope.size <= 2 + ivLen + 16) {
            throw IllegalStateException("Invalid encrypted vault header.")
        }
        val iv = envelope.copyOfRange(2, 2 + ivLen)
        val ciphertext = envelope.copyOfRange(2 + ivLen, envelope.size)

        val secretKey = getOrCreateMasterKey()
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        cipher.updateAAD(AAD_BYTES)
        return cipher.doFinal(ciphertext)
    }

    @Synchronized
    fun loadCards(): VaultLoadResult {
        if (!vaultFile.exists()) {
            return VaultLoadResult.Success(emptyList())
        }
        return try {
            val envelope = vaultFile.readBytes()
            if (envelope.isEmpty()) return VaultLoadResult.Success(emptyList())
            val plainBytes = decryptBytes(envelope)
            val jsonStr = String(plainBytes, Charsets.UTF_8)
            plainBytes.fill(0)
            VaultLoadResult.Success(parseVaultJson(jsonStr))
        } catch (_: Exception) {
            VaultLoadResult.Error("Unable to decrypt vault on this device. Keystore verification failed.")
        }
    }

    @Synchronized
    fun saveCards(cards: List<VaultCard>) {
        val jsonBytes = serializeVaultJson(cards).toByteArray(Charsets.UTF_8)
        try {
            val encrypted = encryptBytes(jsonBytes)
            tempFile.writeBytes(encrypted)
            if (!tempFile.renameTo(vaultFile)) {
                vaultFile.writeBytes(encrypted)
                tempFile.delete()
            }
        } finally {
            jsonBytes.fill(0)
        }
    }

    @Synchronized
    fun clearVault() {
        runCatching {
            if (tempFile.exists()) tempFile.delete()
            if (vaultFile.exists()) {
                // Overwrite with zeros before unlinking
                val len = vaultFile.length().coerceAtMost(1_048_576L).toInt()
                if (len > 0) {
                    vaultFile.writeBytes(ByteArray(len))
                }
                vaultFile.delete()
            }
        }
    }

    private fun serializeVaultJson(cards: List<VaultCard>): String {
        val arr = JSONArray()
        for (card in cards) {
            arr.put(
                JSONObject().apply {
                    put("id", card.id)
                    put("nickname", card.nickname)
                    put("bankName", card.bankName)
                    put("cardholderName", card.cardholderName)
                    put("cardNumber", card.cardNumber)
                    put("expiryMonth", card.expiryMonth)
                    put("expiryYear", card.expiryYear)
                    put("cvv", card.cvv)
                    card.pin?.takeIf { it.isNotEmpty() }?.let { put("pin", it) }
                    put("network", card.network.wireValue)
                    put("colorToken", card.colorToken.wireValue)
                    card.notes?.takeIf { it.isNotBlank() }?.let { put("notes", it) }
                    put("createdAt", card.createdAt)
                    put("updatedAt", card.updatedAt)
                },
            )
        }
        return JSONObject().apply {
            put("version", 1)
            put("cards", arr)
        }.toString()
    }

    private fun parseVaultJson(raw: String): List<VaultCard> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("cards") ?: return emptyList()
        val nowIso = FinanceEngine.nowIsoString()
        val list = mutableListOf<VaultCard>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val cardNumber = obj.optString("cardNumber", "").filter { it.isDigit() }
            if (id.isEmpty() || cardNumber.isEmpty()) continue
            list.add(
                VaultCard(
                    id = id,
                    nickname = obj.optString("nickname", "").trim().ifEmpty { "Saved Card" },
                    bankName = obj.optString("bankName", "").trim(),
                    cardholderName = obj.optString("cardholderName", "").trim(),
                    cardNumber = cardNumber,
                    expiryMonth = obj.optString("expiryMonth", "").filter { it.isDigit() }.take(2),
                    expiryYear = obj.optString("expiryYear", "").filter { it.isDigit() }.take(2),
                    cvv = obj.optString("cvv", "").filter { it.isDigit() }.take(4),
                    pin = obj.optString("pin", "").filter { it.isDigit() }.take(8).ifEmpty { null },
                    network = CardNetwork.fromWire(obj.optString("network", "")),
                    colorToken = CardColorToken.fromWire(obj.optString("colorToken", "indigo")),
                    notes = obj.optString("notes", "").trim().take(240).ifEmpty { null },
                    createdAt = obj.optString("createdAt", "").ifBlank { nowIso },
                    updatedAt = obj.optString("updatedAt", "").ifBlank { nowIso },
                ),
            )
        }
        return list.sortedByDescending { it.updatedAt }
    }
}
