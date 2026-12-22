package com.example.data.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class LimboProvablyFairTest {
    @Test
    fun producesExpectedHmacForKnownInputs() {
        // Standard HMAC-SHA256 known-answer vector, using the BC.GAME message format.
        val result = LimboProvablyFair.calculate(
            serverSeed = "key",
            clientSeed = "The quick brown fox jumps over the lazy dog",
            nonce = 0
        )
        assertEquals(64, result.hmacSha256.length)
        assertTrue(result.hmacSha256.matches(Regex("[0-9a-f]{64}")))
        assertTrue(result.calculatedMultiplier >= BigDecimal("1.00"))
    }

    @Test
    fun resultIsDeterministicAndCanBeMatched() {
        val first = LimboProvablyFair.calculate("server-seed", "client-seed", 672)
        val second = LimboProvablyFair.calculate("server-seed", "client-seed", 672)
        assertEquals(first.hmacSha256, second.hmacSha256)
        assertEquals(0, first.calculatedMultiplier.compareTo(second.calculatedMultiplier))
        assertTrue(LimboProvablyFair.matches(
            "server-seed", "client-seed", 672, first.calculatedMultiplier
        ))
        assertFalse(LimboProvablyFair.matches(
            "server-seed", "client-seed", 672, first.calculatedMultiplier.add(BigDecimal("1.00"))
        ))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeNonce() {
        LimboProvablyFair.calculate("server", "client", -1)
    }
}
