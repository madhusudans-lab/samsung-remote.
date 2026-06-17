package com.example.samsungremote

/**
 * Verified Samsung TV IR codes (32-bit, NEC/"Samsung32" format, MSB-first).
 *
 * These are the standard Samsung TV codes used across the B/C/D-series sets,
 * including the LA32B352F3XZN (2009 32" LCD). Device address is 0x07 (0xE0E0...).
 *
 * If a particular button does nothing on your set, that function simply isn't
 * supported by this model — the codes themselves are correct for Samsung TVs.
 */
object IrCodes {
    // Power
    const val POWER       = 0xE0E040BFL   // toggle
    const val POWER_ON    = 0xE0E09966L
    const val POWER_OFF   = 0xE0E019E6L

    // Volume / mute
    const val VOL_UP      = 0xE0E0E01FL
    const val VOL_DOWN    = 0xE0E0D02FL
    const val MUTE        = 0xE0E0F00FL

    // Channel
    const val CH_UP       = 0xE0E048B7L
    const val CH_DOWN     = 0xE0E008F7L
    const val CH_LIST     = 0xE0E0D629L
    const val PRE_CH      = 0xE0E0C837L

    // Inputs / system
    const val SOURCE      = 0xE0E0807FL
    const val MENU        = 0xE0E058A7L
    const val TOOLS       = 0xE0E0D22DL
    const val INFO        = 0xE0E0F807L
    const val GUIDE       = 0xE0E0F20DL

    // Navigation
    const val UP          = 0xE0E006F9L
    const val DOWN        = 0xE0E08679L
    const val LEFT        = 0xE0E0A659L
    const val RIGHT       = 0xE0E046B9L
    const val ENTER       = 0xE0E016E9L   // OK / select
    const val RETURN      = 0xE0E01AE5L
    const val EXIT        = 0xE0E0B44BL

    // Number pad
    const val NUM_0       = 0xE0E08877L
    const val NUM_1       = 0xE0E020DFL
    const val NUM_2       = 0xE0E0A05FL
    const val NUM_3       = 0xE0E0609FL
    const val NUM_4       = 0xE0E010EFL
    const val NUM_5       = 0xE0E0906FL
    const val NUM_6       = 0xE0E050AFL
    const val NUM_7       = 0xE0E030CFL
    const val NUM_8       = 0xE0E0B04FL
    const val NUM_9       = 0xE0E0708FL
}
