package com.example.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.*

sealed class AnimeUiEvent {
    object Slash : AnimeUiEvent()
    object ClickTap : AnimeUiEvent()
    object ErrorCritical : AnimeUiEvent()
}

class CalculatorViewModel : ViewModel() {

    // Mathematical states
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _result = MutableStateFlow("0")
    val result: StateFlow<String> = _result.asStateFlow()

    // Decoupled theme accent states (for anime reactions)
    private val _slashActive = MutableStateFlow(false)
    val slashActive: StateFlow<Boolean> = _slashActive.asStateFlow()

    private val _shakeOffset = MutableStateFlow(0f)
    val shakeOffset: StateFlow<Float> = _shakeOffset.asStateFlow()
    
    private val _activeIndicator = MutableStateFlow("IDLE")
    val activeIndicator: StateFlow<String> = _activeIndicator.asStateFlow()

    // Internal shared stream of anime interaction events
    private val _animeEvents = MutableSharedFlow<AnimeUiEvent>()
    val animeEvents = _animeEvents.asSharedFlow()

    fun onKeyPress(key: String) {
        viewModelScope.launch {
            _animeEvents.emit(AnimeUiEvent.ClickTap)
        }
        
        when (key) {
            "C" -> {
                _expression.value = ""
                _result.value = "0"
                _activeIndicator.value = "CLEARED"
            }
            "⌫" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    // Check if we are deleting a full function keyword
                    if (current.endsWith("sin(") || current.endsWith("cos(") || current.endsWith("tan(")) {
                        _expression.value = current.drop(4)
                    } else if (current.endsWith("sqrt(")) {
                        _expression.value = current.drop(5)
                    } else {
                        _expression.value = current.drop(1)
                    }
                }
                _activeIndicator.value = "DELETE"
            }
            "=" -> {
                evaluateExpression()
            }
            "sin", "cos", "tan", "sqrt" -> {
                _expression.value += "$key("
                _activeIndicator.value = "${key.uppercase()} INPUT"
            }
            "x²" -> {
                _expression.value += "^2"
                _activeIndicator.value = "POWER"
            }
            "%" -> {
                _expression.value += "%"
                _activeIndicator.value = "PERCENT"
            }
            else -> {
                // For standard digits and operators
                _expression.value += key
                _activeIndicator.value = "INPUTTING"
            }
        }
    }

    private fun evaluateExpression() {
        val expr = _expression.value
        if (expr.isEmpty()) return

        viewModelScope.launch {
            // Trigger 2D sword-slash & screen vibration effects simultaneously
            _slashActive.value = true
            triggerScreenShake()
            
            try {
                // Parse standard symbols like × and ÷ into standard * and / before compiling
                val parsed = parseAndEvaluate(expr)
                
                // Format nicely
                val formatted = if (parsed.isNaN()) {
                    _activeIndicator.value = "SYS OVERLOAD"
                    _animeEvents.emit(AnimeUiEvent.ErrorCritical)
                    "SYS OVERLOAD"
                } else if (parsed.isInfinite()) {
                    _activeIndicator.value = "INFINITY EXCEEDED"
                    _animeEvents.emit(AnimeUiEvent.ErrorCritical)
                    "INF LIMIT"
                } else {
                    // Round up to 8 decimal places for clean formatting
                    val rounded = (parsed * 1e8).roundToLong() / 1e8
                    if (rounded == rounded.toLong().toDouble()) {
                        _activeIndicator.value = "RESOLVED"
                        _animeEvents.emit(AnimeUiEvent.Slash)
                        rounded.toLong().toString()
                    } else {
                        _activeIndicator.value = "RESOLVED"
                        _animeEvents.emit(AnimeUiEvent.Slash)
                        rounded.toString()
                    }
                }
                _result.value = formatted
            } catch (e: Exception) {
                _result.value = "REJECTED"
                _activeIndicator.value = "SYNTAX ERR"
                _animeEvents.emit(AnimeUiEvent.ErrorCritical)
            }
        }
    }

    private suspend fun triggerScreenShake() {
        // High frequency micro-shaking offset decay mimicking the visual weight of 2D impact frames
        val frames = listOf(20f, -20f, 15f, -15f, 10f, -10f, 6f, -6f, 3f, -3f, 0f)
        for (offset in frames) {
            _shakeOffset.value = offset
            kotlinx.coroutines.delay(20) // approx 50fps mechanics
        }
        _slashActive.value = false // reset slash swipe
    }

    // High performance expression evaluator (Recursive Descent Parser)
    private fun parseAndEvaluate(exprString: String): Double {
        // Preprocess string mappings
        var s = exprString
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" ", "")

        // Handle implicit multiplication for parens like '3(4)' or '5sin('
        s = addImplicitMultiplication(s)

        return ExpressionParser(s).parse()
    }

    private class ExpressionParser(val s: String) {
        var pos = -1
        var ch = 0

        fun nextChar() {
            pos++
            ch = if (pos < s.length) s[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < s.length) {
                throw RuntimeException("Unexpected: " + ch.toChar())
            }
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm() // addition
                else if (eat('-'.code)) x -= parseTerm() // subtraction
                else return x
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor() // multiplication
                else if (eat('/'.code)) {
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Division by zero")
                    x /= divisor // division
                } else if (eat('%'.code)) {
                    val divisor = parseFactor()
                    x %= divisor // remainder modulo
                } else return x
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor() // unary plus
            if (eat('-'.code)) return -parseFactor() // unary minus

            var x: Double
            val startPos = pos
            if (eat('('.code)) { // parentheses
                x = parseExpression()
                eat(')'.code)
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = s.substring(startPos, pos).toDouble()
            } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = s.substring(startPos, pos)
                x = parseFactor()
                x = when (func) {
                    "sin" -> sin(Math.toRadians(x)) // support user degree conventions
                    "cos" -> cos(Math.toRadians(x))
                    "tan" -> tan(Math.toRadians(x))
                    "sqrt" -> {
                        if (x < 0) throw IllegalArgumentException("Negative square root")
                        sqrt(x)
                    }
                    else -> throw RuntimeException("Unknown function: $func")
                }
            } else {
                throw RuntimeException("Unexpected character: " + ch.toChar())
            }

            if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

            return x
        }
    }

    private fun addImplicitMultiplication(str: String): String {
        val resultBuilder = StringBuilder()
        for (i in 0 until str.length) {
            val curr = str[i]
            resultBuilder.append(curr)
            if (i < str.length - 1) {
                val next = str[i + 1]
                // Number immediately before '(' or keyword sin, cos, tan, sqrt
                val isNum = curr.isDigit() || curr == ')'
                val isNextKeywordOrParen = next == '(' || 
                    (next == 's' && i + 3 < str.length && str.substring(i + 1, i + 4) == "sin") ||
                    (next == 'c' && i + 3 < str.length && str.substring(i + 1, i + 4) == "cos") ||
                    (next == 't' && i + 3 < str.length && str.substring(i + 1, i + 4) == "tan") ||
                    (next == 's' && i + 4 < str.length && str.substring(i + 1, i + 5) == "sqrt")
                
                if (isNum && isNextKeywordOrParen) {
                    resultBuilder.append("×") // inject multiplication implicit operator
                }
            }
        }
        return resultBuilder.toString()
    }
}
