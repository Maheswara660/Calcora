package com.maheswara660.calcora.engine

/**
 * Preprocessor for mathematical expressions.
 * 
 * Responsible for converting user-facing input strings into a standardized format
 * compatible with the [CalcEngine]. This includes:
 * - Sanitizing mathematical symbols (e.g., '×' to '*').
 * - Injecting implicit multiplication (e.g., '2π' to '2*π').
 * - Formatting special functions (factorials, square roots, etc.).
 * - Ensuring balanced parentheses for robust parsing.
 */
object CalcPreprocessor {

    /**
     * Processes a raw expression string into a parseable format.
     * 
     * @param expression The raw user input string.
     * @param decimalSeparator The character used for decimals.
     * @param groupingSeparator The character used for digit grouping.
     * @return A sanitized string ready for evaluation.
     */
    fun process(
        expression: String,
        decimalSeparator: String = ".",
        groupingSeparator: String = ","
    ): String {
        var processed = sanitizeSymbols(expression, decimalSeparator, groupingSeparator)
        processed = injectImplicitMultiplication(processed)
        
        if (processed.contains('√')) {
            processed = formatSquareRoot(processed)
        }
        
        if (processed.contains('%')) {
            processed = resolvePercentages(processed)
            processed = processed.replace("%", "/100")
        }
        
        if (processed.contains('!')) {
            processed = formatFactorial(processed)
        }
        
        return closeOpenParentheses(processed)
    }

    /**
     * Replaces visual symbols with internal operator representations.
     */
    private fun sanitizeSymbols(expr: String, dec: String, grp: String): String {
        return expr.replace('×', '*')
            .replace('÷', '/')
            .replace("log₂(", "logtwo(")
            .replace("log(", "logten(")
            .replace("E", "*10^")
            .replace("exp", "xp")
            .replace("cos⁻¹", "acos")
            .replace("sin⁻¹", "asin")
            .replace("tan⁻¹", "atan")
            .replace(grp, "")
            .replace(dec, ".")
    }

    /**
     * Resolves percentage symbols by converting them to divisions.
     */
    private fun resolvePercentages(expr: String): String {
        var result = expr
        var i = 0
        while (i < result.length) {
            if (result[i] == '%') {
                var start = i - 1
                if (start >= 0) {
                    if (result[start] == ')') {
                        var level = 1
                        start--
                        while (start >= 0 && level > 0) {
                            if (result[start] == ')') level++
                            else if (result[start] == '(') level--
                            start--
                        }
                    } else {
                        while (start >= 0 && (result[start].isDigit() || result[start] == '.')) {
                            start--
                        }
                    }
                    val target = result.substring(start + 1, i)
                    result = result.substring(0, start + 1) + "($target/100)" + result.substring(i + 1)
                    i = 0 
                    continue
                }
            }
            i++
        }
        return result
    }

    /**
     * Ensures all open parentheses are properly closed.
     */
    private fun closeOpenParentheses(expr: String): String {
        val open = expr.count { it == '(' }
        val closed = expr.count { it == ')' }
        var result = expr
        if (open > closed) {
            repeat(open - closed) {
                result += ')'
            }
        }
        return result
    }

    /**
     * Injects '*' operators where they are mathematically implied.
     * Example: '2(' becomes '2*(', 'πe' becomes 'π*e'.
     */
    private fun injectImplicitMultiplication(expr: String): String {
        val sb = StringBuilder()
        for (i in expr.indices) {
            val curr = expr[i]
            sb.append(curr)
            if (i < expr.length - 1) {
                val next = expr[i + 1]
                if ((curr.isDigit() || curr == ')' || curr == 'π' || curr == 'e' || curr == '!') && 
                    (next == '(' || next == 'π' || next == 'e' || next.isLetter())) {
                    sb.append('*')
                }
            }
        }
        return sb.toString()
    }

    private fun formatSquareRoot(expr: String): String {
        return expr.replace("√", "sqrt")
    }

    /**
     * Formats factorials from suffix notation to functional notation.
     * Example: '5!' becomes 'factorial(5)'.
     */
    private fun formatFactorial(expr: String): String {
        var result = expr
        var i = result.indexOf('!')
        while (i != -1) {
            var start = i - 1
            if (start >= 0) {
                if (result[start] == ')') {
                    var level = 1
                    start--
                    while (start >= 0 && level > 0) {
                        if (result[start] == ')') level++
                        else if (result[start] == '(') level--
                        start--
                    }
                } else {
                    while (start >= 0 && (result[start].isDigit() || result[start] == '.')) {
                        start--
                    }
                }
                val target = result.substring(start + 1, i)
                result = result.substring(0, start + 1) + "factorial($target)" + result.substring(i + 1)
            }
            i = result.indexOf('!', i + 1)
        }
        return result
    }
}
