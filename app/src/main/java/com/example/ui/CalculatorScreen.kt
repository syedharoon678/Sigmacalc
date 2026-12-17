package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.CompactCalculatorKeypad
import com.example.ui.components.DisplayPanel
import com.example.ui.components.ExpandedSupportingPanel
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.QuickSymbolStrip
import com.example.ui.components.SymbolLibraryBottomSheet
import com.example.ui.components.TemplateBuilderDialog

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideLayout = maxWidth >= 680.dp

            if (isWideLayout) {
                // Canonical Supporting Pane Layout for Tablets / Landscape / Foldables
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DisplayPanel(
                            state = state,
                            onCycleAngleUnit = viewModel::cycleAngleUnit,
                            onToggleScientific = viewModel::toggleScientificNotation,
                            onToggleTheme = viewModel::toggleTheme,
                            onOpenHistory = { viewModel.setHistorySheetVisible(true) },
                            onMoveCursor = viewModel::moveCursor,
                            onUseAns = { viewModel.insertToken("Ans") }
                        )
                        QuickSymbolStrip(
                            onSymbolClick = { viewModel.onSymbolClicked(it, openBuilderIfAvailable = true) },
                            onInsertRawToken = { token ->
                                if (token == "±") viewModel.toggleSign() else viewModel.insertToken(token)
                            },
                            onOpenAllSymbols = { viewModel.setSymbolPaletteVisible(true) }
                        )
                        CompactCalculatorKeypad(
                            isSecondMode = state.isSecondMode,
                            onToggleSecond = viewModel::toggleSecondMode,
                            onDigit = viewModel::insertDigit,
                            onOperator = viewModel::insertOperator,
                            onPostfix = viewModel::insertPostfix,
                            onToken = { viewModel.insertToken(it) },
                            onClear = viewModel::clearAll,
                            onBackspace = viewModel::backspace,
                            onEquals = viewModel::evaluateFinal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ExpandedSupportingPanel(
                        onSymbolClick = { viewModel.onSymbolClicked(it, openBuilderIfAvailable = true) },
                        onInsertToken = { viewModel.insertToken(it) },
                        onToggleSign = viewModel::toggleSign,
                        modifier = Modifier.weight(0.85f)
                    )
                }
            } else {
                // Compact Handheld Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DisplayPanel(
                        state = state,
                        onCycleAngleUnit = viewModel::cycleAngleUnit,
                        onToggleScientific = viewModel::toggleScientificNotation,
                        onToggleTheme = viewModel::toggleTheme,
                        onOpenHistory = { viewModel.setHistorySheetVisible(true) },
                        onMoveCursor = viewModel::moveCursor,
                        onUseAns = { viewModel.insertToken("Ans") }
                    )

                    QuickSymbolStrip(
                        onSymbolClick = { viewModel.onSymbolClicked(it, openBuilderIfAvailable = true) },
                        onInsertRawToken = { token ->
                            if (token == "±") viewModel.toggleSign() else viewModel.insertToken(token)
                        },
                        onOpenAllSymbols = { viewModel.setSymbolPaletteVisible(true) }
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    CompactCalculatorKeypad(
                        isSecondMode = state.isSecondMode,
                        onToggleSecond = viewModel::toggleSecondMode,
                        onDigit = viewModel::insertDigit,
                        onOperator = viewModel::insertOperator,
                        onPostfix = viewModel::insertPostfix,
                        onToken = { viewModel.insertToken(it) },
                        onClear = viewModel::clearAll,
                        onBackspace = viewModel::backspace,
                        onEquals = viewModel::evaluateFinal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet: Full Symbol Library
    if (state.showSymbolPalette) {
        SymbolLibraryBottomSheet(
            onDismiss = { viewModel.setSymbolPaletteVisible(false) },
            onSelectSymbol = { symbol, preferBuilder ->
                viewModel.onSymbolClicked(symbol, openBuilderIfAvailable = preferBuilder)
            }
        )
    }

    // Modal Bottom Sheet: History Tape
    if (state.showHistorySheet) {
        HistoryBottomSheet(
            history = state.history,
            onDismiss = { viewModel.setHistorySheetVisible(false) },
            onSelectRecord = { record, useResult ->
                viewModel.loadHistoryExpression(record, useResult)
            },
            onClearHistory = viewModel::clearHistory
        )
    }

    // Guided Formula Builder Dialog for Difficult Multi-Arg Symbols
    state.activeTemplateSymbol?.let { activeSymbol ->
        TemplateBuilderDialog(
            symbol = activeSymbol,
            onDismiss = viewModel::dismissTemplateBuilder,
            onInsertBuilt = viewModel::insertTemplateExpression,
            onInsertRaw = { rawSym ->
                viewModel.dismissTemplateBuilder()
                viewModel.onSymbolClicked(rawSym, openBuilderIfAvailable = false)
            }
        )
    }
}
