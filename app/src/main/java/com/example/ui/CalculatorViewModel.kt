package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationRecord
import com.example.data.CalculatorPreferences
import com.example.math.AngleUnit
import com.example.math.Complex
import com.example.math.EvalResult
import com.example.math.MathEngine
import com.example.model.MathSymbol
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val cursorPosition: Int = 0,
    val livePreview: String = "",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val isSecondMode: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val scientificNotation: Boolean = false,
    val isDarkTheme: Boolean = true,
    val lastAnswer: Complex = Complex.ZERO,
    val lastAnswerFormatted: String = "0",
    val hasLastAnswer: Boolean = false,
    val history: List<CalculationRecord> = emptyList(),
    val activeTemplateSymbol: MathSymbol? = null,
    val showSymbolPalette: Boolean = false,
    val showHistorySheet: Boolean = false
)

class CalculatorViewModel(
    application: Application,
    private val preferences: CalculatorPreferences = CalculatorPreferences(application)
) : AndroidViewModel(application) {

    // Secondary constructor for AndroidViewModel default factory
    constructor(application: Application) : this(application, CalculatorPreferences(application))

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var previewJob: Job? = null

    private val smartDeleteSuffixes = listOf(
        "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(",
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
        "csc⁻¹(", "sec⁻¹(", "cot⁻¹(",
        "d/dx(", "log₁₀(", "log₂(", "log_b(",
        "sinh(", "cosh(", "tanh(",
        "sin(", "cos(", "tan(", "csc(", "sec(", "cot(",
        "nCr(", "nPr(", "gcd(", "lcm(", "abs(", "erf(", "lim(",
        "conj(", "arg(", "Re(", "Im(",
        "10^(", "e^(", "2^(", "ⁿ√(",
        "ln(", "√(", "∛(", "∫(", "Σ(", "∏(", "Γ(", "ζ(",
        " mod ", "Ans", "⁻¹"
    ).sortedByDescending { it.length }

    init {
        viewModelScope.launch {
            preferences.preferencesFlow.collect { stored ->
                _uiState.update { state ->
                    state.copy(
                        angleUnit = stored.angleUnit,
                        isDarkTheme = stored.darkTheme,
                        scientificNotation = stored.scientificNotation,
                        history = stored.history
                    )
                }
                scheduleLivePreview()
            }
        }
    }

    fun insertDigit(digit: String) {
        val state = _uiState.value
        if (state.justEvaluated) {
            updateExpression(digit, digit.length, justEvaluated = false)
            return
        }
        // Prevent multiple decimal points inside the same numeric literal
        if (digit == ".") {
            val before = state.expression.substring(0, state.cursorPosition.coerceIn(0, state.expression.length))
            val currentToken = before.takeLastWhile { it.isDigit() || it == '.' }
            if (currentToken.contains('.')) return
            val toInsert = if (currentToken.isEmpty()) "0." else "."
            insertAtCursor(toInsert)
            return
        }
        insertAtCursor(digit)
    }

    fun insertOperator(op: String) {
        val state = _uiState.value
        if (state.justEvaluated) {
            val base = if (state.hasLastAnswer) "Ans" else state.expression
            val next = "$base$op"
            updateExpression(next, next.length, justEvaluated = false)
            return
        }
        if (state.expression.isEmpty() && op != "−" && op != "-") {
            if (state.hasLastAnswer) {
                val next = "Ans$op"
                updateExpression(next, next.length, justEvaluated = false)
            }
            return
        }
        // Replace trailing binary operator if user taps another binary operator consecutively
        val pos = state.cursorPosition.coerceIn(0, state.expression.length)
        val binaryOps = setOf('+', '−', '-', '×', '÷', '^')
        if (pos > 0 && op.length == 1 && op[0] in binaryOps && state.expression[pos - 1] in binaryOps) {
            // Allow unary minus after ×, ÷, ^
            val prev = state.expression[pos - 1]
            if ((op == "−" || op == "-") && (prev == '×' || prev == '÷' || prev == '^')) {
                insertAtCursor(op)
                return
            }
            val newExpr = state.expression.substring(0, pos - 1) + op + state.expression.substring(pos)
            updateExpression(newExpr, pos, justEvaluated = false)
            return
        }
        insertAtCursor(op)
    }

    fun insertPostfix(postfix: String) {
        val state = _uiState.value
        if (state.justEvaluated && state.hasLastAnswer) {
            val next = "Ans$postfix"
            updateExpression(next, next.length, justEvaluated = false)
            return
        }
        if (state.expression.isEmpty()) return
        insertAtCursor(postfix)
    }

    fun insertToken(text: String, cursorBackOffset: Int = 0) {
        val state = _uiState.value
        if (state.justEvaluated) {
            val pos = (text.length - cursorBackOffset).coerceIn(0, text.length)
            updateExpression(text, pos, justEvaluated = false)
            return
        }
        insertAtCursor(text, cursorBackOffset)
    }

    fun onSymbolClicked(symbol: MathSymbol, openBuilderIfAvailable: Boolean = true) {
        if (openBuilderIfAvailable && symbol.template != null) {
            _uiState.update {
                it.copy(
                    activeTemplateSymbol = symbol,
                    showSymbolPalette = false
                )
            }
        } else {
            _uiState.update { it.copy(showSymbolPalette = false) }
            insertToken(symbol.insertText, symbol.cursorBackOffset)
        }
    }

    fun dismissTemplateBuilder() {
        _uiState.update { it.copy(activeTemplateSymbol = null) }
    }

    fun insertTemplateExpression(builtExpr: String) {
        _uiState.update { it.copy(activeTemplateSymbol = null) }
        insertToken(builtExpr)
    }

    fun toggleSign() {
        val state = _uiState.value
        val expr = state.expression
        if (expr.isEmpty()) {
            insertToken("−")
            return
        }
        if (expr.startsWith("−(") && expr.endsWith(")")) {
            val unwrapped = expr.substring(2, expr.length - 1)
            updateExpression(unwrapped, unwrapped.length, justEvaluated = false)
        } else if (expr.startsWith("−")) {
            val unwrapped = expr.substring(1)
            updateExpression(unwrapped, unwrapped.length, justEvaluated = false)
        } else {
            val wrapped = if (expr.any { it in setOf('+', '−', '-', '×', '÷') }) "−($expr)" else "−$expr"
            updateExpression(wrapped, wrapped.length, justEvaluated = false)
        }
    }

    fun backspace() {
        val state = _uiState.value
        if (state.justEvaluated) {
            clearAll()
            return
        }
        val expr = state.expression
        val pos = state.cursorPosition.coerceIn(0, expr.length)
        if (pos == 0 || expr.isEmpty()) return

        // If cursor is inside empty delimiter pair ⌊|⌋ or ⌈|⌉, remove both
        if (pos < expr.length) {
            val prev = expr[pos - 1]
            val next = expr[pos]
            if ((prev == '⌊' && next == '⌋') || (prev == '⌈' && next == '⌉')) {
                val updated = expr.removeRange(pos - 1, pos + 1)
                updateExpression(updated, pos - 1, justEvaluated = false)
                return
            }
        }

        val prefix = expr.substring(0, pos)
        val matchedSuffix = smartDeleteSuffixes.firstOrNull { prefix.endsWith(it) }
        val deleteCount = matchedSuffix?.length ?: 1
        val newPos = (pos - deleteCount).coerceAtLeast(0)
        val updated = expr.removeRange(newPos, pos)
        updateExpression(updated, newPos, justEvaluated = false)
    }

    fun clearAll() {
        previewJob?.cancel()
        _uiState.update {
            it.copy(
                expression = "",
                cursorPosition = 0,
                livePreview = "",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun moveCursor(delta: Int) {
        _uiState.update { state ->
            val nextPos = (state.cursorPosition + delta).coerceIn(0, state.expression.length)
            state.copy(cursorPosition = nextPos, justEvaluated = false)
        }
    }

    fun setCursorPosition(pos: Int) {
        _uiState.update { state ->
            state.copy(
                cursorPosition = pos.coerceIn(0, state.expression.length),
                justEvaluated = false
            )
        }
    }

    fun evaluateFinal() {
        val state = _uiState.value
        val expr = state.expression.trim()
        if (expr.isEmpty()) return

        previewJob?.cancel()
        viewModelScope.launch(Dispatchers.Default) {
            when (
                val result = MathEngine.evaluate(
                    expression = expr,
                    angleUnit = state.angleUnit,
                    ans = state.lastAnswer,
                    scientificMode = state.scientificNotation,
                    autoCloseParens = true
                )
            ) {
                is EvalResult.Success -> {
                    val record = CalculationRecord(
                        id = System.currentTimeMillis(),
                        expression = expr,
                        result = result.formatted,
                        angleUnit = state.angleUnit
                    )
                    val updatedHistory = (listOf(record) + state.history).take(30)
                    _uiState.update { current ->
                        current.copy(
                            expression = result.formatted,
                            cursorPosition = result.formatted.length,
                            livePreview = "",
                            errorMessage = null,
                            justEvaluated = true,
                            lastAnswer = result.value,
                            lastAnswerFormatted = result.formatted,
                            hasLastAnswer = true,
                            history = updatedHistory
                        )
                    }
                    preferences.saveHistory(updatedHistory)
                }
                is EvalResult.Error -> {
                    _uiState.update { current ->
                        current.copy(errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun toggleSecondMode() {
        _uiState.update { it.copy(isSecondMode = !it.isSecondMode) }
    }

    fun cycleAngleUnit() {
        val next = when (_uiState.value.angleUnit) {
            AngleUnit.DEG -> AngleUnit.RAD
            AngleUnit.RAD -> AngleUnit.GRAD
            AngleUnit.GRAD -> AngleUnit.DEG
        }
        _uiState.update { it.copy(angleUnit = next) }
        viewModelScope.launch { preferences.saveAngleUnit(next) }
        scheduleLivePreview()
    }

    fun toggleScientificNotation() {
        val next = !_uiState.value.scientificNotation
        _uiState.update { it.copy(scientificNotation = next) }
        viewModelScope.launch { preferences.saveScientificNotation(next) }
        scheduleLivePreview()
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = next) }
        viewModelScope.launch { preferences.saveDarkTheme(next) }
    }

    fun setSymbolPaletteVisible(visible: Boolean) {
        _uiState.update { it.copy(showSymbolPalette = visible) }
    }

    fun setHistorySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistorySheet = visible) }
    }

    fun loadHistoryExpression(record: CalculationRecord, useResult: Boolean = false) {
        val text = if (useResult) record.result else record.expression
        _uiState.update { it.copy(showHistorySheet = false) }
        updateExpression(text, text.length, justEvaluated = false)
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
        viewModelScope.launch { preferences.saveHistory(emptyList()) }
    }

    private fun insertAtCursor(text: String, cursorBackOffset: Int = 0) {
        val state = _uiState.value
        val pos = state.cursorPosition.coerceIn(0, state.expression.length)
        val updated = state.expression.substring(0, pos) + text + state.expression.substring(pos)
        val nextPos = (pos + text.length - cursorBackOffset).coerceIn(0, updated.length)
        updateExpression(updated, nextPos, justEvaluated = false)
    }

    private fun updateExpression(
        expression: String,
        cursorPosition: Int,
        justEvaluated: Boolean
    ) {
        _uiState.update {
            it.copy(
                expression = expression,
                cursorPosition = cursorPosition.coerceIn(0, expression.length),
                errorMessage = null,
                justEvaluated = justEvaluated
            )
        }
        scheduleLivePreview()
    }

    private fun scheduleLivePreview() {
        val state = _uiState.value
        val expr = state.expression.trim()
        previewJob?.cancel()
        if (expr.isEmpty() || state.justEvaluated) {
            _uiState.update { it.copy(livePreview = "") }
            return
        }
        previewJob = viewModelScope.launch(Dispatchers.Default) {
            val result = MathEngine.evaluate(
                expression = expr,
                angleUnit = state.angleUnit,
                ans = state.lastAnswer,
                scientificMode = state.scientificNotation,
                autoCloseParens = true
            )
            _uiState.update { current ->
                // Only update if expression hasn't moved on
                if (current.expression.trim() == expr && !current.justEvaluated) {
                    when (result) {
                        is EvalResult.Success -> {
                            // Hide redundant preview if it's identical to a plain literal number
                            val show = result.formatted != expr
                            current.copy(livePreview = if (show) result.formatted else "")
                        }
                        is EvalResult.Error -> current.copy(livePreview = "")
                    }
                } else {
                    current
                }
            }
        }
    }
}
