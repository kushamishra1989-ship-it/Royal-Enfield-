package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom

data class OtpChallenge(
    val phoneE164: String,
    val codeHash: String,
    val salt: String,
    val previewCodeForDemo: String,
    val expiresAtMillis: Long,
    val attemptsRemaining: Int
)

sealed class OtpVerifyResult {
    data object Success : OtpVerifyResult()
    data object Expired : OtpVerifyResult()
    data object LockedOut : OtpVerifyResult()
    data class InvalidCode(val attemptsLeft: Int) : OtpVerifyResult()
}

/**
 * Generates and verifies cryptographically random 6-digit OTP challenges locally.
 * NOTE: Real SMS carrier delivery requires Firebase Phone Auth or an external SMS gateway.
 * The preview code is surfaced strictly for transparent on-device demo verification.
 */
object OtpManager {
    private val secureRandom = SecureRandom()
    const val OTP_TTL_MILLIS = 120_000L
    const val MAX_ATTEMPTS = 5

    fun normalizePhone(countryCode: String, rawDigits: String): String {
        val cleaned = rawDigits.filter { it.isDigit() }
        return "$countryCode$cleaned"
    }

    fun isValidPhoneDigits(rawDigits: String): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        return digits.length in 7..12
    }

    fun createChallenge(phoneE164: String): OtpChallenge {
        val codeInt = secureRandom.nextInt(900_000) + 100_000
        val code = codeInt.toString()
        val saltBytes = ByteArray(12)
        secureRandom.nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        return OtpChallenge(
            phoneE164 = phoneE164,
            codeHash = sha256("$salt:$code"),
            salt = salt,
            previewCodeForDemo = code,
            expiresAtMillis = System.currentTimeMillis() + OTP_TTL_MILLIS,
            attemptsRemaining = MAX_ATTEMPTS
        )
    }

    fun verify(challenge: OtpChallenge, enteredCode: String, nowMillis: Long = System.currentTimeMillis()): Pair<OtpChallenge, OtpVerifyResult> {
        if (nowMillis > challenge.expiresAtMillis) {
            return challenge to OtpVerifyResult.Expired
        }
        if (challenge.attemptsRemaining <= 0) {
            return challenge to OtpVerifyResult.LockedOut
        }
        val expected = challenge.codeHash
        val candidate = sha256("${challenge.salt}:${enteredCode.trim()}")
        return if (MessageDigest.isEqual(expected.toByteArray(), candidate.toByteArray())) {
            challenge to OtpVerifyResult.Success
        } else {
            val left = (challenge.attemptsRemaining - 1).coerceAtLeast(0)
            val updated = challenge.copy(attemptsRemaining = left)
            val result = if (left == 0) OtpVerifyResult.LockedOut else OtpVerifyResult.InvalidCode(left)
            updated to result
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
