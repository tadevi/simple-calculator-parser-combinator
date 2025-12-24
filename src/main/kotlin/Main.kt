package org.example

import com.github.h0tk3y.betterParse.grammar.parseToEnd
import org.example.evaluator.Environment
import org.example.evaluator.CalculatorEvaluator
import org.example.parser.CALCULATOR_PARSER
import java.util.Scanner

fun main() {
    val env = Environment()
    val evaluator = CalculatorEvaluator(env)

    val scanner = Scanner(System.`in`)

    println("Calculator REPL - Enter expressions or assignments. Type 'exit' to quit.")

    while (true) {
        print("> ")
        if (!scanner.hasNextLine()) break

        val command = scanner.nextLine().trim()
        if (command.isEmpty()) continue
        if (command == "exit") break

        try {
            val ast = CALCULATOR_PARSER.parseToEnd(command)
            val result = evaluator.evaluate(ast)
            println(result)
        } catch (e: Exception) {
            println("Error: ${e.message}")
        }
    }
}