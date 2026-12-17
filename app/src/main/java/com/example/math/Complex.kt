package com.example.math

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.atanh
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

data class Complex(val re: Double, val im: Double = 0.0) {
    val isReal: Boolean get() = abs(im) < 1e-11
    val isFinite: Boolean get() = re.isFinite() && im.isFinite()

    operator fun plus(other: Complex): Complex = Complex(re + other.re, im + other.im)
    operator fun minus(other: Complex): Complex = Complex(re - other.re, im - other.im)
    operator fun unaryMinus(): Complex = Complex(-re, -im)

    operator fun times(other: Complex): Complex = Complex(
        re * other.re - im * other.im,
        re * other.im + im * other.re
    )

    operator fun div(other: Complex): Complex {
        val denom = other.re * other.re + other.im * other.im
        if (denom == 0.0) throw MathDomainException("Division by zero")
        return Complex(
            (re * other.re + im * other.im) / denom,
            (im * other.re - re * other.im) / denom
        )
    }

    fun absVal(): Double = hypot(re, im)
    fun arg(): Double = atan2(im, re)
    fun conj(): Complex = Complex(re, -im)

    fun sqrtC(): Complex {
        if (isReal && re >= 0.0) return Complex(sqrt(re), 0.0)
        val r = absVal()
        val realPart = sqrt((r + re) / 2.0)
        val imagPart = sqrt((r - re) / 2.0) * if (im >= 0.0) 1.0 else -1.0
        return Complex(realPart, imagPart)
    }

    fun expC(): Complex {
        val expRe = exp(re)
        return Complex(expRe * cos(im), expRe * sin(im))
    }

    fun lnC(): Complex {
        val r = absVal()
        if (r == 0.0) throw MathDomainException("Logarithm of zero is undefined")
        return Complex(ln(r), arg())
    }

    fun log10C(): Complex = lnC() / Complex(ln(10.0), 0.0)
    fun log2C(): Complex = lnC() / Complex(ln(2.0), 0.0)

    fun powC(exponent: Complex): Complex {
        if (re == 0.0 && im == 0.0) {
            if (!exponent.isReal) throw MathDomainException("0 raised to complex power is undefined")
            return when {
                exponent.re > 0.0 -> ZERO
                exponent.re == 0.0 -> ONE
                else -> throw MathDomainException("0 raised to negative power is undefined")
            }
        }
        if (isReal && exponent.isReal) {
            val b = re
            val e = exponent.re
            if (b > 0.0) return Complex(b.pow(e), 0.0)
            // Integer exponent for negative base
            val rounded = round(e)
            if (abs(e - rounded) < 1e-11) {
                return Complex(b.pow(rounded), 0.0)
            }
        }
        return (exponent * lnC()).expC()
    }

    fun sinC(): Complex = Complex(sin(re) * cosh(im), cos(re) * sinh(im))
    fun cosC(): Complex = Complex(cos(re) * cosh(im), -sin(re) * sinh(im))
    fun tanC(): Complex {
        val c = cosC()
        if (c.absVal() < 1e-14) throw MathDomainException("Tangent undefined (asymptote)")
        return sinC() / c
    }

    fun sinhC(): Complex = Complex(sinh(re) * cos(im), cosh(re) * sin(im))
    fun coshC(): Complex = Complex(cosh(re) * cos(im), sinh(re) * sin(im))
    fun tanhC(): Complex {
        val c = coshC()
        if (c.absVal() < 1e-14) throw MathDomainException("Hyperbolic tangent undefined")
        return sinhC() / c
    }

    fun asinC(): Complex {
        if (isReal && re in -1.0..1.0) return Complex(asin(re), 0.0)
        // -i * ln(i*z + sqrt(1 - z^2))
        val inner = (I * this) + (ONE - (this * this)).sqrtC()
        return (-I) * inner.lnC()
    }

    fun acosC(): Complex {
        if (isReal && re in -1.0..1.0) return Complex(acos(re), 0.0)
        return Complex(PI / 2.0, 0.0) - asinC()
    }

    fun atanC(): Complex {
        if (isReal) return Complex(atan(re), 0.0)
        if (this == I || this == -I) throw MathDomainException("atan undefined at ±i")
        val num = ONE + (I * this)
        val den = ONE - (I * this)
        return (I / Complex(2.0, 0.0)) * (den / num).lnC()
    }

    fun asinhC(): Complex {
        if (isReal) return Complex(asinh(re), 0.0)
        return (this + (this * this + ONE).sqrtC()).lnC()
    }

    fun acoshC(): Complex {
        if (isReal && re >= 1.0) return Complex(acosh(re), 0.0)
        return (this + (this - ONE).sqrtC() * (this + ONE).sqrtC()).lnC()
    }

    fun atanhC(): Complex {
        if (isReal && re > -1.0 && re < 1.0) return Complex(atanh(re), 0.0)
        if (isReal && abs(re) == 1.0) throw MathDomainException("atanh undefined at ±1")
        return Complex(0.5, 0.0) * ((ONE + this) / (ONE - this)).lnC()
    }

    fun requireReal(context: String): Double {
        if (!isReal) throw MathDomainException("$context requires a real value")
        return cleanZero(re)
    }

    fun format(scientificMode: Boolean = false): String {
        if (re.isInfinite() && im == 0.0) return if (re > 0) "∞" else "−∞"
        if (!isFinite) return "Undefined"

        val cRe = cleanZero(re)
        val cIm = cleanZero(im)

        if (cIm == 0.0) {
            return formatReal(cRe, scientificMode)
        }
        if (cRe == 0.0) {
            return when (cIm) {
                1.0 -> "i"
                -1.0 -> "−i"
                else -> "${formatReal(cIm, scientificMode)}i"
            }
        }
        val sign = if (cIm >= 0.0) " + " else " − "
        val absIm = abs(cIm)
        val imStr = if (absIm == 1.0) "i" else "${formatReal(absIm, scientificMode)}i"
        return "${formatReal(cRe, scientificMode)}$sign$imStr"
    }

    companion object {
        val ZERO = Complex(0.0, 0.0)
        val ONE = Complex(1.0, 0.0)
        val I = Complex(0.0, 1.0)

        fun cleanZero(v: Double): Double {
            if (v.isNaN() || v.isInfinite()) return v
            return if (abs(v) < 1e-12) 0.0 else v
        }

        fun formatReal(value: Double, scientificMode: Boolean): String {
            if (value.isNaN()) return "Undefined"
            if (value.isInfinite()) return if (value > 0) "∞" else "−∞"
            val v = cleanZero(value)
            if (v == 0.0) return "0"
            val absV = abs(v)
            val prefix = if (v < 0.0) "−" else ""

            if (scientificMode || absV >= 1e11 || absV < 1e-6) {
                val formatted = String.format(java.util.Locale.US, "%.8E", absV)
                val parts = formatted.split("E")
                val mantissa = parts[0].trimEnd('0').trimEnd('.')
                val exp = parts[1].toInt()
                return "$prefix${mantissa}×10^$exp"
            }

            // Round to 11 significant decimal places to eliminate binary float artifacts like 0.30000000000000004
            val bd = BigDecimal.valueOf(absV)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            return "$prefix$plain"
        }
    }
}

class MathDomainException(message: String) : IllegalArgumentException(message)
class MathSyntaxException(message: String) : IllegalArgumentException(message)
