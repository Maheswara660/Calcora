package com.maheswara660.calcora.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

/**
 * Core mathematical engine for the application.
 * 
 * Provides high-precision arithmetic using [BigDecimal] and a custom recursive descent parser.
 * Supports standard arithmetic operations, scientific functions, and custom constant evaluation.
 * 
 * @param precision The number of significant digits to use for calculations.
 */
class CalcEngine(private val precision: Int = 16) {

    private val mathContext = MathContext(precision, RoundingMode.HALF_UP)

    var hasDivisionByZero = false
    var hasDomainError = false
    var hasSyntaxError = false

    /**
     * Evaluates a mathematical expression and returns the result as a [BigDecimal].
     * 
     * @param expression The sanitized mathematical string to evaluate.
     * @param isDegreeMode Whether to treat trigonometric inputs as degrees (true) or radians (false).
     * @return The calculated result, or [BigDecimal.ZERO] if an error occurs.
     */
    fun calculate(expression: String, isDegreeMode: Boolean = true): BigDecimal {
        resetErrors()
        return try {
            Parser(expression, isDegreeMode).parse()
        } catch (e: Exception) {
            hasSyntaxError = true
            BigDecimal.ZERO
        }
    }

    private fun resetErrors() {
        hasDivisionByZero = false
        hasDomainError = false
        hasSyntaxError = false
    }

    /**
     * Internal recursive descent parser.
     * Grammar rules:
     * - Expression: Term (( '+' | '-' ) Term)*
     * - Term: Factor (( '*' | '/' ) Factor)*
     * - Factor: Unary? ( Number | Function | '(' Expression ')' ) ( '^' Factor )?
     */
    private inner class Parser(private val input: String, private val isDegreeMode: Boolean) {
        private var pos = -1
        private var char = 0

        private fun nextChar() {
            char = if (++pos < input.length) input[pos].code else -1
        }

        private fun consume(charToEat: Int): Boolean {
            while (char == ' '.code) nextChar()
            if (char == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): BigDecimal {
            nextChar()
            val result = parseExpression()
            if (pos < input.length) hasSyntaxError = true
            return result
        }

        private fun parseExpression(): BigDecimal {
            var x = parseTerm()
            while (true) {
                when {
                    consume('+'.code) -> x = x.add(parseTerm(), mathContext)
                    consume('-'.code) -> x = x.subtract(parseTerm(), mathContext)
                    else -> return x
                }
            }
        }

        private fun parseTerm(): BigDecimal {
            var x = parseFactor()
            while (true) {
                when {
                    consume('*'.code) -> x = x.multiply(parseFactor(), mathContext)
                    consume('/'.code) -> {
                        val divisor = parseFactor()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                            hasDivisionByZero = true
                            x = BigDecimal.ZERO
                        } else {
                            x = x.divide(divisor, mathContext)
                        }
                    }
                    else -> return x
                }
            }
        }

        private fun parseFactor(): BigDecimal {
            if (consume('+'.code)) return parseFactor()
            if (consume('-'.code)) return parseFactor().negate()

            var x: BigDecimal
            val startPos = pos
            
            if (consume('('.code)) {
                x = parseExpression()
                consume(')'.code)
            } else if ((char >= '0'.code && char <= '9'.code) || char == '.'.code) {
                while ((char >= '0'.code && char <= '9'.code) || char == '.'.code) nextChar()
                x = BigDecimal(input.substring(startPos, pos))
            } else if (char >= 'a'.code && char <= 'z'.code) {
                while (char >= 'a'.code && char <= 'z'.code) nextChar()
                val func = input.substring(startPos, pos)
                x = parseFactor()
                x = when (func) {
                    "sqrt" -> if (x >= BigDecimal.ZERO) x.sqrt(mathContext) else { hasDomainError = true; BigDecimal.ZERO }
                    "sin" -> {
                        val rad = if (isDegreeMode) Math.toRadians(x.toDouble()) else x.toDouble()
                        sin(rad).toBigDecimal(mathContext)
                    }
                    "cos" -> {
                        val rad = if (isDegreeMode) Math.toRadians(x.toDouble()) else x.toDouble()
                        cos(rad).toBigDecimal(mathContext)
                    }
                    "tan" -> {
                        val rad = if (isDegreeMode) Math.toRadians(x.toDouble()) else x.toDouble()
                        tan(rad).toBigDecimal(mathContext)
                    }
                    "asin" -> {
                        val res = asin(x.toDouble())
                        val out = if (isDegreeMode) Math.toDegrees(res) else res
                        out.toBigDecimal(mathContext)
                    }
                    "acos" -> {
                        val res = acos(x.toDouble())
                        val out = if (isDegreeMode) Math.toDegrees(res) else res
                        out.toBigDecimal(mathContext)
                    }
                    "atan" -> {
                        val res = atan(x.toDouble())
                        val out = if (isDegreeMode) Math.toDegrees(res) else res
                        out.toBigDecimal(mathContext)
                    }
                    "sinh" -> sinh(x.toDouble()).toBigDecimal(mathContext)
                    "cosh" -> cosh(x.toDouble()).toBigDecimal(mathContext)
                    "tanh" -> tanh(x.toDouble()).toBigDecimal(mathContext)
                    "abs" -> x.abs(mathContext)
                    "ln" -> if (x > BigDecimal.ZERO) ln(x.toDouble()).toBigDecimal(mathContext) else { hasDomainError = true; BigDecimal.ZERO }
                    "logten" -> if (x > BigDecimal.ZERO) log10(x.toDouble()).toBigDecimal(mathContext) else { hasDomainError = true; BigDecimal.ZERO }
                    "factorial" -> calculateFactorial(x)
                    else -> { hasSyntaxError = true; BigDecimal.ZERO }
                }
            } else if (char == 'π'.code) {
                nextChar()
                x = Math.PI.toBigDecimal(mathContext)
            } else if (char == 'e'.code) {
                nextChar()
                x = Math.E.toBigDecimal(mathContext)
            } else {
                hasSyntaxError = true
                x = BigDecimal.ZERO
            }

            if (consume('^'.code)) {
                val exponent = parseFactor()
                x = Math.pow(x.toDouble(), exponent.toDouble()).toBigDecimal(mathContext)
            }
            
            return x
        }

        private fun calculateFactorial(n: BigDecimal): BigDecimal {
            if (n < BigDecimal.ZERO) { hasDomainError = true; return BigDecimal.ZERO }
            var result = BigDecimal.ONE
            var i = BigDecimal.ONE
            while (i <= n) {
                result = result.multiply(i, mathContext)
                i = i.add(BigDecimal.ONE)
            }
            return result
        }
    }
}
