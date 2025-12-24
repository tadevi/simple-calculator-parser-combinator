package org.example.evaluator

import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

typealias Function = (List<Number>) -> Number

class Environment {
    private val variables = mutableMapOf<String, Number>()
    private val functions = mutableMapOf<String, Function>()

    fun lookupVariable(name: String): Number =
        variables[name] ?: throw IllegalStateException("Undefined variable: '$name'")

    fun setVariable(name: String, value: Number) {
        variables[name] = value
    }

    fun lookupFunction(name: String): Function =
        functions[name] ?: throw IllegalStateException("Undefined function: '$name'")

    private fun requireArity(name: String, args: List<Number>, expected: Int) {
        require(args.size == expected) {
            "Function '$name' requires $expected argument(s), but got ${args.size}"
        }
    }

    init {
        // Set up predefined functions
        functions["sin"] = { args ->
            requireArity("sin", args, 1)
            sin(args.single().toDouble())
        }

        functions["cos"] = { args ->
            requireArity("cos", args, 1)
            cos(args.single().toDouble())
        }


        functions["tan"] = { args ->
            requireArity("tan", args, 1)
            tan(args.single().toDouble())
        }

        functions["pow"] = { args ->
            requireArity("pow", args, 2)
            args[0].toDouble().pow(args[1].toDouble())
        }

        functions["div"] = { args ->
            requireArity("div", args, 2)
            val divisor = args[1].toLong()
            if (divisor == 0L) {
                throw ArithmeticException("Division by zero in integer division")
            }
            args[0].toLong() / divisor
        }
    }
}