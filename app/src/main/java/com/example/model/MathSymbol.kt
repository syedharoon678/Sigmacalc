package com.example.model

enum class SymbolCategory(val title: String) {
    CALCULUS("Calculus & Series"),
    SPECIAL("Special & Discrete"),
    TRIG("Trig & Hyperbolic"),
    CONSTANTS("Constants & Complex"),
    POWERS("Roots & Logarithms")
}

data class TemplateField(
    val label: String,
    val placeholder: String,
    val defaultValue: String
)

data class SymbolTemplate(
    val title: String,
    val notationPreview: String,
    val fields: List<TemplateField>,
    val buildExpression: (List<String>) -> String
)

data class MathSymbol(
    val id: String,
    val glyph: String,
    val name: String,
    val syntaxHint: String,
    val example: String,
    val category: SymbolCategory,
    val insertText: String,
    val cursorBackOffset: Int = 0,
    val template: SymbolTemplate? = null
)

object SymbolCatalog {

    val allSymbols: List<MathSymbol> = listOf(
        // --- CALCULUS & SERIES ---
        MathSymbol(
            id = "integral",
            glyph = "∫",
            name = "Definite Integral",
            syntaxHint = "∫(f(x), x, a, b)",
            example = "∫(x^2, x, 0, 3) = 9",
            category = SymbolCategory.CALCULUS,
            insertText = "∫(",
            template = SymbolTemplate(
                title = "Definite Integral  ∫ f(x) dx",
                notationPreview = "∫[a → b] f(var) d(var)",
                fields = listOf(
                    TemplateField("Integrand f(x)", "e.g. x^2 + sin(x)", "x^2"),
                    TemplateField("Variable", "x", "x"),
                    TemplateField("Lower bound (a)", "0", "0"),
                    TemplateField("Upper bound (b)", "3", "3")
                ),
                buildExpression = { args ->
                    "∫(${args[0]}, ${args[1]}, ${args[2]}, ${args[3]})"
                }
            )
        ),
        MathSymbol(
            id = "derivative",
            glyph = "d/dx",
            name = "Derivative",
            syntaxHint = "d/dx(f(x), x₀)",
            example = "d/dx(x^3, 2) = 12",
            category = SymbolCategory.CALCULUS,
            insertText = "d/dx(",
            template = SymbolTemplate(
                title = "Numerical Derivative  d/dx",
                notationPreview = "d/d(var) [f(var)] at var = x₀",
                fields = listOf(
                    TemplateField("Expression f(x)", "e.g. sin(x) * x^2", "x^3"),
                    TemplateField("Variable", "x", "x"),
                    TemplateField("Evaluate at x₀", "2", "2")
                ),
                buildExpression = { args ->
                    "d/dx(${args[0]}, ${args[1]}, ${args[2]})"
                }
            )
        ),
        MathSymbol(
            id = "summation",
            glyph = "Σ",
            name = "Summation",
            syntaxHint = "Σ(f(k), k, a, b)",
            example = "Σ(k^2, k, 1, 5) = 55",
            category = SymbolCategory.CALCULUS,
            insertText = "Σ(",
            template = SymbolTemplate(
                title = "Summation Series  Σ",
                notationPreview = "Σ[k = a → b] f(k)",
                fields = listOf(
                    TemplateField("Term f(k)", "e.g. 1/k^2", "k"),
                    TemplateField("Index variable", "k", "k"),
                    TemplateField("Start (a)", "1", "1"),
                    TemplateField("End (b)", "10", "10")
                ),
                buildExpression = { args ->
                    "Σ(${args[0]}, ${args[1]}, ${args[2]}, ${args[3]})"
                }
            )
        ),
        MathSymbol(
            id = "product",
            glyph = "∏",
            name = "Product Series",
            syntaxHint = "∏(f(k), k, a, b)",
            example = "∏(k, k, 1, 5) = 120",
            category = SymbolCategory.CALCULUS,
            insertText = "∏(",
            template = SymbolTemplate(
                title = "Product Series  ∏",
                notationPreview = "∏[k = a → b] f(k)",
                fields = listOf(
                    TemplateField("Factor f(k)", "e.g. k", "k"),
                    TemplateField("Index variable", "k", "k"),
                    TemplateField("Start (a)", "1", "1"),
                    TemplateField("End (b)", "5", "5")
                ),
                buildExpression = { args ->
                    "∏(${args[0]}, ${args[1]}, ${args[2]}, ${args[3]})"
                }
            )
        ),
        MathSymbol(
            id = "limit",
            glyph = "lim",
            name = "Limit",
            syntaxHint = "lim(f(x), x, a)",
            example = "lim(sin(x)/x, x, 0) = 1",
            category = SymbolCategory.CALCULUS,
            insertText = "lim(",
            template = SymbolTemplate(
                title = "Numerical Limit  lim",
                notationPreview = "lim[var → a] f(var)",
                fields = listOf(
                    TemplateField("Expression f(x)", "e.g. (1 + 1/x)^x", "sin(x)/x"),
                    TemplateField("Variable", "x", "x"),
                    TemplateField("Approaches (a or ∞)", "0", "0")
                ),
                buildExpression = { args ->
                    "lim(${args[0]}, ${args[1]}, ${args[2]})"
                }
            )
        ),
        MathSymbol(
            id = "infinity",
            glyph = "∞",
            name = "Infinity",
            syntaxHint = "∞",
            example = "lim(1/x, x, ∞) = 0",
            category = SymbolCategory.CALCULUS,
            insertText = "∞"
        ),

        // --- SPECIAL & DISCRETE ---
        MathSymbol(
            id = "gamma_func",
            glyph = "Γ",
            name = "Gamma Function",
            syntaxHint = "Γ(x)",
            example = "Γ(5) = 24, Γ(0.5) = √π",
            category = SymbolCategory.SPECIAL,
            insertText = "Γ("
        ),
        MathSymbol(
            id = "zeta_func",
            glyph = "ζ",
            name = "Riemann Zeta",
            syntaxHint = "ζ(s)",
            example = "ζ(2) = π²/6 ≈ 1.64493",
            category = SymbolCategory.SPECIAL,
            insertText = "ζ("
        ),
        MathSymbol(
            id = "erf_func",
            glyph = "erf",
            name = "Gauss Error Func",
            syntaxHint = "erf(x)",
            example = "erf(1) ≈ 0.84270",
            category = SymbolCategory.SPECIAL,
            insertText = "erf("
        ),
        MathSymbol(
            id = "ncr",
            glyph = "nCr",
            name = "Combinations",
            syntaxHint = "nCr(n, r)",
            example = "nCr(10, 3) = 120",
            category = SymbolCategory.SPECIAL,
            insertText = "nCr(",
            template = SymbolTemplate(
                title = "Combinations  nCr",
                notationPreview = "C(n, r) = n! / (r!(n−r)!)",
                fields = listOf(
                    TemplateField("Total items (n)", "10", "10"),
                    TemplateField("Chosen items (r)", "3", "3")
                ),
                buildExpression = { args -> "nCr(${args[0]}, ${args[1]})" }
            )
        ),
        MathSymbol(
            id = "npr",
            glyph = "nPr",
            name = "Permutations",
            syntaxHint = "nPr(n, r)",
            example = "nPr(10, 3) = 720",
            category = SymbolCategory.SPECIAL,
            insertText = "nPr(",
            template = SymbolTemplate(
                title = "Permutations  nPr",
                notationPreview = "P(n, r) = n! / (n−r)!",
                fields = listOf(
                    TemplateField("Total items (n)", "10", "10"),
                    TemplateField("Ordered items (r)", "3", "3")
                ),
                buildExpression = { args -> "nPr(${args[0]}, ${args[1]})" }
            )
        ),
        MathSymbol(
            id = "factorial",
            glyph = "x!",
            name = "Factorial",
            syntaxHint = "n!",
            example = "6! = 720",
            category = SymbolCategory.SPECIAL,
            insertText = "!"
        ),
        MathSymbol(
            id = "floor",
            glyph = "⌊x⌋",
            name = "Floor",
            syntaxHint = "⌊x⌋",
            example = "⌊3.9⌋ = 3",
            category = SymbolCategory.SPECIAL,
            insertText = "⌊⌋",
            cursorBackOffset = 1
        ),
        MathSymbol(
            id = "ceil",
            glyph = "⌈x⌉",
            name = "Ceiling",
            syntaxHint = "⌈x⌉",
            example = "⌈3.1⌉ = 4",
            category = SymbolCategory.SPECIAL,
            insertText = "⌈⌉",
            cursorBackOffset = 1
        ),
        MathSymbol(
            id = "abs",
            glyph = "|x|",
            name = "Absolute Value",
            syntaxHint = "abs(x)",
            example = "abs(3+4i) = 5",
            category = SymbolCategory.SPECIAL,
            insertText = "abs("
        ),
        MathSymbol(
            id = "gcd",
            glyph = "gcd",
            name = "Greatest Common Divisor",
            syntaxHint = "gcd(a, b)",
            example = "gcd(48, 18) = 6",
            category = SymbolCategory.SPECIAL,
            insertText = "gcd("
        ),
        MathSymbol(
            id = "lcm",
            glyph = "lcm",
            name = "Least Common Multiple",
            syntaxHint = "lcm(a, b)",
            example = "lcm(12, 18) = 36",
            category = SymbolCategory.SPECIAL,
            insertText = "lcm("
        ),
        MathSymbol(
            id = "mod",
            glyph = "mod",
            name = "Modulo",
            syntaxHint = "a mod b",
            example = "17 mod 5 = 2",
            category = SymbolCategory.SPECIAL,
            insertText = " mod "
        ),

        // --- TRIG & HYPERBOLIC ---
        MathSymbol("sin", "sin", "Sine", "sin(x)", "sin(30) = 0.5", SymbolCategory.TRIG, "sin("),
        MathSymbol("cos", "cos", "Cosine", "cos(x)", "cos(60) = 0.5", SymbolCategory.TRIG, "cos("),
        MathSymbol("tan", "tan", "Tangent", "tan(x)", "tan(45) = 1", SymbolCategory.TRIG, "tan("),
        MathSymbol("csc", "csc", "Cosecant", "csc(x)", "csc(30) = 2", SymbolCategory.TRIG, "csc("),
        MathSymbol("sec", "sec", "Secant", "sec(x)", "sec(60) = 2", SymbolCategory.TRIG, "sec("),
        MathSymbol("cot", "cot", "Cotangent", "cot(x)", "cot(45) = 1", SymbolCategory.TRIG, "cot("),
        MathSymbol("asin", "sin⁻¹", "Arcsine", "sin⁻¹(x)", "sin⁻¹(0.5) = 30°", SymbolCategory.TRIG, "sin⁻¹("),
        MathSymbol("acos", "cos⁻¹", "Arccosine", "cos⁻¹(x)", "cos⁻¹(0.5) = 60°", SymbolCategory.TRIG, "cos⁻¹("),
        MathSymbol("atan", "tan⁻¹", "Arctangent", "tan⁻¹(x)", "tan⁻¹(1) = 45°", SymbolCategory.TRIG, "tan⁻¹("),
        MathSymbol("sinh", "sinh", "Hyperbolic Sine", "sinh(x)", "sinh(1) ≈ 1.1752", SymbolCategory.TRIG, "sinh("),
        MathSymbol("cosh", "cosh", "Hyperbolic Cosine", "cosh(x)", "cosh(0) = 1", SymbolCategory.TRIG, "cosh("),
        MathSymbol("tanh", "tanh", "Hyperbolic Tangent", "tanh(x)", "tanh(1) ≈ 0.7616", SymbolCategory.TRIG, "tanh("),
        MathSymbol("asinh", "sinh⁻¹", "Inverse Hyperbolic Sine", "sinh⁻¹(x)", "sinh⁻¹(1) ≈ 0.8814", SymbolCategory.TRIG, "sinh⁻¹("),
        MathSymbol("acosh", "cosh⁻¹", "Inverse Hyperbolic Cosine", "cosh⁻¹(x)", "cosh⁻¹(2) ≈ 1.317", SymbolCategory.TRIG, "cosh⁻¹("),
        MathSymbol("atanh", "tanh⁻¹", "Inverse Hyperbolic Tangent", "tanh⁻¹(x)", "tanh⁻¹(0.5) ≈ 0.5493", SymbolCategory.TRIG, "tanh⁻¹("),

        // --- CONSTANTS & COMPLEX ---
        MathSymbol("pi", "π", "Pi", "π ≈ 3.14159265", "sin(π) = 0", SymbolCategory.CONSTANTS, "π"),
        MathSymbol("euler_e", "e", "Euler's Number", "e ≈ 2.71828182", "ln(e) = 1", SymbolCategory.CONSTANTS, "e"),
        MathSymbol("tau", "τ", "Tau (2π)", "τ ≈ 6.28318530", "τ/2 = π", SymbolCategory.CONSTANTS, "τ"),
        MathSymbol("phi", "φ", "Golden Ratio", "φ = (1+√5)/2", "φ² − φ = 1", SymbolCategory.CONSTANTS, "φ"),
        MathSymbol("euler_gamma", "γ", "Euler–Mascheroni", "γ ≈ 0.57721566", "γ constant", SymbolCategory.CONSTANTS, "γ"),
        MathSymbol("imag_i", "i", "Imaginary Unit", "i = √(−1)", "e^(i×π)+1 = 0", SymbolCategory.CONSTANTS, "i"),
        MathSymbol("re_part", "Re", "Real Part", "Re(z)", "Re(3+4i) = 3", SymbolCategory.CONSTANTS, "Re("),
        MathSymbol("im_part", "Im", "Imaginary Part", "Im(z)", "Im(3+4i) = 4", SymbolCategory.CONSTANTS, "Im("),
        MathSymbol("arg_z", "arg", "Complex Argument", "arg(z) rad", "arg(1+i) = π/4", SymbolCategory.CONSTANTS, "arg("),
        MathSymbol("conj_z", "conj", "Complex Conjugate", "conj(z)", "conj(3+4i) = 3−4i", SymbolCategory.CONSTANTS, "conj("),

        // --- ROOTS & LOGARITHMS ---
        MathSymbol("sqrt", "√", "Square Root", "√(x)", "√(144) = 12", SymbolCategory.POWERS, "√("),
        MathSymbol("cbrt", "∛", "Cube Root", "∛(x)", "∛(27) = 3", SymbolCategory.POWERS, "∛("),
        MathSymbol(
            id = "nroot",
            glyph = "ⁿ√",
            name = "nth Root",
            syntaxHint = "ⁿ√(n, x)",
            example = "ⁿ√(4, 16) = 2",
            category = SymbolCategory.POWERS,
            insertText = "ⁿ√(",
            template = SymbolTemplate(
                title = "nth Root  ⁿ√x",
                notationPreview = "ⁿ√x = x^(1/n)",
                fields = listOf(
                    TemplateField("Root degree (n)", "4", "4"),
                    TemplateField("Radicand (x)", "16", "16")
                ),
                buildExpression = { args -> "ⁿ√(${args[0]}, ${args[1]})" }
            )
        ),
        MathSymbol("sq", "x²", "Square", "x²", "9² = 81", SymbolCategory.POWERS, "²"),
        MathSymbol("cube", "x³", "Cube", "x³", "3³ = 27", SymbolCategory.POWERS, "³"),
        MathSymbol("recip", "x⁻¹", "Reciprocal", "x⁻¹", "4⁻¹ = 0.25", SymbolCategory.POWERS, "⁻¹"),
        MathSymbol("ln", "ln", "Natural Log", "ln(x)", "ln(e^3) = 3", SymbolCategory.POWERS, "ln("),
        MathSymbol("log10", "log₁₀", "Common Log", "log₁₀(x)", "log₁₀(1000) = 3", SymbolCategory.POWERS, "log₁₀("),
        MathSymbol("log2", "log₂", "Binary Log", "log₂(x)", "log₂(64) = 6", SymbolCategory.POWERS, "log₂("),
        MathSymbol(
            id = "logb",
            glyph = "log_b",
            name = "Base-b Log",
            syntaxHint = "log_b(b, x)",
            example = "log_b(3, 81) = 4",
            category = SymbolCategory.POWERS,
            insertText = "log_b(",
            template = SymbolTemplate(
                title = "Arbitrary Base Logarithm",
                notationPreview = "log_b(x)",
                fields = listOf(
                    TemplateField("Base (b)", "3", "3"),
                    TemplateField("Value (x)", "81", "81")
                ),
                buildExpression = { args -> "log_b(${args[0]}, ${args[1]})" }
            )
        ),
        MathSymbol("exp_e", "eˣ", "Natural Exp", "e^(x)", "e^(ln(5)) = 5", SymbolCategory.POWERS, "e^("),
        MathSymbol("exp_10", "10ˣ", "Power of 10", "10^(x)", "10^(3) = 1000", SymbolCategory.POWERS, "10^("),
        MathSymbol("exp_2", "2ˣ", "Power of 2", "2^(x)", "2^(10) = 1024", SymbolCategory.POWERS, "2^(")
    )

    val quickStripSymbols: List<MathSymbol> by lazy {
        val ids = listOf(
            "integral", "derivative", "summation", "product", "limit",
            "gamma_func", "zeta_func", "erf_func", "ncr", "npr",
            "floor", "ceil", "abs", "log10", "log2", "cbrt", "nroot",
            "tau", "phi", "euler_gamma", "infinity"
        )
        ids.mapNotNull { id -> allSymbols.find { it.id == id } }
    }
}
