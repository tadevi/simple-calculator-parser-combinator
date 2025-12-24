package org.example.parser

import com.github.h0tk3y.betterParse.combinators.*
import com.github.h0tk3y.betterParse.grammar.Grammar
import com.github.h0tk3y.betterParse.grammar.parser
import com.github.h0tk3y.betterParse.lexer.literalToken
import com.github.h0tk3y.betterParse.lexer.regexToken
import com.github.h0tk3y.betterParse.parser.Parser
import org.example.ast.*

/**
 * Calculator parser implementation using BetterParse library.
 * Grammar specification available in README.md
 */
val CALCULATOR_PARSER = object : Grammar<AstNode>() {

    // ---- Tokens ----
    val DOUBLE by regexToken("[0-9]+\\.[0-9]+")
    val LONG by regexToken("[0-9]+")
    val IDENTIFIER by regexToken("[a-z]{1,10}")  // Lowercase only, max 10 characters
    val L_PAREN by literalToken("(")
    val R_PAREN by literalToken(")")
    val COMMA by literalToken(",")
    val PLUS by literalToken("+")
    val MINUS by literalToken("-")
    val MUL by literalToken("*")
    val DIV by literalToken("/")
    val ASSIGN by literalToken("=")
    val ws by regexToken("\\s+", ignore = true)

    // ---- Parsers ----

    // literals - safe number parsing
    val number: Parser<Expression> =
        DOUBLE.map { SafeNumberParser.parseNumberSafe(it.text) }
            .or(LONG.map { SafeNumberParser.parseNumberSafe(it.text) })

    val variable: Parser<Expression> =
        IDENTIFIER.map { VariableExpr(it.text) }

    // forward reference
    val expression: Parser<Expression> by lazy { additive }

    // function call
    val arguments: Parser<List<Expression>> = parser {
        separatedTerms(expression, COMMA, acceptZero = true)
    }

    val functionCall: Parser<Expression> = (IDENTIFIER * -L_PAREN * arguments * -R_PAREN)
        .map { (name, args) ->
            FunctionCallExpr(name.text, args)
        }

    // primary
    val primary: Parser<Expression> = parser {
        functionCall
            .or(number)
            .or(variable)
            .or(-L_PAREN * expression * -R_PAREN)
    }

    // unary
    val unary: Parser<Expression> = parser {
        ((PLUS or MINUS) * unary).map { (op, expr) ->
            UnaryExpr(UnaryOperator.from(op.text), expr)
        }.or(primary)
    }

    // term: handles * and / operations
    val term: Parser<Expression> =
        leftAssociative(unary, MUL or DIV) { left, op, right ->
            BinaryExpr(left, BinaryOperator.from(op.text), right)
        }

    // additive: handles + and - operations
    val additive: Parser<Expression> =
        leftAssociative(term, PLUS or MINUS) { left, op, right ->
            BinaryExpr(left, BinaryOperator.from(op.text), right)
        }

    // assignment
    val assignment: Parser<AstNode> =
        (IDENTIFIER * -ASSIGN * expression)
            .map { (name, expr) ->
                AssignmentStmt(name.text, expr)
            }

    // statement
    val statement: Parser<AstNode> =
        assignment.or(expression)

    override val rootParser: Parser<AstNode>
        get() = statement
}