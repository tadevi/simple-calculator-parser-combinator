package org.example.evaluator

import org.example.ast.*

class CalculatorEvaluator(private val env: Environment) {

    fun evaluate(node: AstNode): Number =
        when (node) {
            is LiteralExpr -> node.value
            is VariableExpr -> env.lookupVariable(node.name)
            is UnaryExpr -> evalUnaryExpr(node)
            is BinaryExpr -> evalBinaryExpr(node)
            is FunctionCallExpr -> evalFunctionCall(node)
            is AssignmentStmt -> evalAssignment(node)
        }

    // ---------- Assignment ----------

    private fun evalAssignment(stmt: AssignmentStmt): Number {
        val value = evaluate(stmt.value)
        env.setVariable(stmt.name, value)
        return value
    }

    // ---------- Unary ----------

    private fun evalUnaryExpr(expr: UnaryExpr): Number {
        val value = evaluate(expr.operand)

        return when (expr.operator) {
            UnaryOperator.PLUS -> value
            UnaryOperator.MINUS -> negate(value)
        }
    }

    // ---------- Binary ----------

    private fun evalBinaryExpr(expr: BinaryExpr): Number {
        return when (expr.operator) {
            BinaryOperator.ADD -> evalAddition(expr.left, expr.right)
            BinaryOperator.SUB -> evalSubtraction(expr.left, expr.right)
            BinaryOperator.MUL -> evalMultiplication(expr.left, expr.right)
            BinaryOperator.DIV -> evalDivision(expr.left, expr.right)
        }
    }

    private fun evalAddition(leftExpr: Expression, rightExpr: Expression): Number {
        val left = evaluate(leftExpr)
        val right = evaluate(rightExpr)
        return performArithmetic(left, right, Long::plus, Double::plus)
    }

    private fun evalSubtraction(leftExpr: Expression, rightExpr: Expression): Number {
        val left = evaluate(leftExpr)
        val right = evaluate(rightExpr)
        return performArithmetic(left, right, Long::minus, Double::minus)
    }

    private fun evalMultiplication(leftExpr: Expression, rightExpr: Expression): Number {
        val left = evaluate(leftExpr)

        // Short-circuit: if left operand is zero, return zero without evaluating right
        if ((left is Long && left == 0L) || (left is Double && left == 0.0)) {
            return left
        }

        val right = evaluate(rightExpr)

        // Short-circuit: if right operand is zero, return zero
        if ((right is Long && right == 0L) || (right is Double && right == 0.0)) {
            return right
        }

        return performArithmetic(left, right, Long::times, Double::times)
    }

    private fun evalDivision(leftExpr: Expression, rightExpr: Expression): Number {
        val left = evaluate(leftExpr)
        val right = evaluate(rightExpr)
        return performDivision(left, right)
    }

    // ---------- Function call ----------

    private fun evalFunctionCall(expr: FunctionCallExpr): Number {
        try {
            val fn = env.lookupFunction(expr.name)
            val args = expr.arguments.map { evaluate(it) }
            return fn(args)
        } catch (e: Exception) {
            throw IllegalStateException("Error calling function '${expr.name}': ${e.message}")
        }
    }

    // ---------- Helpers ----------
    private fun performArithmetic(
        left: Number,
        right: Number,
        longOp: (Long, Long) -> Long,
        doubleOp: (Double, Double) -> Double
    ): Number {
        return if (left is Double || right is Double) {
            doubleOp(left.toDouble(), right.toDouble())
        } else {
            longOp(left.toLong(), right.toLong())
        }
    }

    private fun performDivision(left: Number, right: Number): Number {
        val rightValue = right.toDouble()
        if (rightValue == 0.0) {
            throw ArithmeticException("Division by zero")
        }
        return left.toDouble() / rightValue
    }

    private fun negate(n: Number): Number = if (n is Double) -n else -n.toLong()
}