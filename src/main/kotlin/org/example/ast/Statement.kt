package org.example.ast

sealed interface Statement : AstNode

data class AssignmentStmt(val name: String, val value: Expression) : Statement