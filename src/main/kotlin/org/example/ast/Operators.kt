package org.example.ast

enum class UnaryOperator {
    PLUS, MINUS;

    companion object {
        fun from(operator: String): UnaryOperator {
            return when (operator) {
                "+" -> PLUS
                "-" -> MINUS
                else -> throw IllegalArgumentException("Unsupported unary operator: $operator")
            }
        }
    }
}

enum class BinaryOperator {
    ADD, SUB, MUL, DIV;

    companion object {
        fun from(operator: String): BinaryOperator {
            return when (operator) {
                "+" -> ADD
                "-" -> SUB
                "*" -> MUL
                "/" -> DIV
                else -> throw IllegalArgumentException("Unsupported binary operator: $operator")
            }
        }
    }
}