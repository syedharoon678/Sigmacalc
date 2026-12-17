package com.example.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.sign

enum class AngleUnit(val label: String) {
    DEG("DEG"),
    RAD("RAD"),
    GRAD("GRAD")
}

sealed class EvalResult {
    data class Success(val value: Complex, val formatted: String) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

private sealed class Token {
    data class Number(val value: Double) : Token()
    data class Ident(val name: String) : Token()
    data class Op(val symbol: String) : Token()
    data class Postfix(val symbol: String) : Token()
    data object LParen : Token()
    data object RParen : Token()
    data object LFloor : Token()
    data object RFloor : Token()
    data object LCeil : Token()
    data object RCeil : Token()
    data object Comma : Token()
}

private sealed class Expr {
    data class Literal(val value: Complex) : Expr()
    data class Variable(val name: String) : Expr()
    data class Unary(val op: String, val inner: Expr) : Expr()
    data class Binary(val op: String, val left: Expr, val right: Expr) : Expr()
    data class Call(val name: String, val args: List<Expr>) : Expr()
    data class Floor(val inner: Expr) : Expr()
    data class Ceil(val inner: Expr) : Expr()
}

object MathEngine {

    private val MULTI_TOKENS = listOf(
        "d/dx", "∂/∂x",
        "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
        "sin⁻¹", "cos⁻¹", "tan⁻¹",
        "csc⁻¹", "sec⁻¹", "cot⁻¹",
        "arcsinh", "arccosh", "arctanh",
        "arcsin", "arccos", "arctan",
        "asinh", "acosh", "atanh",
        "asin", "acos", "atan", "acsc", "asec", "acot",
        "sinh", "cosh", "tanh",
        "sin", "cos", "tan", "csc", "sec", "cot",
        "log₁₀", "log10", "log₂", "log2", "log_b", "logb", "log", "ln",
        "gamma", "zeta", "erf",
        "floor", "ceil", "round", "sqrt", "cbrt", "root",
        "nCr", "nPr", "gcd", "lcm", "mod",
        "conj", "arg", "abs", "sgn", "lim",
        "Re", "re", "Im", "im",
        "Ans", "ans", "inf", "tau", "phi", "pi",
        "ⁿ√", "⁻¹"
    ).sortedByDescending { it.length }

    private val FUNCTIONS = setOf(
        "d/dx", "∂/∂x", "∂",
        "sinh⁻¹", "cosh⁻¹", "tanh⁻¹", "sin⁻¹", "cos⁻¹", "tan⁻¹", "csc⁻¹", "sec⁻¹", "cot⁻¹",
        "arcsinh", "arccosh", "arctanh", "arcsin", "arccos", "arctan",
        "asinh", "acosh", "atanh", "asin", "acos", "atan", "acsc", "asec", "acot",
        "sinh", "cosh", "tanh", "sin", "cos", "tan", "csc", "sec", "cot",
        "log₁₀", "log10", "log₂", "log2", "log_b", "logb", "log", "ln",
        "gamma", "Γ", "zeta", "ζ", "erf",
        "floor", "ceil", "round", "sqrt", "cbrt", "root", "√", "∛", "ⁿ√",
        "nCr", "nPr", "C", "P", "gcd", "lcm",
        "conj", "arg", "abs", "sgn", "Re", "re", "Im", "im",
        "∫", "Σ", "∏", "lim"
    )

    private val CONSTANTS = mapOf(
        "π" to Complex(PI, 0.0),
        "pi" to Complex(PI, 0.0),
        "e" to Complex(kotlin.math.E, 0.0),
        "τ" to Complex(2.0 * PI, 0.0),
        "tau" to Complex(2.0 * PI, 0.0),
        "φ" to Complex((1.0 + kotlin.math.sqrt(5.0)) / 2.0, 0.0),
        "phi" to Complex((1.0 + kotlin.math.sqrt(5.0)) / 2.0, 0.0),
        "γ" to Complex(0.5772156649015329, 0.0),
        "∞" to Complex(Double.POSITIVE_INFINITY, 0.0),
        "inf" to Complex(Double.POSITIVE_INFINITY, 0.0),
        "i" to Complex.I
    )

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        ans: Complex = Complex.ZERO,
        scientificMode: Boolean = false,
        autoCloseParens: Boolean = true
    ): EvalResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return EvalResult.Error("Empty expression")

        return try {
            val balanced = if (autoCloseParens) autoBalanceDelimiters(trimmed) else trimmed
            val tokens = insertImplicitMultiplication(tokenize(balanced))
            val ast = Parser(tokens).parse()
            val env = mutableMapOf("Ans" to ans, "ans" to ans)
            val result = evalAst(ast, angleUnit, env)
            EvalResult.Success(result, result.format(scientificMode))
        } catch (e: MathDomainException) {
            EvalResult.Error(e.message ?: "Math domain error")
        } catch (e: MathSyntaxException) {
            EvalResult.Error(e.message ?: "Syntax error")
        } catch (_: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    private fun autoBalanceDelimiters(input: String): String {
        var parens = 0
        var floors = 0
        var ceils = 0
        for (ch in input) {
            when (ch) {
                '(' -> parens++
                ')' -> if (parens > 0) parens--
                '⌊' -> floors++
                '⌋' -> if (floors > 0) floors--
                '⌈' -> ceils++
                '⌉' -> if (ceils > 0) ceils--
            }
        }
        if (parens == 0 && floors == 0 && ceils == 0) return input
        val sb = StringBuilder(input)
        repeat(floors) { sb.append('⌋') }
        repeat(ceils) { sb.append('⌉') }
        repeat(parens) { sb.append(')') }
        return sb.toString()
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var idx = 0
        val len = input.length

        while (idx < len) {
            val ch = input[idx]
            if (ch.isWhitespace()) {
                idx++
                continue
            }

            // Number literal
            if (ch.isDigit() || (ch == '.' && idx + 1 < len && input[idx + 1].isDigit())) {
                val start = idx
                var hasDot = ch == '.'
                idx++
                while (idx < len) {
                    val c = input[idx]
                    if (c.isDigit()) {
                        idx++
                    } else if (c == '.' && !hasDot) {
                        hasDot = true
                        idx++
                    } else {
                        break
                    }
                }
                // Check scientific notation e.g. 1.5e-4 or 2E+3
                if (idx < len && (input[idx] == 'e' || input[idx] == 'E')) {
                    val nextIdx = idx + 1
                    if (nextIdx < len) {
                        val signChar = input[nextIdx]
                        val expDigitIdx = if (signChar == '+' || signChar == '-' || signChar == '−') nextIdx + 1 else nextIdx
                        if (expDigitIdx < len && input[expDigitIdx].isDigit()) {
                            idx = expDigitIdx + 1
                            while (idx < len && input[idx].isDigit()) idx++
                        }
                    }
                }
                val numStr = input.substring(start, idx).replace('−', '-')
                val value = numStr.toDoubleOrNull()
                    ?: throw MathSyntaxException("Invalid number: $numStr")
                tokens.add(Token.Number(value))
                continue
            }

            // Check multi-character known tokens
            val matchedMulti = MULTI_TOKENS.firstOrNull { input.startsWith(it, idx) }
            if (matchedMulti != null) {
                when (matchedMulti) {
                    "⁻¹" -> tokens.add(Token.Postfix("⁻¹"))
                    "mod" -> tokens.add(Token.Op("mod"))
                    else -> tokens.add(Token.Ident(matchedMulti))
                }
                idx += matchedMulti.length
                continue
            }

            // Single characters
            when (ch) {
                '(' -> { tokens.add(Token.LParen); idx++ }
                ')' -> { tokens.add(Token.RParen); idx++ }
                '⌊' -> { tokens.add(Token.LFloor); idx++ }
                '⌋' -> { tokens.add(Token.RFloor); idx++ }
                '⌈' -> { tokens.add(Token.LCeil); idx++ }
                '⌉' -> { tokens.add(Token.RCeil); idx++ }
                ',' -> { tokens.add(Token.Comma); idx++ }
                '+' -> { tokens.add(Token.Op("+")); idx++ }
                '-', '−' -> { tokens.add(Token.Op("-")); idx++ }
                '*', '×', '·' -> { tokens.add(Token.Op("*")); idx++ }
                '/', '÷' -> { tokens.add(Token.Op("/")); idx++ }
                '^' -> { tokens.add(Token.Op("^")); idx++ }
                '!' -> { tokens.add(Token.Postfix("!")); idx++ }
                '%' -> { tokens.add(Token.Postfix("%")); idx++ }
                '²' -> { tokens.add(Token.Postfix("²")); idx++ }
                '³' -> { tokens.add(Token.Postfix("³")); idx++ }
                '°' -> { tokens.add(Token.Postfix("°")); idx++ }
                '√', '∛', '∫', 'Σ', '∏', 'Γ', 'ζ', '∂', 'π', 'τ', 'φ', 'γ', '∞' -> {
                    tokens.add(Token.Ident(ch.toString()))
                    idx++
                }
                else -> {
                    if (ch.isLetter()) {
                        // Single letter variable or constant (e.g., x, k, t, e, i, C, P)
                        tokens.add(Token.Ident(ch.toString()))
                        idx++
                    } else {
                        throw MathSyntaxException("Unexpected symbol: $ch")
                    }
                }
            }
        }
        return tokens
    }

    private fun isPrefixFunction(ident: String): Boolean =
        ident in FUNCTIONS

    private fun isValueEnd(token: Token): Boolean = when (token) {
        is Token.Number, is Token.RParen, is Token.RFloor, is Token.RCeil, is Token.Postfix -> true
        is Token.Ident -> !isPrefixFunction(token.name)
        else -> false
    }

    private fun isValueStart(token: Token): Boolean = when (token) {
        is Token.Number, is Token.LParen, is Token.LFloor, is Token.LCeil, is Token.Ident -> true
        else -> false
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val out = mutableListOf<Token>()
        for (i in tokens.indices) {
            val curr = tokens[i]
            if (out.isNotEmpty()) {
                val prev = out.last()
                if (isValueEnd(prev) && isValueStart(curr)) {
                    out.add(Token.Op("*"))
                }
            }
            out.add(curr)
        }
        return out
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parse(): Expr {
            val expr = parseAddSub()
            if (pos < tokens.size) {
                throw MathSyntaxException("Unexpected token near '${tokens[pos]}'")
            }
            return expr
        }

        private fun parseAddSub(): Expr {
            var left = parseMulDiv()
            while (true) {
                val tok = peek()
                if (tok is Token.Op && (tok.symbol == "+" || tok.symbol == "-")) {
                    consume()
                    val right = parseMulDiv()
                    left = Expr.Binary(tok.symbol, left, right)
                } else break
            }
            return left
        }

        private fun parseMulDiv(): Expr {
            var left = parseUnary()
            while (true) {
                val tok = peek()
                if (tok is Token.Op && (tok.symbol == "*" || tok.symbol == "/" || tok.symbol == "mod")) {
                    consume()
                    val right = parseUnary()
                    left = Expr.Binary(tok.symbol, left, right)
                } else break
            }
            return left
        }

        private fun parseUnary(): Expr {
            val tok = peek()
            if (tok is Token.Op && (tok.symbol == "+" || tok.symbol == "-")) {
                consume()
                val inner = parseUnary()
                return if (tok.symbol == "-") Expr.Unary("-", inner) else inner
            }
            return parsePower()
        }

        private fun parsePower(): Expr {
            val base = parsePostfix()
            val tok = peek()
            if (tok is Token.Op && tok.symbol == "^") {
                consume()
                // Right-associative power, allow unary minus in exponent like 2^-3
                val exp = parseUnary()
                return Expr.Binary("^", base, exp)
            }
            return base
        }

        private fun parsePostfix(): Expr {
            var expr = parsePrefixRadicalOrPrimary()
            while (true) {
                val tok = peek()
                if (tok is Token.Postfix) {
                    consume()
                    expr = Expr.Unary(tok.symbol, expr)
                } else break
            }
            return expr
        }

        private fun parsePrefixRadicalOrPrimary(): Expr {
            val tok = peek()
            if (tok is Token.Ident && (tok.name == "√" || tok.name == "∛") && peekAt(1) !is Token.LParen) {
                consume()
                val inner = parsePrefixRadicalOrPrimary()
                return Expr.Call(tok.name, listOf(inner))
            }
            return parsePrimary()
        }

        private fun peekAt(offset: Int): Token? = tokens.getOrNull(pos + offset)

        private fun parsePrimary(): Expr {
            val tok = peek() ?: throw MathSyntaxException("Unexpected end of expression")
            return when (tok) {
                is Token.Number -> {
                    consume()
                    Expr.Literal(Complex(tok.value, 0.0))
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseAddSub()
                    if (peek() != Token.RParen) throw MathSyntaxException("Missing ')'")
                    consume()
                    inner
                }
                is Token.LFloor -> {
                    consume()
                    val inner = parseAddSub()
                    if (peek() != Token.RFloor) throw MathSyntaxException("Missing '⌋'")
                    consume()
                    Expr.Floor(inner)
                }
                is Token.LCeil -> {
                    consume()
                    val inner = parseAddSub()
                    if (peek() != Token.RCeil) throw MathSyntaxException("Missing '⌉'")
                    consume()
                    Expr.Ceil(inner)
                }
                is Token.Ident -> {
                    consume()
                    if (peek() == Token.LParen) {
                        consume()
                        val args = mutableListOf<Expr>()
                        if (peek() != Token.RParen) {
                            args.add(parseAddSub())
                            while (peek() == Token.Comma) {
                                consume()
                                args.add(parseAddSub())
                            }
                        }
                        if (peek() != Token.RParen) throw MathSyntaxException("Missing ')' after ${tok.name}")
                        consume()
                        Expr.Call(tok.name, args)
                    } else if (isPrefixFunction(tok.name)) {
                        // Allow shorthand like sin 30 or ln 2
                        val arg = parsePrefixRadicalOrPrimary()
                        Expr.Call(tok.name, listOf(arg))
                    } else {
                        Expr.Variable(tok.name)
                    }
                }
                else -> throw MathSyntaxException("Unexpected token: $tok")
            }
        }
    }

    private fun toRadians(value: Complex, angleUnit: AngleUnit): Complex {
        if (!value.isReal) return value
        val rad = when (angleUnit) {
            AngleUnit.RAD -> value.re
            AngleUnit.DEG -> value.re * PI / 180.0
            AngleUnit.GRAD -> value.re * PI / 200.0
        }
        return Complex(rad, 0.0)
    }

    private fun fromRadians(value: Complex, angleUnit: AngleUnit): Complex {
        if (!value.isReal) return value
        val out = when (angleUnit) {
            AngleUnit.RAD -> value.re
            AngleUnit.DEG -> value.re * 180.0 / PI
            AngleUnit.GRAD -> value.re * 200.0 / PI
        }
        return Complex(out, 0.0)
    }

    private fun evalAst(
        expr: Expr,
        angleUnit: AngleUnit,
        env: MutableMap<String, Complex>
    ): Complex = when (expr) {
        is Expr.Literal -> expr.value
        is Expr.Variable -> {
            env[expr.name]
                ?: CONSTANTS[expr.name]
                ?: throw MathSyntaxException("Unknown variable '${expr.name}'")
        }
        is Expr.Floor -> {
            val v = evalAst(expr.inner, angleUnit, env).requireReal("⌊x⌋")
            Complex(floor(v), 0.0)
        }
        is Expr.Ceil -> {
            val v = evalAst(expr.inner, angleUnit, env).requireReal("⌈x⌉")
            Complex(ceil(v), 0.0)
        }
        is Expr.Unary -> {
            val v = evalAst(expr.inner, angleUnit, env)
            when (expr.op) {
                "-" -> -v
                "!" -> SpecialFunctions.factorial(v)
                "%" -> v / Complex(100.0, 0.0)
                "²" -> v * v
                "³" -> v * v * v
                "⁻¹" -> Complex.ONE / v
                "°" -> {
                    val deg = v.requireReal("°")
                    Complex(deg * PI / 180.0, 0.0)
                }
                else -> throw MathSyntaxException("Unknown unary operator ${expr.op}")
            }
        }
        is Expr.Binary -> {
            val l = evalAst(expr.left, angleUnit, env)
            val r = evalAst(expr.right, angleUnit, env)
            when (expr.op) {
                "+" -> l + r
                "-" -> l - r
                "*" -> l * r
                "/" -> l / r
                "^" -> l.powC(r)
                "mod" -> {
                    val lr = l.requireReal("mod")
                    val rr = r.requireReal("mod")
                    if (rr == 0.0) throw MathDomainException("Modulo by zero")
                    Complex(lr % rr, 0.0)
                }
                else -> throw MathSyntaxException("Unknown operator ${expr.op}")
            }
        }
        is Expr.Call -> evalCall(expr.name, expr.args, angleUnit, env)
    }

    private fun evalCall(
        name: String,
        args: List<Expr>,
        angleUnit: AngleUnit,
        env: MutableMap<String, Complex>
    ): Complex {
        // Special calculus & series bindings (do not eagerly evaluate body expr)
        when (name) {
            "∫" -> {
                val (body, varName, aExpr, bExpr) = when (args.size) {
                    3 -> Quadruple(args[0], "x", args[1], args[2])
                    4 -> {
                        val v = (args[1] as? Expr.Variable)?.name
                            ?: throw MathSyntaxException("2nd argument of ∫ must be a variable like x")
                        Quadruple(args[0], v, args[2], args[3])
                    }
                    else -> throw MathSyntaxException("∫ expects (expr, var, a, b)")
                }
                val a = evalAst(aExpr, angleUnit, env).requireReal("∫ lower bound")
                val b = evalAst(bExpr, angleUnit, env).requireReal("∫ upper bound")
                val prev = env[varName]
                try {
                    val res = SpecialFunctions.integrate(a, b) { x ->
                        env[varName] = Complex(x, 0.0)
                        evalAst(body, angleUnit, env).requireReal("Integrand")
                    }
                    return Complex(res, 0.0)
                } finally {
                    if (prev != null) env[varName] = prev else env.remove(varName)
                }
            }
            "d/dx", "∂/∂x", "∂" -> {
                val (body, varName, x0Expr) = when (args.size) {
                    2 -> Triple(args[0], "x", args[1])
                    3 -> {
                        val v = (args[1] as? Expr.Variable)?.name
                            ?: throw MathSyntaxException("2nd argument of d/dx must be a variable like x")
                        Triple(args[0], v, args[2])
                    }
                    else -> throw MathSyntaxException("d/dx expects (expr, x₀) or (expr, var, x₀)")
                }
                val x0 = evalAst(x0Expr, angleUnit, env).requireReal("d/dx point")
                val prev = env[varName]
                try {
                    val res = SpecialFunctions.derivative(x0) { x ->
                        env[varName] = Complex(x, 0.0)
                        evalAst(body, angleUnit, env).requireReal("d/dx expression")
                    }
                    return Complex(res, 0.0)
                } finally {
                    if (prev != null) env[varName] = prev else env.remove(varName)
                }
            }
            "Σ", "∏" -> {
                val (body, varName, startExpr, endExpr) = when (args.size) {
                    3 -> Quadruple(args[0], "k", args[1], args[2])
                    4 -> {
                        val v = (args[1] as? Expr.Variable)?.name
                            ?: throw MathSyntaxException("2nd argument of $name must be index variable like k")
                        Quadruple(args[0], v, args[2], args[3])
                    }
                    else -> throw MathSyntaxException("$name expects (expr, k, start, end)")
                }
                val startD = evalAst(startExpr, angleUnit, env).requireReal("$name start")
                val endD = evalAst(endExpr, angleUnit, env).requireReal("$name end")
                val start = SpecialFunctions.toLongExact(startD, name)
                val end = SpecialFunctions.toLongExact(endD, name)
                if (end < start) return if (name == "Σ") Complex.ZERO else Complex.ONE
                if (end - start > 100_000L) throw MathDomainException("$name range too large (> 100,000 terms)")
                val prev = env[varName]
                try {
                    var acc = if (name == "Σ") Complex.ZERO else Complex.ONE
                    for (k in start..end) {
                        env[varName] = Complex(k.toDouble(), 0.0)
                        val term = evalAst(body, angleUnit, env)
                        acc = if (name == "Σ") acc + term else acc * term
                    }
                    return acc
                } finally {
                    if (prev != null) env[varName] = prev else env.remove(varName)
                }
            }
            "lim" -> {
                val (body, varName, targetExpr) = when (args.size) {
                    2 -> Triple(args[0], "x", args[1])
                    3 -> {
                        val v = (args[1] as? Expr.Variable)?.name
                            ?: throw MathSyntaxException("2nd argument of lim must be variable like x")
                        Triple(args[0], v, args[2])
                    }
                    else -> throw MathSyntaxException("lim expects (expr, x, a)")
                }
                val target = evalAst(targetExpr, angleUnit, env).requireReal("lim target")
                val prev = env[varName]
                try {
                    val res = SpecialFunctions.limit(target) { x ->
                        env[varName] = Complex(x, 0.0)
                        evalAst(body, angleUnit, env).requireReal("lim expression")
                    }
                    return Complex(res, 0.0)
                } finally {
                    if (prev != null) env[varName] = prev else env.remove(varName)
                }
            }
        }

        // Standard eager function calls
        val v = args.map { evalAst(it, angleUnit, env) }
        fun require1(): Complex {
            if (v.size != 1) throw MathSyntaxException("$name expects 1 argument")
            return v[0]
        }
        fun require2(): Pair<Complex, Complex> {
            if (v.size != 2) throw MathSyntaxException("$name expects 2 arguments")
            return v[0] to v[1]
        }

        return when (name) {
            "sin" -> require1().let { toRadians(it, angleUnit).sinC() }
            "cos" -> require1().let { toRadians(it, angleUnit).cosC() }
            "tan" -> require1().let { toRadians(it, angleUnit).tanC() }
            "csc" -> require1().let { Complex.ONE / toRadians(it, angleUnit).sinC() }
            "sec" -> require1().let { Complex.ONE / toRadians(it, angleUnit).cosC() }
            "cot" -> require1().let {
                val rad = toRadians(it, angleUnit)
                val s = rad.sinC()
                if (s.absVal() < 1e-14) throw MathDomainException("Cotangent undefined")
                rad.cosC() / s
            }
            "sin⁻¹", "asin", "arcsin" -> fromRadians(require1().asinC(), angleUnit)
            "cos⁻¹", "acos", "arccos" -> fromRadians(require1().acosC(), angleUnit)
            "tan⁻¹", "atan", "arctan" -> fromRadians(require1().atanC(), angleUnit)
            "csc⁻¹", "acsc" -> {
                val x = require1()
                if (x.absVal() == 0.0) throw MathDomainException("acsc(0) undefined")
                fromRadians((Complex.ONE / x).asinC(), angleUnit)
            }
            "sec⁻¹", "asec" -> {
                val x = require1()
                if (x.absVal() == 0.0) throw MathDomainException("asec(0) undefined")
                fromRadians((Complex.ONE / x).acosC(), angleUnit)
            }
            "cot⁻¹", "acot" -> {
                val x = require1()
                val rad = if (x.absVal() == 0.0) Complex(PI / 2.0, 0.0) else (Complex.ONE / x).atanC()
                fromRadians(rad, angleUnit)
            }
            "sinh" -> require1().sinhC()
            "cosh" -> require1().coshC()
            "tanh" -> require1().tanhC()
            "sinh⁻¹", "asinh", "arcsinh" -> require1().asinhC()
            "cosh⁻¹", "acosh", "arccosh" -> require1().acoshC()
            "tanh⁻¹", "atanh", "arctanh" -> require1().atanhC()
            "ln" -> require1().lnC()
            "log", "log10", "log₁₀" -> {
                if (v.size == 2) {
                    v[1].lnC() / v[0].lnC()
                } else {
                    require1().log10C()
                }
            }
            "log2", "log₂" -> require1().log2C()
            "logb", "log_b" -> {
                val (base, x) = require2()
                x.lnC() / base.lnC()
            }
            "sqrt", "√" -> require1().sqrtC()
            "cbrt", "∛" -> {
                val x = require1()
                if (x.isReal) {
                    Complex(kotlin.math.cbrt(x.re), 0.0)
                } else {
                    x.powC(Complex(1.0 / 3.0, 0.0))
                }
            }
            "root", "ⁿ√" -> {
                val (n, x) = require2()
                if (n.isReal && x.isReal && x.re < 0.0) {
                    val ni = SpecialFunctions.toLongExact(n.re, "ⁿ√")
                    if (ni % 2L != 0L && ni != 0L) {
                        return Complex(-kotlin.math.abs(x.re).pow(1.0 / ni), 0.0)
                    }
                }
                if (n == Complex.ZERO) throw MathDomainException("0th root is undefined")
                x.powC(Complex.ONE / n)
            }
            "Γ", "gamma" -> SpecialFunctions.gamma(require1())
            "ζ", "zeta" -> {
                val s = require1().requireReal("ζ(s)")
                Complex(SpecialFunctions.zeta(s), 0.0)
            }
            "erf" -> {
                val x = require1().requireReal("erf(x)")
                Complex(SpecialFunctions.erf(x), 0.0)
            }
            "nCr", "C" -> {
                val (n, r) = require2()
                val nL = SpecialFunctions.toLongExact(n.requireReal("nCr"), "nCr")
                val rL = SpecialFunctions.toLongExact(r.requireReal("nCr"), "nCr")
                Complex(SpecialFunctions.nCr(nL, rL), 0.0)
            }
            "nPr", "P" -> {
                val (n, r) = require2()
                val nL = SpecialFunctions.toLongExact(n.requireReal("nPr"), "nPr")
                val rL = SpecialFunctions.toLongExact(r.requireReal("nPr"), "nPr")
                Complex(SpecialFunctions.nPr(nL, rL), 0.0)
            }
            "gcd" -> {
                val (a, b) = require2()
                val aL = SpecialFunctions.toLongExact(a.requireReal("gcd"), "gcd")
                val bL = SpecialFunctions.toLongExact(b.requireReal("gcd"), "gcd")
                Complex(SpecialFunctions.gcd(aL, bL).toDouble(), 0.0)
            }
            "lcm" -> {
                val (a, b) = require2()
                val aL = SpecialFunctions.toLongExact(a.requireReal("lcm"), "lcm")
                val bL = SpecialFunctions.toLongExact(b.requireReal("lcm"), "lcm")
                Complex(SpecialFunctions.lcm(aL, bL).toDouble(), 0.0)
            }
            "abs" -> Complex(require1().absVal(), 0.0)
            "floor" -> Complex(floor(require1().requireReal("floor")), 0.0)
            "ceil" -> Complex(ceil(require1().requireReal("ceil")), 0.0)
            "round" -> Complex(round(require1().requireReal("round")), 0.0)
            "sgn" -> Complex(sign(require1().requireReal("sgn")), 0.0)
            "Re", "re" -> Complex(require1().re, 0.0)
            "Im", "im" -> Complex(require1().im, 0.0)
            "arg" -> Complex(require1().arg(), 0.0)
            "conj" -> require1().conj()
            else -> throw MathSyntaxException("Unknown function '$name'")
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

private fun Double.pow(exp: Double): Double = java.lang.Math.pow(this, exp)
