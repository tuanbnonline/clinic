package vn.vietlife.minio.utils

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.security.Key
import java.security.SecureRandom
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object Utils {
    private val LOGGER: Logger = LoggerFactory.getLogger(Utils::class.java)
    private const val SALT_LENGTH = 8
    private const val ALGORITHM = "AES"
    private val keyValue = "TheBestSecretKey".toByteArray()


    /**
     * Check valid file
     * @param fileName
     * @sparam validExt - extentions that are allow to upload
     * @return
     */
    fun checkFileTypeValid(fileName: String, validExt: Array<String>): Boolean {
        return checkFileExtensionValid(fileName, validExt)
    }

    fun checkFileSizeValid(file: ByteArray?, maxFileSizeMb: Int?): Boolean {
        return file!!.size <= (maxFileSizeMb ?: 15)
    }

    /**
     * Check valid extension file
     * @param fileName
     * @return
     */
    fun checkFileExtensionValid(fileName: String, includeExt: Array<String>): Boolean {
        Objects.requireNonNull(fileName)
        for (fileExtension in includeExt) {
            if (fileName.lowercase(Locale.getDefault()).endsWith(fileExtension.lowercase(Locale.getDefault()))) {
                return true
            }
        }
        return false
    }

    val randomSalt: String
        /**
         *
         * @return
         */
        get() {
            val salt = ByteArray(SALT_LENGTH)
            SecureRandom().nextBytes(salt)
            return Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
        }

    /**
     *
     * @param valueToEnc
     * @return
     * @throws Exception
     */
    @Throws(Exception::class)
    fun encrypt(valueToEnc: String): String {
        val key: Key = SecretKeySpec(keyValue, ALGORITHM)
        val c = Cipher.getInstance(ALGORITHM)
        c.init(Cipher.ENCRYPT_MODE, key)
        val encValue = c.doFinal(valueToEnc.toByteArray())
        val encryptedByteValue = Base64.getUrlEncoder().withoutPadding().encode(encValue)
        return String(encryptedByteValue)
    }

    /**
     *
     * @param encryptedValue
     * @return
     * @throws Exception
     */
    @Throws(Exception::class)
    fun decrypt(encryptedValue: String?): String {
        val key: Key = SecretKeySpec(keyValue, ALGORITHM)
        val c = Cipher.getInstance(ALGORITHM)
        c.init(Cipher.DECRYPT_MODE, key)
        val decodedValue = Base64.getUrlDecoder().decode(encryptedValue)
        val decValue = c.doFinal(decodedValue)
        return String(decValue)
    }
}
