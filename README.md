# Calculator

A simple calculator implementation in Kotlin with support for arithmetic operations, variables, and functions.

## Features

- Basic arithmetic operations: `+`, `-`, `*`, `/`
- Variable assignments: `x = 10`
- Function calls: `pow(2, 3)`, `sin(1.5)`
- Interactive REPL interface
- Proper error handling and type safety

## Grammar

The calculator follows this BNF grammar:

```bnf
program     ::= statement ;

statement   ::= assignment
              | expression ;

assignment  ::= IDENTIFIER "=" expression ;

expression  ::= additive ;

additive    ::= term (("+" | "-") term)* ;

term        ::= unary (("*" | "/") unary)* ;

unary       ::= ("+" | "-") unary
              | primary ;

primary     ::= NUMBER
              | IDENTIFIER
              | functionCall
              | "(" expression ")" ;

functionCall
            ::= IDENTIFIER "(" arguments? ")" ;

arguments   ::= expression ("," expression)* ;
```

### Tokens

```bnf
NUMBER      ::= LONG | DOUBLE ;
IDENTIFIER  ::= [a-z]{1,10} ;
LONG        ::= [0-9]+ ;
DOUBLE      ::= [0-9]+ "." [0-9]+ ;
```

### Identifier Rules

Variable and function names must follow these constraints:
- **Lowercase only**: Only letters `a-z` are allowed
- **Length limit**: Maximum 10 characters
- **Examples**:
  - ✅ Valid: `x`, `result`, `temp`, `abc`
  - ❌ Invalid: `X` (uppercase), `my_variable` (underscore), `myvar123` (numbers), `verylongname` (>10 chars)

**Note**: The current implementation only allows lowercase letters, no numbers or underscores.

### Operator Precedence

The grammar implements standard mathematical operator precedence (highest to lowest):

1. **Unary operators**: `+x`, `-x` (right-associative)
2. **Multiplicative**: `*`, `/` (left-associative) - implemented as `term`
3. **Additive**: `+`, `-` (left-associative) - implemented as `additive`
4. **Assignment**: `=` (right-associative)

Note: The implementation uses the names `term` and `additive` which correspond to the traditional grammar terms `multiplicative` and `additive` respectively.

## Architecture

The calculator is organized into separate packages:

- **`ast/`** - Abstract Syntax Tree definitions
  - `AstNode.kt` - Base AST interface
  - `Expression.kt` - Expression classes
  - `Statement.kt` - Statement classes
  - `Operators.kt` - Operator enums

- **`parser/`** - Parser implementation
  - `CalculatorParser.kt` - Main parser using BetterParse library
  - `SafeNumberParser.kt` - Robust number parsing with overflow handling

- **`evaluator/`** - Evaluation engine
  - `CalculatorEvaluator.kt` - Expression evaluator
  - `Environment.kt` - Variable and function environment

## Usage

### Running the Calculator

```bash
./gradlew run
```

### Example Session

```
Calculator REPL - Enter expressions or assignments. Type 'exit' to quit.
> 2 + 3 * 4
14
> x = 10
10
> pow(2, x)
1024.0
> sin(x)
-0.5440211108893698
> cos(0)
1.0
> tan(x)
0.6483608274590866
> div(x, 3)
3
> exit
```

### Predefined Functions

#### Trigonometric Functions
- `sin(x)` - Sine function (input in radians)
- `cos(x)` - Cosine function (input in radians)
- `tan(x)` - Tangent function (input in radians)

#### Mathematical Functions
- `pow(base, exponent)` - Power function (returns Double)

#### Utility Functions
- `div(a, b)` - Integer division with zero-check (returns Long)

## Error Handling

The calculator provides clear error messages for:

- Division by zero: `5 / 0` → `"Division by zero"`
- Undefined variables: `y + 1` → `"Undefined variable: 'y'"`
- Undefined functions: `foo(1)` → `"Undefined function: 'foo'"`
- Invalid syntax: `2 +` → Parse error
- Number overflow: Large numbers automatically convert to Double

## Building

```bash
./gradlew build
```

## Testing

```bash
./gradlew test
```