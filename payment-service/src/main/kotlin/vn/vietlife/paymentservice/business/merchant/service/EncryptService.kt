package vn.vietlife.paymentservice.business.merchant.service

import jakarta.xml.bind.DatatypeConverter
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.security.spec.KeySpec
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec


@Service
class EncryptService {
    private final val mySecretKey: String = "Runsystem!@#2020"
    private final val CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding"
    private final val KEY_ALGORITHM = "PBKDF2WithHmacSHA1"

    private final val IV_SIZE = 128
    private final val IV_LENGTH = IV_SIZE / 4

    private final val keySize = 256
    private final val iterationCount = 1989

    private val dataType = DataTypeEnum.BASE64

    private var cipher: Cipher = Cipher.getInstance(CIPHER_ALGORITHM)

    private final val saltLength: Int = keySize / 4

    enum class DataTypeEnum {
        HEX, BASE64
    }

    private fun fromBase64(str: String?): ByteArray? {
        return DatatypeConverter.parseBase64Binary(str)
    }

    private fun toBase64(ba: ByteArray?): String? {
        return DatatypeConverter.printBase64Binary(ba)
    }

    private fun fromHex(str: String?): ByteArray? {
        return DatatypeConverter.parseHexBinary(str)
    }

    private fun toHex(ba: ByteArray?): String? {
        return DatatypeConverter.printHexBinary(ba)
    }

    /**
     * encrypte
     * @param strToEncrypt
     * @return
     */
    fun encrypte(strToEncrypt: String): String? {
        try {
            val salt = toHex(generateRandom(keySize / 8))
            val iv = toHex(generateRandom(IV_SIZE / 8))
            val cipherText: String? = encrypt(salt, iv, mySecretKey, strToEncrypt)
            return salt + iv + cipherText
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * decrypte
     * @param strToDecrypt
     * @return
     */
    fun decrypte(strToDecrypt: String): String? {
        try {
            val salt = strToDecrypt.take(saltLength)
            val iv = strToDecrypt.substring(
                saltLength, saltLength +
                        IV_LENGTH
            )
            val ct = strToDecrypt.substring(saltLength + IV_LENGTH)
            return decrypt(salt, iv, mySecretKey, ct)
        } catch (e: Exception) {
            return null
        }
    }

    private fun generateRandom(length: Int): ByteArray {
        val random: SecureRandom = SecureRandom()
        val randomBytes = ByteArray(length)
        random.nextBytes(randomBytes)
        return randomBytes
    }

    private fun doFinal(
        encryptMode: Int, key: SecretKey?, iv: String?,
        bytes: ByteArray?,
    ): ByteArray? {
        try {
            cipher.init(encryptMode, key, IvParameterSpec(fromHex(iv)))
            return cipher.doFinal(bytes)
        } catch (e: java.lang.Exception) {
            return null
        }
    }

    private fun generateKey(salt: String?, passphrase: String): SecretKey? {
        try {
            val factory =
                SecretKeyFactory.getInstance(KEY_ALGORITHM)
            val spec: KeySpec = PBEKeySpec(
                passphrase.toCharArray(),
                fromHex(salt), iterationCount, keySize
            )
            return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
        } catch (e: java.lang.Exception) {
            return null
        }
    }

    private fun encrypt(
        salt: String?, iv: String?, passPhrase: String?,
        plainText: String,
    ): String? {
        try {
            val key = generateKey(salt, passPhrase!!)
            val encrypted = doFinal(
                Cipher.ENCRYPT_MODE, key, iv,
                plainText.toByteArray(StandardCharsets.UTF_8)
            )
            val cipherText: String? = toBase64(encrypted)
            return cipherText
        } catch (e: java.lang.Exception) {
            return null
        }
    }

    private fun decrypt(
        salt: String?, iv: String?, passPhrase: String?,
        cipherText: String?,
    ): String? {
        try {
            val key = generateKey(salt, passPhrase!!)
            val encrypted: ByteArray?
            if (dataType == DataTypeEnum.HEX) {
                encrypted = fromHex(cipherText)
            } else {
                encrypted = fromBase64(cipherText)
            }
            val decrypted: ByteArray = doFinal(
                Cipher.DECRYPT_MODE, key, iv,
                encrypted
            )!!
            return String(decrypted, StandardCharsets.UTF_8)
        } catch (e: java.lang.Exception) {
            return null
        }
    }


}