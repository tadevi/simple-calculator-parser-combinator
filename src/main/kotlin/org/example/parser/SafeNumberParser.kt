package org.example.parser

import org.example.ast.Expression
import org.example.ast.LiteralExpr

/**
 * Safe number parsing utilities with proper error handling
 */
object SafeNumberParser {
    fun parseNumberSafe(text: String): Expression {
        return try {
            // Check if it contains decimal point
            if ('.' in text) {
                val doubleValue = text.toDouble()
                if (!doubleValue.isFinite()) {
                    throw NumberFormatException("Number too large: $text")
                }
                LiteralExpr(doubleValue)
            } else {
                // Try Long first
                try {
                    LiteralExpr(text.toLong())
                } catch (e: NumberFormatException) {
                    // If Long overflows, try Double
                    val doubleValue = text.toDouble()
                    if (!doubleValue.isFinite()) {
                        throw NumberFormatException("Number too large: $text")
                    }
                    LiteralExpr(doubleValue)
                }
            }
        } catch (e: NumberFormatException) {
            throw IllegalArgumentException("Invalid number format: '$text'", e)
        }
    }
}