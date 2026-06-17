package com.example.samsungremote

import android.content.Context
import android.hardware.ConsumerIrManager

/**
 * Encodes Samsung 32-bit IR codes into the on/off microsecond pattern expected
 * by [ConsumerIrManager.transmit] and sends them through the phone's IR blaster.
 *
 * Samsung protocol timing (38 kHz carrier):
 *   header  : 4500 us mark, 4500 us space
 *   bit "0" :  560 us mark,  560 us space
 *   bit "1" :  560 us mark, 1690 us space
 *   stop    :  560 us mark
 * Bits are sent most-significant-bit first.
 */
class SamsungIr(context: Context) {

    private val irManager =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    /** True only when this device actually has a usable IR emitter. */
    val hasEmitter: Boolean
        get() = irManager?.hasIrEmitter() == true

    private fun buildPattern(code: Long): IntArray {
        val pattern = ArrayList<Int>(68)
        pattern.add(HDR_MARK)
        pattern.add(HDR_SPACE)
        for (i in 31 downTo 0) {
            val bitIsOne = (code shr i) and 1L == 1L
            pattern.add(BIT_MARK)
            pattern.add(if (bitIsOne) ONE_SPACE else ZERO_SPACE)
        }
        pattern.add(STOP_MARK)
        return pattern.toIntArray()
    }

    /** Sends a single Samsung code. Returns false if there's no emitter or it fails. */
    fun send(code: Long): Boolean {
        val mgr = irManager ?: return false
        if (!mgr.hasIrEmitter()) return false
        return try {
            mgr.transmit(CARRIER_HZ, buildPattern(code))
            true
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        private const val CARRIER_HZ = 38000
        private const val HDR_MARK   = 4500
        private const val HDR_SPACE  = 4500
        private const val BIT_MARK   = 560
        private const val ONE_SPACE  = 1690
        private const val ZERO_SPACE = 560
        private const val STOP_MARK  = 560
    }
}
