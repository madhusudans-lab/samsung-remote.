package com.example.samsungremote

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * On-screen Samsung TV remote for model LA32B352F3XZN.
 * Uses the phone's built-in IR blaster (ConsumerIrManager) to send Samsung IR codes.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var ir: SamsungIr
    private var vibrator: Vibrator? = null
    private var emitterOk = false

    // Palette
    private val bg       = Color.parseColor("#0E1116")
    private val panel    = Color.parseColor("#1B2330")
    private val accent   = Color.parseColor("#2E6BE6")
    private val danger   = Color.parseColor("#E03B3B")
    private val textCol  = Color.parseColor("#F4F6FB")
    private val subCol   = Color.parseColor("#8A94A6")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = SamsungIr(this)
        emitterOk = ir.hasEmitter
        vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator

        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(30))
        }
        scroll.addView(root)

        root.addView(header("Samsung TV Remote"))
        root.addView(
            subtitle(
                if (emitterOk) "Model LA32B352F3XZN  ·  IR blaster ready"
                else "No IR blaster detected on this phone"
            )
        )
        root.addView(gap(14))

        // Power / Source / Mute
        root.addView(
            row(
                btn("⏻", IrCodes.POWER, tint = danger, weight = 1f),
                btn("SOURCE", IrCodes.SOURCE, weight = 1.6f, small = true),
                btn("MUTE", IrCodes.MUTE, weight = 1f, small = true)
            )
        )
        root.addView(gap(10))

        // Number pad
        root.addView(row(numBtn("1", IrCodes.NUM_1), numBtn("2", IrCodes.NUM_2), numBtn("3", IrCodes.NUM_3)))
        root.addView(gap(8))
        root.addView(row(numBtn("4", IrCodes.NUM_4), numBtn("5", IrCodes.NUM_5), numBtn("6", IrCodes.NUM_6)))
        root.addView(gap(8))
        root.addView(row(numBtn("7", IrCodes.NUM_7), numBtn("8", IrCodes.NUM_8), numBtn("9", IrCodes.NUM_9)))
        root.addView(gap(8))
        root.addView(
            row(
                btn("PRE-CH", IrCodes.PRE_CH, weight = 1f, small = true),
                numBtn("0", IrCodes.NUM_0),
                btn("CH LIST", IrCodes.CH_LIST, weight = 1f, small = true)
            )
        )
        root.addView(gap(14))

        // Menu / Guide / Info / Tools
        root.addView(
            row(
                btn("MENU", IrCodes.MENU, weight = 1f, small = true),
                btn("GUIDE", IrCodes.GUIDE, weight = 1f, small = true),
                btn("INFO", IrCodes.INFO, weight = 1f, small = true),
                btn("TOOLS", IrCodes.TOOLS, weight = 1f, small = true)
            )
        )
        root.addView(gap(14))

        // D-pad
        root.addView(dpad())
        root.addView(gap(14))

        // Return / Exit
        root.addView(
            row(
                btn("RETURN", IrCodes.RETURN, weight = 1f, small = true),
                btn("EXIT", IrCodes.EXIT, weight = 1f, small = true)
            )
        )
        root.addView(gap(16))

        // Volume + Channel rockers
        root.addView(
            row(
                rocker("VOL", "+", IrCodes.VOL_UP, "–", IrCodes.VOL_DOWN),
                spacerView(dp(14)),
                rocker("CH", "+", IrCodes.CH_UP, "–", IrCodes.CH_DOWN)
            )
        )

        setContentView(scroll)

        if (!emitterOk) {
            Toast.makeText(
                this,
                "This phone has no IR transmitter, so codes can't be sent.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ---- Actions -------------------------------------------------------------

    private fun fire(code: Long) {
        val ok = ir.send(code)
        if (ok) buzz() else {
            Toast.makeText(this, "No IR blaster available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun buzz() {
        val v = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(18)
        }
    }

    // ---- View builders -------------------------------------------------------

    private fun header(t: String) = TextView(this).apply {
        text = t
        setTextColor(textCol)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
    }

    private fun subtitle(t: String) = TextView(this).apply {
        text = t
        setTextColor(subCol)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
        gravity = Gravity.CENTER
        setPadding(0, dp(4), 0, 0)
    }

    private fun gap(h: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(h))
    }

    private fun spacerView(w: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(w, MATCH_PARENT)
    }

    private fun row(vararg children: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
        children.forEach { addView(it) }
    }

    /** Generic remote button. */
    private fun btn(
        label: String,
        code: Long,
        tint: Int = panel,
        weight: Float = 1f,
        small: Boolean = false
    ): Button = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(textCol)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, if (small) 13f else 18f)
        background = pill(tint)
        stateListAnimator = null
        val lp = LinearLayout.LayoutParams(0, dp(54), weight)
        lp.setMargins(dp(4), dp(4), dp(4), dp(4))
        layoutParams = lp
        setOnClickListener { fire(code) }
    }

    private fun numBtn(label: String, code: Long): Button =
        btn(label, code, tint = panel, weight = 1f, small = false)

    /** Vertical +/- rocker (volume or channel). */
    private fun rocker(title: String, plus: String, plusCode: Long, minus: String, minusCode: Long): View {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
            background = pill(panel)
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        val up = Button(this).apply {
            text = plus
            isAllCaps = false
            setTextColor(textCol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            background = pill(accent)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(52)).apply {
                setMargins(dp(2), dp(2), dp(2), dp(4))
            }
            setOnClickListener { fire(plusCode) }
        }
        val mid = TextView(this).apply {
            text = title
            setTextColor(subCol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(2), 0, dp(2))
        }
        val down = Button(this).apply {
            text = minus
            isAllCaps = false
            setTextColor(textCol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            background = pill(Color.parseColor("#26303F"))
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(52)).apply {
                setMargins(dp(2), dp(4), dp(2), dp(2))
            }
            setOnClickListener { fire(minusCode) }
        }
        col.addView(up); col.addView(mid); col.addView(down)
        return col
    }

    /** 3x3 directional pad with OK in the centre. */
    private fun dpad(): View {
        fun dirCell(label: String, code: Long?, isCenter: Boolean = false): View {
            val b = Button(this).apply {
                text = label
                isAllCaps = false
                setTextColor(textCol)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isCenter) 16f else 18f)
                background = pill(if (isCenter) accent else panel)
                stateListAnimator = null
                val lp = LinearLayout.LayoutParams(0, dp(58), 1f)
                lp.setMargins(dp(4), dp(4), dp(4), dp(4))
                layoutParams = lp
                if (code != null) setOnClickListener { fire(code) } else {
                    visibility = View.INVISIBLE
                }
            }
            return b
        }
        val container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        container.addView(row(dirCell("", null), dirCell("▲", IrCodes.UP), dirCell("", null)))
        container.addView(
            row(
                dirCell("◀", IrCodes.LEFT),
                dirCell("OK", IrCodes.ENTER, isCenter = true),
                dirCell("▶", IrCodes.RIGHT)
            )
        )
        container.addView(row(dirCell("", null), dirCell("▼", IrCodes.DOWN), dirCell("", null)))
        return container
    }

    private fun pill(fill: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(14).toFloat()
        setColor(fill)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
