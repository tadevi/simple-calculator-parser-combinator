package org.example.ast

sealed interface Expression : AstNode

// Long or Double
data class LiteralExpr(val value: Number) : Expression

data class VariableExpr(val name: String) : Expression

data class UnaryExpr(val operator: UnaryOperator, val operand: Expression) : Expression

data class BinaryExpr(val left: Expression, val operator: BinaryOperator, val right: Expression) : Expression

data class FunctionCallExpr(val name: String, val arguments: List<Expression>) : Expression