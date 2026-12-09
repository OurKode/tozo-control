package com.ourkode.tozocontrol.ui.main

import com.ourkode.tozocontrol.data.NoiseMode
import org.junit.Assert.assertEquals
import org.junit.Test

class MainScreenViewModelTest {

    @Test
    fun noiseModes_haveValidCommands() {
        assertEquals("1004010101", NoiseMode.ANC.hexCmd)
        assertEquals("1005010101", NoiseMode.TRANSPARENCY.hexCmd)
        assertEquals("1008010101", NoiseMode.LEISURE.hexCmd)
        assertEquals("1007010101", NoiseMode.REDUCE_WIND.hexCmd)
        assertEquals("1004010000", NoiseMode.NORMAL.hexCmd)

        // Boot-up persistence packets (SET_DSP_BOOT_UP_ANC_MODE)
        assertEquals("1011010101", NoiseMode.ANC.bootHexCmd)
        assertEquals("1011010202", NoiseMode.TRANSPARENCY.bootHexCmd)
        assertEquals("1011010404", NoiseMode.LEISURE.bootHexCmd)
        assertEquals("1011010303", NoiseMode.REDUCE_WIND.bootHexCmd)
        assertEquals("1011010000", NoiseMode.NORMAL.bootHexCmd)

        // Opcode mapping
        assertEquals(NoiseMode.NORMAL, NoiseMode.fromCode(0))
        assertEquals(NoiseMode.ANC, NoiseMode.fromCode(1))
        assertEquals(NoiseMode.TRANSPARENCY, NoiseMode.fromCode(2))
        assertEquals(NoiseMode.REDUCE_WIND, NoiseMode.fromCode(3))
        assertEquals(NoiseMode.LEISURE, NoiseMode.fromCode(4))
    }

    @Test
    fun presets_allHaveTenBands() {
        for ((presetName, gains) in PRESET_MAP) {
            assertEquals("Preset $presetName should have exactly 10 bands", 10, gains.size)
        }
    }

    @Test
    fun frequencyLabels_matchTenBands() {
        assertEquals(10, FREQ_LABELS.size)
    }

    @Test
    fun buildPacket_emptyPayload_hasZeroLengthAndZeroChecksum() {
        val packet = com.ourkode.tozocontrol.data.TozoBleManager.buildPacket(byteArrayOf(0x10, 0x0C))
        val hex = packet.joinToString("") { "%02x".format(it) }
        assertEquals("100c0000", hex)
    }


    @Test
    fun buildPacket_powerOff_hasExpectedFormat() {
        val packet = com.ourkode.tozocontrol.data.TozoBleManager.buildPacket(byteArrayOf(0x10, 0x10), byteArrayOf(0x00))
        val hex = packet.joinToString("") { "%02x".format(it) }
        assertEquals("1010010000", hex)
    }

    @Test
    fun touchConfig_serializationAndParsing() {
        val config = com.ourkode.tozocontrol.data.TouchConfig(
            leftSingle = com.ourkode.tozocontrol.data.TouchAction.PLAY_PAUSE,
            leftDouble = com.ourkode.tozocontrol.data.TouchAction.PREV_TRACK,
            leftTriple = com.ourkode.tozocontrol.data.TouchAction.VOICE_ASSISTANT,
            leftLong = com.ourkode.tozocontrol.data.TouchAction.VOLUME_DOWN,
            rightSingle = com.ourkode.tozocontrol.data.TouchAction.NONE,
            rightDouble = com.ourkode.tozocontrol.data.TouchAction.NEXT_TRACK,
            rightTriple = com.ourkode.tozocontrol.data.TouchAction.ANC_SWITCH,
            rightLong = com.ourkode.tozocontrol.data.TouchAction.VOLUME_UP
        )

        val payload = byteArrayOf(
            config.leftSingle.code,
            config.leftDouble.code,
            config.leftTriple.code,
            config.leftLong.code,
            0x00,
            config.rightSingle.code,
            config.rightDouble.code,
            config.rightTriple.code,
            config.rightLong.code,
            0x00
        )
        val packet = com.ourkode.tozocontrol.data.TozoBleManager.buildPacket(byteArrayOf(0x10, 0x03), payload)
        assertEquals(14, packet.size)

        // Mock notification response: [00, 03, 0A, <payload 10 bytes>, checksum]
        val recvData = ByteArray(14)
        recvData[0] = 0x00
        recvData[1] = 0x03
        recvData[2] = 0x0A
        System.arraycopy(payload, 0, recvData, 3, 10)
        recvData[13] = packet[13] // same checksum

        val parsed = com.ourkode.tozocontrol.data.TozoBleManager.parseTouchConfig(recvData)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.PLAY_PAUSE, parsed.leftSingle)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.PREV_TRACK, parsed.leftDouble)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.VOICE_ASSISTANT, parsed.leftTriple)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.VOLUME_DOWN, parsed.leftLong)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.NONE, parsed.rightSingle)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.NEXT_TRACK, parsed.rightDouble)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.ANC_SWITCH, parsed.rightTriple)
        assertEquals(com.ourkode.tozocontrol.data.TouchAction.VOLUME_UP, parsed.rightLong)
    }

    @Test
    fun tile_noiseModeCycle_advancesCorrectly() {
        fun nextMode(current: NoiseMode): NoiseMode = when (current) {
            NoiseMode.ANC -> NoiseMode.TRANSPARENCY
            NoiseMode.TRANSPARENCY -> NoiseMode.NORMAL
            NoiseMode.NORMAL -> NoiseMode.ANC
            else -> NoiseMode.ANC
        }

        assertEquals(NoiseMode.TRANSPARENCY, nextMode(NoiseMode.ANC))
        assertEquals(NoiseMode.NORMAL, nextMode(NoiseMode.TRANSPARENCY))
        assertEquals(NoiseMode.ANC, nextMode(NoiseMode.NORMAL))
        assertEquals(NoiseMode.ANC, nextMode(NoiseMode.LEISURE))
        assertEquals(NoiseMode.ANC, nextMode(NoiseMode.REDUCE_WIND))
    }

    @Test
    fun encodeEqGainByte_clampsAndConvertsTenthsOfDb() {
        assertEquals((-100).toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(-10.0f))
        assertEquals(0.toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(0.0f))
        assertEquals(100.toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(10.0f))
        assertEquals(35.toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(3.5f))
        assertEquals((-25).toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(-2.5f))

        // Out-of-range values must clamp to [-10.0, +10.0] dB
        assertEquals((-100).toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(-15.0f))
        assertEquals(100.toByte(), com.ourkode.tozocontrol.data.TozoBleManager.encodeEqGainByte(25.0f))
    }

    @Test
    fun verifyPacketChecksum_validatesAndRejectsCorruptedPackets() {
        // Valid empty payload: 10 0c 00 00
        val emptyPacket = byteArrayOf(0x10, 0x0C, 0x00, 0x00)
        org.junit.Assert.assertTrue(com.ourkode.tozocontrol.data.TozoBleManager.verifyPacketChecksum(emptyPacket))

        // Valid battery notification: 00 02 02 64 64 c8 (100 + 100 = 200 = 0xC8)
        val batteryPacket = byteArrayOf(0x00, 0x02, 0x02, 0x64, 0x64, 0xC8.toByte())
        org.junit.Assert.assertTrue(com.ourkode.tozocontrol.data.TozoBleManager.verifyPacketChecksum(batteryPacket))

        // Corrupted checksum byte
        val badChecksum = byteArrayOf(0x00, 0x02, 0x02, 0x64, 0x64, 0xC9.toByte())
        org.junit.Assert.assertFalse(com.ourkode.tozocontrol.data.TozoBleManager.verifyPacketChecksum(badChecksum))

        // Truncated packet
        val truncated = byteArrayOf(0x00, 0x02, 0x02)
        org.junit.Assert.assertFalse(com.ourkode.tozocontrol.data.TozoBleManager.verifyPacketChecksum(truncated))
    }
}
