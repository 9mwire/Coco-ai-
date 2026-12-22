package com.example.data.analytics

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class LimboVerificationResult(
    val hmacSha256: String,
    val normalizedRandom: BigDecimal,
    val calculatedMultiplier: BigDecimal
)

/**
 * Reproduces the published BC.GAME Limbo calculation for a revealed server seed.
 * This verifies a past result; it cannot predict an unrevealed result.
 */
object LimboProvablyFair {
    private val MAX_52_BIT_VALUE = BigDecimal("4503599627370495")

    fun calculate(serverSeed: String, clientSeed: String, nonce: Long): LimboVerificationResult {
        require(serverSeed.isNotBlank()) { "Server seed is required" }
        require(clientSeed.isNotBlank()) { "Client seed is required" }
        require(nonce >= 0) { "Nonce must not be negative" }

        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(serverSeed.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val message = "$clientSeed:$nonce"
        val hashBytes = mac.doFinal(message.toByteArray(Charsets.UTF_8))
        val hash = hashBytes.joinToString("") { "%02x".format(it) }

        val first13 = hash.substring(0, 13)
        val randomInteger = BigInteger(first13, 16)
        val x = BigDecimal(randomInteger).divide(MAX_52_BIT_VALUE, 20, RoundingMode.DOWN)

        val raw = BigDecimal("98").divide(
            BigDecimal.ONE.subtract(x), 20, RoundingMode.HALF_UP
        )
        val floored = raw.max(BigDecimal("100"))
        val hundredths = floored.setScale(0, RoundingMode.DOWN)
        val displayed = hundredths.divide(BigDecimal("100"), 2, RoundingMode.UNNECESSARY)

        return LimboVerificationResult(hash, x, displayed)
    }

    fun matches(
        serverSeed: String,
        clientSeed: String,
        nonce: Long,
        displayedMultiplier: BigDecimal
    ): Boolean = calculate(serverSeed, clientSeed, nonce).calculatedMultiplier.compareTo(
        displayedMultiplier.setScale(2, RoundingMode.HALF_UP)
    ) == 0
}
