package com.example.mediatest.utils
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.PublicKey
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

object CryptoUtil {
    fun encryptWithRSA(
        data: String,
        publicKeyString: String,
    ): String {
        val keyFactory = KeyFactory.getInstance("RSA")
        val publicKey: PublicKey =
            keyFactory.generatePublic(
                java.security.spec.X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyString)),
            )
        val cipher = Cipher.getInstance("RSA")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val encryptedData = cipher.doFinal(data.toByteArray())
        return Base64.getEncoder().encodeToString(encryptedData)
    }

    fun decryptWithRSA(
        data: String,
        privateKeyString: String,
    ): String {
        val keyFactory = KeyFactory.getInstance("RSA")
        val privateKey: PrivateKey =
            keyFactory.generatePrivate(
                java.security.spec.PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyString)),
            )
        val cipher = Cipher.getInstance("RSA")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val decryptedData = cipher.doFinal(Base64.getDecoder().decode(data))
        return String(decryptedData)
    }

    fun encryptWithAES(
        data: String,
        secretKey: String,
    ): String {
        val keySpec = SecretKeySpec(secretKey.toByteArray(), "AES")
        val cipher = Cipher.getInstance("AES")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val encryptedData = cipher.doFinal(data.toByteArray())
        return Base64.getEncoder().encodeToString(encryptedData)
    }

    fun decryptWithAES(
        data: String,
        secretKey: String,
    ): String {
        val keySpec = SecretKeySpec(secretKey.toByteArray(), "AES")
        val cipher = Cipher.getInstance("AES")
        cipher.init(Cipher.DECRYPT_MODE, keySpec)
        val decryptedData = cipher.doFinal(Base64.getDecoder().decode(data))
        return String(decryptedData)
    }

    fun generateAESKey(): SecretKey {
        val keyGen = KeyGenerator.getInstance("AES")
        return keyGen.generateKey()
    }
}
