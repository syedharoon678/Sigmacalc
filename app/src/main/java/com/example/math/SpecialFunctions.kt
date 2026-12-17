package com.example.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

object SpecialFunctions {
    private val LANCZOS_COEFFS = doubleArrayOf(
        0.99999999999980993,
        676.5203681218851,
        -1259.1392167224028,
        771.32342877765313,
        -176.61502916214059,
        12.507343278686905,
        -0.13857109526572012,
        9.9843695780195716e-6,
        1.5056327351493116e-7
    )

    /**
     * Lanczos approximation for Gamma(z) supporting both real and complex arguments.
     */
    fun gamma(z: Complex): Complex {
        if (z.isReal) {
            val x = z.re
            if (x <= 0.0 && abs(x - round(x)) < 1e-11) {
                throw MathDomainException("Γ(n) has a pole at non-positive integers")
            }
            // Exact integer factorials up to 20
            if (x > 0.0 && abs(x - round(x)) < 1e-11 && x <= 21.0) {
                var prod = 1.0
                for (i in 2 until round(x).toInt()) {
                    prod *= i.toDouble()
                }
                return Complex(prod, 0.0)
            }
        }
        return if (z.re < 0.5) {
            // Reflection formula: Gamma(z) * Gamma(1 - z) = pi / sin(pi * z)
            val pi = Complex(PI, 0.0)
            pi / ((pi * z).sinC() * gamma(Complex.ONE - z))
        } else {
            val zShifted = z - Complex.ONE
            var x = Complex(LANCZOS_COEFFS[0], 0.0)
            for (i in 1 until LANCZOS_COEFFS.size) {
                x += Complex(LANCZOS_COEFFS[i], 0.0) / (zShifted + Complex(i.toDouble(), 0.0))
            }
            val t = zShifted + Complex(7.5, 0.0)
            val sqrt2Pi = Complex(sqrt(2.0 * PI), 0.0)
            val result = sqrt2Pi * t.powC(zShifted + Complex(0.5, 0.0)) * (-t).expC() * x
            if (z.isReal) Complex(result.re, 0.0) else result
        }
    }

    fun factorial(x: Complex): Complex {
        if (x.isReal) {
            val n = x.re
            if (n < 0.0 && abs(n - round(n)) < 1e-11) {
                throw MathDomainException("Factorial undefined for negative integers")
            }
            if (n > 170.0) throw MathDomainException("Factorial overflow (> 170!)")
            if (n >= 0.0 && abs(n - round(n)) < 1e-11) {
                var res = 1.0
                for (i in 2..round(n).toInt()) {
                    res *= i.toDouble()
                }
                return Complex(res, 0.0)
            }
        }
        return gamma(x + Complex.ONE)
    }

    /**
     * Gauss error function erf(x) for real x using Abramowitz & Stegun 7.1.26 (error < 1.5e-7,
     * upgraded with Maclaurin series for |x| < 2.2 for ~1e-14 precision).
     */
    fun erf(x: Double): Double {
        if (x.isNaN()) return Double.NaN
        if (x.isInfinite()) return if (x > 0) 1.0 else -1.0
        val sign = if (x < 0) -1.0 else 1.0
        val ax = abs(x)
        if (ax < 2.2) {
            // High-precision Maclaurin series
            var term = ax
            var sum = term
            val x2 = ax * ax
            for (n in 1..60) {
                term *= -x2 / n
                val add = term / (2 * n + 1)
                sum += add
                if (abs(add) < 1e-16 * abs(sum)) break
            }
            return sign * (2.0 / sqrt(PI)) * sum
        }
        // Continued fraction / asymptotic expansion for erfc(ax)
        val p = 0.3275911
        val a1 = 0.254829592
        val a2 = -0.284496736
        val a3 = 1.421413741
        val a4 = -1.453152027
        val a5 = 1.061405429
        val t = 1.0 / (1.0 + p * ax)
        val poly = (((((a5 * t + a4) * t) + a3) * t + a2) * t + a1) * t
        val y = 1.0 - poly * exp(-ax * ax)
        return sign * y
    }

    /**
     * Riemann Zeta function ζ(s) via Borwein's alternating eta-acceleration algorithm
     * and reflection formula for s < 0.
     */
    fun zeta(s: Double): Double {
        if (abs(s - 1.0) < 1e-11) throw MathDomainException("ζ(1) diverges (pole)")
        if (s == 0.0) return -0.5
        if (s < 0.0) {
            // Reflection formula: ζ(s) = 2^s * π^(s-1) * sin(πs/2) * Γ(1-s) * ζ(1-s)
            if (abs(s - round(s)) < 1e-11 && (round(s).toLong() % 2L == 0L)) {
                return 0.0 // Trivial zeros at negative even integers
            }
            val factor = 2.0.pow(s) * PI.pow(s - 1.0) * sin(PI * s / 2.0) *
                gamma(Complex(1.0 - s, 0.0)).re * zeta(1.0 - s)
            return factor
        }
        // Borwein's algorithm (n = 18) for Re(s) >= 0, s != 1
        val n = 18
        val dk = DoubleArray(n + 1)
        for (k in 0..n) {
            var sum = 0.0
            for (j in 0..k) {
                sum += factorialDouble(n + j - 1) * 4.0.pow(j.toDouble()) /
                    (factorialDouble(n - j) * factorialDouble(2 * j))
            }
            dk[k] = n * sum
        }
        val dn = dk[n]
        var etaSum = 0.0
        for (k in 0 until n) {
            val sign = if (k % 2 == 0) 1.0 else -1.0
            etaSum += sign * (dk[k] - dn) / (k + 1.0).pow(s)
        }
        val eta = -etaSum / dn
        val denom = 1.0 - 2.0.pow(1.0 - s)
        return eta / denom
    }

    private fun factorialDouble(n: Int): Double {
        if (n <= 1) return 1.0
        var r = 1.0
        for (i in 2..n) r *= i.toDouble()
        return r
    }

    private fun binomialDouble(n: Int, k: Int): Double {
        if (k < 0 || k > n) return 0.0
        return factorialDouble(n) / (factorialDouble(k) * factorialDouble(n - k))
    }

    fun nCr(n: Long, r: Long): Double {
        if (n < 0 || r < 0 || r > n) throw MathDomainException("nCr requires 0 ≤ r ≤ n")
        val k = minOf(r, n - r)
        var res = 1.0
        for (i in 1L..k) {
            res = res * (n - k + i) / i
        }
        return round(res)
    }

    fun nPr(n: Long, r: Long): Double {
        if (n < 0 || r < 0 || r > n) throw MathDomainException("nPr requires 0 ≤ r ≤ n")
        var res = 1.0
        for (i in 0L until r) {
            res *= (n - i).toDouble()
        }
        return res
    }

    fun gcd(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    fun lcm(a: Long, b: Long): Long {
        if (a == 0L || b == 0L) return 0L
        return abs(a / gcd(a, b) * b)
    }

    fun toLongExact(value: Double, name: String): Long {
        val r = round(value)
        if (abs(value - r) > 1e-9 || abs(r) > 1e15) {
            throw MathDomainException("$name requires integer arguments")
        }
        return r.toLong()
    }

    /**
     * 8-point Gauss-Legendre quadrature nodes and weights on [-1, 1]
     */
    private val GL8_NODES = doubleArrayOf(
        -0.9602898564975363, -0.7966664774136267, -0.5255324099163290, -0.1834346424956498,
        0.1834346424956498, 0.5255324099163290, 0.7966664774136267, 0.9602898564975363
    )
    private val GL8_WEIGHTS = doubleArrayOf(
        0.1012285362903763, 0.2223810344533745, 0.3137066458778873, 0.3626837833783620,
        0.3626837833783620, 0.3137066458778873, 0.2223810344533745, 0.1012285362903763
    )

    fun integrate(a: Double, b: Double, f: (Double) -> Double): Double {
        if (a.isNaN() || b.isNaN() || a.isInfinite() || b.isInfinite()) {
            throw MathDomainException("Integral bounds must be finite")
        }
        if (a == b) return 0.0
        val panels = 64
        val step = (b - a) / panels
        var total = 0.0
        for (p in 0 until panels) {
            val left = a + p * step
            val right = left + step
            val mid = 0.5 * (left + right)
            val half = 0.5 * (right - left)
            var panelSum = 0.0
            for (j in GL8_NODES.indices) {
                panelSum += GL8_WEIGHTS[j] * f(mid + half * GL8_NODES[j])
            }
            total += half * panelSum
        }
        return total
    }

    /**
     * 5-point stencil numerical derivative d/dx at x0
     */
    fun derivative(x0: Double, f: (Double) -> Double): Double {
        val h = 1e-4 * maxOf(1.0, abs(x0))
        val f1 = f(x0 - 2.0 * h)
        val f2 = f(x0 - h)
        val f3 = f(x0 + h)
        val f4 = f(x0 + 2.0 * h)
        return (f1 - 8.0 * f2 + 8.0 * f3 - f4) / (12.0 * h)
    }

    /**
     * Numerical limit as var -> target (supports finite targets and ±∞)
     */
    fun limit(target: Double, f: (Double) -> Double): Double {
        if (target.isInfinite()) {
            val sign = if (target > 0) 1.0 else -1.0
            val v1 = f(sign * 1e6)
            val v2 = f(sign * 1e8)
            if (v1.isNaN() || v2.isNaN()) throw MathDomainException("Limit does not exist")
            if (abs(v2) > 1e12 && abs(v2) > abs(v1) * 10.0) {
                return if (v2 > 0) Double.POSITIVE_INFINITY else Double.NEGATIVE_INFINITY
            }
            return v2
        }
        val h1 = 1e-6 * maxOf(1.0, abs(target))
        val h2 = 1e-8 * maxOf(1.0, abs(target))
        val left1 = runCatching { f(target - h1) }.getOrNull()
        val right1 = runCatching { f(target + h1) }.getOrNull()
        val left2 = runCatching { f(target - h2) }.getOrNull()
        val right2 = runCatching { f(target + h2) }.getOrNull()

        if (left2 != null && right2 != null && left2.isFinite() && right2.isFinite()) {
            if (abs(left2 - right2) < 1e-3 * maxOf(1.0, abs(left2))) {
                return 0.5 * (left2 + right2)
            }
            throw MathDomainException("Left and right limits disagree")
        }
        if (left1 != null && left2 != null && left2.isFinite()) return left2
        if (right1 != null && right2 != null && right2.isFinite()) return right2
        throw MathDomainException("Limit does not converge")
    }
}
