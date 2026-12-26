package com.ourkode.tozocontrol.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationReassemblerTest {

    private fun hex(s: String): ByteArray {
        val out = ByteArray(s.length / 2)
        for (i in out.indices) {
            out[i] = s.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        return out
    }

    @Test
    fun reassemblesSplitEqResponseAndPassesChecksum() {
        var now = 1_000L
        val reassembler = NotificationReassembler(timeoutMs = 500L, nowProvider = { now })

        val chunk1 = hex("000b14ecf1fb050f1e2314f605050607080a0c0e")
        val chunk2 = hex("0000007a")

        assertNull(reassembler.feed(chunk1))
        now = 1_080L
        val complete = reassembler.feed(chunk2)

        assertNotNull(complete)
        assertEquals(24, complete!!.size)
        assertTrue(TozoBleManager.verifyPacketChecksum(complete))
        assertArrayEquals(hex("000b14ecf1fb050f1e2314f605050607080a0c0e0000007a"), complete)
    }

    @Test
    fun passesCompleteAndShortPacketsImmediately() {
        val reassembler = NotificationReassembler()

        val battery = hex("0002026464c8")
        assertArrayEquals(battery, reassembler.feed(battery))

        val shortErr = hex("002818")
        assertArrayEquals(shortErr, reassembler.feed(shortErr))
    }

    @Test
    fun expiresStaleIncompleteFragmentBeforeNextPacket() {
        var now = 1_000L
        val reassembler = NotificationReassembler(timeoutMs = 500L, nowProvider = { now })

        val partialEq = hex("000b14ecf1fb050f1e2314f605050607080a0c0e")
        assertNull(reassembler.feed(partialEq))

        // Advance past timeout so the stale partial buffer is discarded.
        now = 1_600L
        val battery = hex("0002026464c8")
        assertArrayEquals(battery, reassembler.feed(battery))
    }
}
