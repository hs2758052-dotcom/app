package com.hasan.cardcalculator

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var expressionView: TextView
    private lateinit var resultView: TextView
    private lateinit var historyView: TextView
    private lateinit var themeButton: TextView
    private var expression = ""
    private var showingResult = false
    private var lightMode = false
    private val history = mutableListOf<String>()

    private val darkBg = Color.rgb(11, 16, 32)
    private val lightBg = Color.rgb(242, 245, 251)
    private val darkCard = Color.rgb(24, 31, 51)
    private val lightCard = Color.WHITE
    private val accent = Color.rgb(102, 120, 255)
    private val green = Color.rgb(48, 190, 145)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        render()
    }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(14))
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = TextView(this).apply {
            text = "ماشین‌حساب"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(heading, LinearLayout.LayoutParams(0, dp(52), 1f))
        themeButton = TextView(this).apply {
            text = "☼"
            textSize = 22f
            gravity = Gravity.CENTER
            setOnClickListener {
                lightMode = !lightMode
                render()
            }
            background = rounded(darkCard, 18)
        }
        header.addView(themeButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(header)

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = rounded(darkCard, 26)
        }
        expressionView = TextView(this).apply {
            textSize = 19f
            gravity = Gravity.END
            maxLines = 2
            setTextColor(Color.rgb(160, 170, 195))
        }
        resultView = TextView(this).apply {
            text = "۰"
            textSize = 42f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            maxLines = 1
            setTextColor(Color.WHITE)
        }
        display.addView(expressionView, LinearLayout.LayoutParams(-1, dp(42)))
        display.addView(resultView, LinearLayout.LayoutParams(-1, dp(62)))
        val displayParams = LinearLayout.LayoutParams(-1, dp(150))
        displayParams.topMargin = dp(18)
        root.addView(display, displayParams)

        val historyTitle = TextView(this).apply {
            text = "آخرین محاسبات"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(15), dp(4), dp(5))
        }
        root.addView(historyTitle)
        historyView = TextView(this).apply {
            text = "هنوز محاسبه‌ای انجام نشده"
            textSize = 13f
            maxLines = 2
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(darkCard, 16)
        }
        root.addView(historyView, LinearLayout.LayoutParams(-1, dp(48)))

        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            useDefaultMargins = false
        }
        val keys = arrayOf(
            "AC", "⌫", "%", "÷",
            "۷", "۸", "۹", "×",
            "۴", "۵", "۶", "−",
            "۱", "۲", "۳", "+",
            "±", "۰", ".", "="
        )
        keys.forEachIndexed { index, label ->
            val button = Button(this).apply {
                text = label
                textSize = if (label == "AC" || label == "⌫") 17f else 23f
                isAllCaps = false
                typeface = Typeface.DEFAULT_BOLD
                minWidth = 0
                minHeight = 0
                stateListAnimator = null
                setPadding(0, 0, 0, 0)
                background = rounded(buttonColor(label), 20)
                setTextColor(buttonTextColor(label))
                setOnClickListener { onKey(label) }
            }
            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / 4, 1, 1f),
                GridLayout.spec(index % 4, 1, 1f)
            ).apply {
                width = 0
                height = 0
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
            grid.addView(button, params)
        }
        val gridParams = LinearLayout.LayoutParams(-1, 0, 1f)
        gridParams.topMargin = dp(12)
        root.addView(grid, gridParams)
        setContentView(root)
    }

    private fun onKey(key: String) {
        when (key) {
            "AC" -> { expression = ""; showingResult = false }
            "⌫" -> {
                if (showingResult) showingResult = false
                if (expression.isNotEmpty()) expression = expression.dropLast(1)
            }
            "=" -> calculate()
            "±" -> {
                if (expression.isNotEmpty()) {
                    val value = runCatching { evaluate(expression) }.getOrNull()
                    if (value != null) expression = format(-value)
                }
                showingResult = false
            }
            else -> {
                if (showingResult && (key.firstOrNull()?.isDigit() == true || key == ".")) expression = ""
                showingResult = false
                val token = when (key) {
                    "×" -> "*"
                    "÷" -> "/"
                    "−" -> "-"
                    "۰" -> "0"
                    "۱" -> "1"
                    "۲" -> "2"
                    "۳" -> "3"
                    "۴" -> "4"
                    "۵" -> "5"
                    "۶" -> "6"
                    "۷" -> "7"
                    "۸" -> "8"
                    "۹" -> "9"
                    else -> key
                }
                if (token == ".") {
                    val last = (Regex("[+\\-*/()]").split(expression).lastOrNull() ?: expression)
                    if (last.contains(".")) return
                    if (last.isEmpty()) expression += "0"
                }
                if (token in listOf("+", "-", "*", "/")) {
                    if (expression.isEmpty() && token != "-") return
                    if (expression.lastOrNull()?.let { it in listOf('+', '-', '*', '/') } == true) {
                        expression = expression.dropLast(1)
                    }
                }
                expression += token
            }
        }
        render()
    }

    private fun calculate() {
        if (expression.isBlank()) return
        try {
            val value = evaluate(expression)
            val formatted = format(value)
            history.add(0, "${toPersian(expression)}  =  ${toPersian(formatted)}")
            while (history.size > 3) history.removeAt(history.lastIndex)
            expression = formatted
            showingResult = true
            render()
        } catch (_: Exception) {
            Toast.makeText(this, "عبارت ریاضی معتبر نیست", Toast.LENGTH_SHORT).show()
        }
    }

    private fun render() {
        val fg = if (lightMode) Color.rgb(28, 35, 54) else Color.WHITE
        val header = root.getChildAt(0) as LinearLayout
        (header.getChildAt(0) as TextView).setTextColor(fg)
        (root.getChildAt(2) as TextView).setTextColor(if (lightMode) Color.rgb(65, 75, 100) else Color.rgb(205, 215, 235))
        root.setBackgroundColor(if (lightMode) lightBg else darkBg)
        themeButton.text = if (lightMode) "☾" else "☼"
        themeButton.background = rounded(if (lightMode) Color.rgb(225, 231, 244) else darkCard, 18)
        expressionView.setTextColor(if (lightMode) Color.rgb(105, 115, 140) else Color.rgb(160, 170, 195))
        resultView.setTextColor(fg)
        (expressionView.parent as View).background = rounded(if (lightMode) lightCard else darkCard, 26)
        historyView.background = rounded(if (lightMode) lightCard else darkCard, 16)
        historyView.setTextColor(if (lightMode) Color.rgb(65, 75, 100) else Color.rgb(190, 200, 220))
        expressionView.text = if (expression.isEmpty()) "محاسبه را شروع کنید" else toPersian(expression.replace("*", "×").replace("/", "÷").replace("-", "−"))
        val preview = if (expression.isEmpty()) null else runCatching { format(evaluate(expression)) }.getOrNull()
        resultView.text = when {
            expression.isEmpty() -> "۰"
            showingResult -> toPersian(expression)
            preview != null -> toPersian(preview)
            else -> "…"
        }
        historyView.text = if (history.isEmpty()) "هنوز محاسبه‌ای انجام نشده" else history.joinToString("\n")
        // Rebuild key colors when switching themes.
        val grid = root.getChildAt(root.childCount - 1) as? GridLayout
        if (grid != null) {
            for (i in 0 until grid.childCount) {
                val b = grid.getChildAt(i) as Button
                val label = b.text.toString()
                b.background = rounded(buttonColor(label), 20)
                b.setTextColor(buttonTextColor(label))
            }
        }
    }

    private fun buttonColor(label: String): Int {
        if (label == "=") return accent
        if (label in listOf("÷", "×", "−", "+", "%", "AC", "⌫", "±")) return if (lightMode) Color.rgb(222, 229, 244) else Color.rgb(43, 53, 78)
        return if (lightMode) Color.WHITE else Color.rgb(29, 38, 60)
    }

    private fun buttonTextColor(label: String): Int {
        if (label == "=") return Color.WHITE
        if (label in listOf("+", "−", "×", "÷", "%")) return if (lightMode) Color.rgb(75, 91, 190) else Color.rgb(150, 165, 255)
        return if (lightMode) Color.rgb(28, 35, 54) else Color.rgb(240, 243, 250)
    }

    private fun evaluate(input: String): Double {
        class Parser(private val s: String) {
            var p = 0
            fun expression(): Double {
                var v = term()
                while (true) {
                    skip()
                    if (take('+')) v += term()
                    else if (take('-')) v -= term()
                    else return v
                }
            }
            fun term(): Double {
                var v = factor()
                while (true) {
                    skip()
                    if (take('*')) v *= factor()
                    else if (take('/')) {
                        val d = factor()
                        if (d == 0.0) throw ArithmeticException("division by zero")
                        v /= d
                    } else return v
                }
            }
            fun factor(): Double {
                skip()
                var v = when {
                    take('+') -> factor()
                    take('-') -> -factor()
                    take('(') -> expression().also { skip(); if (!take(')')) throw IllegalArgumentException() }
                    else -> number()
                }
                skip()
                while (take('%')) v /= 100.0
                return v
            }
            fun number(): Double {
                skip()
                val start = p
                var dot = false
                while (p < s.length && (s[p].isDigit() || (s[p] == '.' && !dot))) {
                    if (s[p] == '.') dot = true
                    p++
                }
                if (start == p) throw IllegalArgumentException()
                return s.substring(start, p).toDouble()
            }
            fun skip() { while (p < s.length && s[p].isWhitespace()) p++ }
            fun take(c: Char): Boolean {
                if (p < s.length && s[p] == c) { p++; return true }
                return false
            }
            fun parse(): Double {
                val v = expression()
                skip()
                if (p != s.length || !v.isFinite()) throw IllegalArgumentException()
                return v
            }
        }
        return Parser(input).parse()
    }

    private fun format(value: Double): String {
        if (!value.isFinite()) throw ArithmeticException()
        val clean = if (kotlin.math.abs(value) < 1e12) value else value
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("0.##########", symbols)
        return df.format(clean).removeSuffix(".")
    }

    private fun toPersian(value: String): String {
        val digits = "۰۱۲۳۴۵۶۷۸۹"
        return value.map { if (it in '0'..'9') digits[it - '0'] else it }.joinToString("")
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
