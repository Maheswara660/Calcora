package com.maheswara660.calcora.calculator

import com.maheswara660.calcora.engine.CalcEngine
import com.maheswara660.calcora.engine.CalcPreprocessor
import com.maheswara660.calcora.engine.CalcFormatter
import java.math.BigDecimal

object Evaluator {
    var isCalculated = false
    private val engine = CalcEngine()

    fun evaluate(expr: String): String {
        if (expr == "Anastasia") {
            isCalculated = false
            return "I love you❤️"
        }

        if (expr.isEmpty()) {
            isCalculated = false
            return ""
        }

        return try {
            val preprocessed = CalcPreprocessor.process(expr)
            val result = engine.calculate(preprocessed, isDegreeMode = true)

            when {
                engine.hasDivisionByZero -> {
                    isCalculated = false
                    "Division by Zero"
                }
                engine.hasDomainError -> {
                    isCalculated = false
                    "Domain Error"
                }
                engine.hasSyntaxError -> {
                    isCalculated = false
                    "Error"
                }
                else -> {
                    isCalculated = true
                    CalcFormatter.formatResult(result)
                }
            }
        } catch (e: Exception) {
            isCalculated = false
            "Error"
        }
    }
}
