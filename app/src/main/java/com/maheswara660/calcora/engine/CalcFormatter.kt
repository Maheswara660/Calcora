package com.maheswara660.calcora.engine

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

/**
 * Handles the formatting of numbers and expressions for display.
 */
object CalcFormatter {

    /**
     * Formats a BigDecimal result into a human-readable string with appropriate separators.
     */
    fun formatResult(result: BigDecimal, precision: Int = 10): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        
        // Remove trailing zeros and format
        val plain = result.stripTrailingZeros().toPlainString()
        if (plain.length > 20 || (result.abs() < BigDecimal("0.000001") && result != BigDecimal.ZERO)) {
            return String.format("%.${precision}e", result)
        }

        val df = DecimalFormat("#,###.##########", symbols)
        return df.format(result)
    }

    /**
     * Formats an input expression by adding digit grouping separators.
     */
    fun formatExpression(expression: String): String {
        val sb = StringBuilder()
        var currentNumber = StringBuilder()

        for (char in expression) {
            if (char.isDigit() || char == '.') {
                currentNumber.append(char)
            } else {
                if (currentNumber.isNotEmpty()) {
                    sb.append(formatNumberString(currentNumber.toString()))
                    currentNumber.setLength(0)
                }
                sb.append(char)
            }
        }
        if (currentNumber.isNotEmpty()) {
            sb.append(formatNumberString(currentNumber.toString()))
        }

        return sb.toString()
    }

    private fun formatNumberString(numStr: String): String {
        if (numStr.isEmpty()) return ""
        val parts = numStr.split(".")
        val integerPart = parts[0]
        val formattedInteger = integerPart.reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
        
        return if (parts.size > 1) {
            "$formattedInteger.${parts[1]}"
        } else {
            formattedInteger
        }
    }
}
