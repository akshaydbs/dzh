package com.example.dzh

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.RemoteException
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.spec.X509EncodedKeySpec
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class ChallengeService : Service() {

    companion object {
        var sharedSecret: ByteArray? = null
        var decryptedAuthCode: String? = null
        var currentChallenge: String? = null
        var lastEncryptedAuthCode: String? = null
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    private val binder = object : IChallengeService.Stub() {
        override fun exchangePublicKeys(publicKeyStr: String): String {
            android.util.Log.d("DZH_Service", "exchangePublicKeys called")
            if (!isCallerAuthorized()) {
                android.util.Log.e("DZH_Service", "Caller not authorized")
                throw SecurityException("Unauthorized caller")
            }
            try {
                // 1. Generate our ECDH KeyPair
                val keyPair = generateECDHKeyPair()
                
                // 2. Initialize KeyAgreement with our private key
                val ka = KeyAgreement.getInstance("ECDH")
                ka.init(keyPair.private)

                // 3. Decode the caller's public key
                val clientPublicBytes = android.util.Base64.decode(publicKeyStr, android.util.Base64.NO_WRAP)
                val keyFactory = KeyFactory.getInstance("EC")
                val clientPublicKey = keyFactory.generatePublic(X509EncodedKeySpec(clientPublicBytes))

                // 4. Do phase with client's public key
                ka.doPhase(clientPublicKey, true)

                // 5. Generate Shared Secret
                val rawSharedSecret = ka.generateSecret()
                android.util.Log.d("DZH_Service", "Raw secret length: ${rawSharedSecret.size}")
                
                // 6. Derive AES key using SHA-256 to ensure it's 256 bits
                val md = MessageDigest.getInstance("SHA-256")
                sharedSecret = md.digest(rawSharedSecret)
                android.util.Log.d("DZH_Service", "Shared secret derived successfully")

                // 7. Return our encoded public key
                return android.util.Base64.encodeToString(keyPair.public.encoded, android.util.Base64.NO_WRAP)
            } catch (e: Exception) {
                android.util.Log.e("DZH_Service", "Key exchange failed", e)
                throw RemoteException("Key exchange failed: ${e.message}")
            }
        }

        override fun getEncryptedChallenge(): String {
            if (!isCallerAuthorized()) {
                throw SecurityException("Unauthorized caller")
            }
            val secret = sharedSecret ?: throw IllegalStateException("Key exchange not performed")
            currentChallenge = UUID.randomUUID().toString()
            return encrypt(currentChallenge!!, secret)
        }

        override fun sendEncryptedAuthCode(encryptedAuthCode: String) {
            if (!isCallerAuthorized()) {
                android.util.Log.e("DZH_Service", "Unauthorized caller!")
                throw SecurityException("Unauthorized caller")
            }
            
            lastEncryptedAuthCode = encryptedAuthCode
            val secret = sharedSecret ?: return
            try {
                decryptedAuthCode = decrypt(encryptedAuthCode, secret)
                android.util.Log.d("DZH_Service", "Decrypted Auth Code stored: $decryptedAuthCode")
            } catch (e: Exception) {
                android.util.Log.e("DZH_Service", "Decryption failed", e)
            }

            android.util.Log.d("DZH_Service", "Data processed, waiting for TMRW to launch UI")
        }
    }

    private fun generateECDHKeyPair(): KeyPair {
        val keyGen = KeyPairGenerator.getInstance("EC")
        keyGen.initialize(256)
        return keyGen.generateKeyPair()
    }

    private fun encrypt(data: String, key: ByteArray): String {
        val secretKey = SecretKeySpec(key, "AES")
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(data.toByteArray())
        
        // Combine IV and Encrypted data
        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
        
        return android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
    }

    private fun decrypt(data: String, key: ByteArray): String {
        val combined = android.util.Base64.decode(data, android.util.Base64.NO_WRAP)
        val secretKey = SecretKeySpec(key, "AES")
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        
        val ivSize = cipher.blockSize
        val iv = ByteArray(ivSize)
        val encrypted = ByteArray(combined.size - ivSize)
        
        System.arraycopy(combined, 0, iv, 0, ivSize)
        System.arraycopy(combined, ivSize, encrypted, 0, encrypted.size)
        
        cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(iv))
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted)
    }

    private fun isCallerAuthorized(): Boolean {
        val callingUid = android.os.Binder.getCallingUid()
        val callingPackages = packageManager.getPackagesForUid(callingUid) ?: return false
        val targetPackage = "com.example.tmrw"

        if (!callingPackages.contains(targetPackage)) {
            android.util.Log.e("DZH_Service", "Unauthorized package: $callingPackages")
            return false
        }

        // SHA-256 Hash check for different keystores
        // Replace with the actual SHA-256 hash of the TMRW app's signing certificate
        val expectedTmrwHash = "0a52d2eb3a8c8f5615acef44e7e04725e17a7a9f5be2cbb33e0961f3cc9aa627"

        return try {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = packageManager.getPackageInfo(targetPackage, PackageManager.GET_SIGNING_CERTIFICATES)
                info.signingInfo?.signingCertificateHistory
            } else {
                @Suppress("DEPRECATION")
                val info = packageManager.getPackageInfo(targetPackage, PackageManager.GET_SIGNATURES)
                info.signatures
            }

            signatures?.any { signature ->
                val actualHash = getSha256(signature.toByteArray())
                val expected = expectedTmrwHash.lowercase().replace(":", "")
                val match = actualHash == expected
                if (!match) {
                    android.util.Log.w("DZH_Service", "Hash mismatch! Actual: $actualHash, Expected: $expected")
                }
                match
            } ?: false
        } catch (e: Exception) {
            android.util.Log.e("DZH_Service", "Error verifying signature", e)
            false
        }
    }

    private fun getSha256(data: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(data)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
