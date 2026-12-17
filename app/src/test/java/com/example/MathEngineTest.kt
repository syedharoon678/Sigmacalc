package com.example

import com.example.math.AngleUnit
import com.example.math.EvalResult
import com.example.math.MathEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineTest {

    private fun evalDouble(expr: String, angle: AngleUnit = AngleUnit.RAD): Double {
        val res = MathEngine.evaluate(expr, angleUnit = angle)
        assertTrue("Expected success for '$expr' but got $res", res is EvalResult.Success)
        val success = res as EvalResult.Success
        assertTrue("Expected real number for '$expr' but got ${success.value}", success.value.isReal)
        return success.value.re
    }

    private fun evalText(expr: String, angle: AngleUnit = AngleUnit.DEG): String {
        val res = MathEngine.evaluate(expr, angleUnit = angle)
        assertTrue("Expected success for '$expr' but got $res", res is EvalResult.Success)
        return (res as EvalResult.Success).formatted
    }

    @Test
    fun `basic arithmetic and implicit multiplication`() {
        assertEquals(14.0, evalDouble("2(3+4)"), 1e-10)
        assertEquals(26.0, evalDouble("2+3×4^2÷2"), 1e-10)
        assertEquals(2.0, evalDouble("17 mod 5"), 1e-10)
        assertEquals(0.5, evalDouble("50%"), 1e-10)
        assertEquals(81.0, evalDouble("9²"), 1e-10)
        assertEquals(0.25, evalDouble("4⁻¹"), 1e-10)
    }

    @Test
    fun `trigonometry respects angle units`() {
        assertEquals(0.5, evalDouble("sin(30)", AngleUnit.DEG), 1e-10)
        assertEquals(0.5, evalDouble("sin(π÷6)", AngleUnit.RAD), 1e-10)
        assertEquals(1.0, evalDouble("sin(100)", AngleUnit.GRAD), 1e-10)
        assertEquals(30.0, evalDouble("sin⁻¹(0.5)", AngleUnit.DEG), 1e-10)
        assertEquals(2.0, evalDouble("csc(30)", AngleUnit.DEG), 1e-10)
    }

    @Test
    fun `roots and logarithms`() {
        assertEquals(12.0, evalDouble("√144"), 1e-10)
        assertEquals(3.0, evalDouble("∛(27)"), 1e-10)
        assertEquals(2.0, evalDouble("ⁿ√(4, 16)"), 1e-10)
        assertEquals(3.0, evalDouble("ln(e^3)"), 1e-10)
        assertEquals(3.0, evalDouble("log₁₀(1000)"), 1e-10)
        assertEquals(6.0, evalDouble("log₂(64)"), 1e-10)
        assertEquals(4.0, evalDouble("log_b(3, 81)"), 1e-10)
    }

    @Test
    fun `calculus definite integral derivative summation product and limit`() {
        assertEquals(9.0, evalDouble("∫(x^2, x, 0, 3)"), 1e-9)
        assertEquals(2.0, evalDouble("∫(sin(x), x, 0, π)", AngleUnit.RAD), 1e-9)
        assertEquals(12.0, evalDouble("d/dx(x^3, x, 2)"), 1e-7)
        assertEquals(55.0, evalDouble("Σ(k^2, k, 1, 5)"), 1e-10)
        assertEquals(120.0, evalDouble("∏(k, k, 1, 5)"), 1e-10)
        assertEquals(1.0, evalDouble("lim(sin(x)/x, x, 0)", AngleUnit.RAD), 1e-5)
        assertEquals(0.0, evalDouble("lim(1/x, x, ∞)"), 1e-5)
    }

    @Test
    fun `special functions gamma zeta erf combinatorics and floor ceil`() {
        assertEquals(24.0, evalDouble("Γ(5)"), 1e-10)
        assertEquals(sqrt(PI), evalDouble("Γ(0.5)"), 1e-10)
        assertEquals(PI * PI / 6.0, evalDouble("ζ(2)"), 1e-9)
        assertEquals(0.8427007929, evalDouble("erf(1)"), 1e-6)
        assertEquals(120.0, evalDouble("nCr(10, 3)"), 1e-10)
        assertEquals(720.0, evalDouble("nPr(10, 3)"), 1e-10)
        assertEquals(3.0, evalDouble("⌊3.9⌋"), 1e-10)
        assertEquals(-2.0, evalDouble("⌈−2.3⌉"), 1e-10)
        assertEquals(6.0, evalDouble("gcd(48, 18)"), 1e-10)
        assertEquals(36.0, evalDouble("lcm(12, 18)"), 1e-10)
    }

    @Test
    fun `complex arithmetic and euler identity`() {
        assertEquals("i", evalText("√(−1)"))
        assertEquals("0", evalText("e^(i×π) + 1"))
        assertEquals("5", evalText("abs(3 + 4i)"))
        assertEquals("3 − 4i", evalText("conj(3 + 4i)"))
        assertTrue(abs(evalDouble("Re(7+9i)") - 7.0) < 1e-10)
    }
}
