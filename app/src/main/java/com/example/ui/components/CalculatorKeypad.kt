package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MathSymbol
import com.example.model.SymbolCatalog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyRole {
    DIGIT,
    SCIENTIFIC,
    CONSTANT,
    OPERATOR,
    EQUALS,
    CLEAR,
    ACTIVE_MODE
}

@Composable
fun CalculatorKey(
    label: String,
    role: KeyRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryHint: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    testTag: String
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.7f),
        label = "key_scale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderColor: Color

    when (role) {
        KeyRole.DIGIT -> {
            containerColor = colors.surfaceContainerLow
            contentColor = colors.onSurface
            borderColor = colors.outlineVariant
        }
        KeyRole.SCIENTIFIC -> {
            containerColor = colors.surfaceContainerHigh
            contentColor = colors.primary
            borderColor = colors.outlineVariant
        }
        KeyRole.CONSTANT -> {
            containerColor = colors.surfaceContainerHigh
            contentColor = colors.tertiary
            borderColor = colors.outlineVariant
        }
        KeyRole.OPERATOR -> {
            containerColor = colors.secondaryContainer
            contentColor = colors.onSecondaryContainer
            borderColor = colors.secondary.copy(alpha = 0.28f)
        }
        KeyRole.EQUALS -> {
            containerColor = colors.secondary
            contentColor = colors.onSecondary
            borderColor = colors.secondary
        }
        KeyRole.CLEAR -> {
            containerColor = colors.errorContainer
            contentColor = colors.onErrorContainer
            borderColor = colors.error.copy(alpha = 0.28f)
        }
        KeyRole.ACTIVE_MODE -> {
            containerColor = colors.primary
            contentColor = colors.onPrimary
            borderColor = colors.primary
        }
    }

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (role == KeyRole.DIGIT) 1.dp else 2.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (secondaryHint != null) {
                Text(
                    text = secondaryHint,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 9.sp,
                    color = contentColor.copy(alpha = 0.55f),
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 6.dp)
                )
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                val fontSize = when {
                    role == KeyRole.DIGIT -> 22.sp
                    role == KeyRole.EQUALS || role == KeyRole.OPERATOR -> 24.sp
                    label.length >= 4 -> 14.sp
                    label.length == 3 -> 15.sp
                    else -> 18.sp
                }
                Text(
                    text = label,
                    fontFamily = if (role == KeyRole.DIGIT || role == KeyRole.OPERATOR || role == KeyRole.EQUALS) {
                        JetBrainsMonoFontFamily
                    } else {
                        SpaceGroteskFontFamily
                    },
                    fontWeight = if (role == KeyRole.DIGIT || role == KeyRole.EQUALS) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
fun CompactCalculatorKeypad(
    isSecondMode: Boolean,
    onToggleSecond: () -> Unit,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onToken: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 7.dp
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Row 1: 2nd | sin/sin⁻¹ | cos/cos⁻¹ | tan/tan⁻¹ | ln/eˣ
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = "2nd",
                role = if (isSecondMode) KeyRole.ACTIVE_MODE else KeyRole.SCIENTIFIC,
                onClick = onToggleSecond,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_2nd"
            )
            CalculatorKey(
                label = if (isSecondMode) "sin⁻¹" else "sin",
                secondaryHint = if (isSecondMode) "sin" else "sin⁻¹",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(if (isSecondMode) "sin⁻¹(" else "sin(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_sin"
            )
            CalculatorKey(
                label = if (isSecondMode) "cos⁻¹" else "cos",
                secondaryHint = if (isSecondMode) "cos" else "cos⁻¹",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(if (isSecondMode) "cos⁻¹(" else "cos(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_cos"
            )
            CalculatorKey(
                label = if (isSecondMode) "tan⁻¹" else "tan",
                secondaryHint = if (isSecondMode) "tan" else "tan⁻¹",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(if (isSecondMode) "tan⁻¹(" else "tan(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_tan"
            )
            CalculatorKey(
                label = if (isSecondMode) "eˣ" else "ln",
                secondaryHint = if (isSecondMode) "ln" else "eˣ",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(if (isSecondMode) "e^(" else "ln(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_ln"
            )
        }

        // Row 2: √/∛ | xⁿ/x² | ( | ) | ÷
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = if (isSecondMode) "∛" else "√",
                secondaryHint = if (isSecondMode) "√" else "∛",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(if (isSecondMode) "∛(" else "√(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_sqrt"
            )
            CalculatorKey(
                label = if (isSecondMode) "x²" else "xⁿ",
                secondaryHint = if (isSecondMode) "xⁿ" else "x²",
                role = KeyRole.SCIENTIFIC,
                onClick = {
                    if (isSecondMode) onPostfix("²") else onOperator("^")
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_pow"
            )
            CalculatorKey(
                label = "(",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken("(") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_lparen"
            )
            CalculatorKey(
                label = ")",
                role = KeyRole.SCIENTIFIC,
                onClick = { onToken(")") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_rparen"
            )
            CalculatorKey(
                label = "÷",
                role = KeyRole.OPERATOR,
                onClick = { onOperator("÷") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_div"
            )
        }

        // Row 3: π/e | 7 | 8 | 9 | ×
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = if (isSecondMode) "e" else "π",
                secondaryHint = if (isSecondMode) "π" else "e",
                role = KeyRole.CONSTANT,
                onClick = { onToken(if (isSecondMode) "e" else "π") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_pi"
            )
            CalculatorKey("7", KeyRole.DIGIT, { onDigit("7") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_7")
            CalculatorKey("8", KeyRole.DIGIT, { onDigit("8") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_8")
            CalculatorKey("9", KeyRole.DIGIT, { onDigit("9") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_9")
            CalculatorKey("×", KeyRole.OPERATOR, { onOperator("×") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_mul")
        }

        // Row 4: x!/Γ | 4 | 5 | 6 | −
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = if (isSecondMode) "Γ" else "x!",
                secondaryHint = if (isSecondMode) "x!" else "Γ",
                role = KeyRole.SCIENTIFIC,
                onClick = {
                    if (isSecondMode) onToken("Γ(") else onPostfix("!")
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_fact"
            )
            CalculatorKey("4", KeyRole.DIGIT, { onDigit("4") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_4")
            CalculatorKey("5", KeyRole.DIGIT, { onDigit("5") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_5")
            CalculatorKey("6", KeyRole.DIGIT, { onDigit("6") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_6")
            CalculatorKey("−", KeyRole.OPERATOR, { onOperator("−") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_sub")
        }

        // Row 5: i/φ | 1 | 2 | 3 | +
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = if (isSecondMode) "φ" else "i",
                secondaryHint = if (isSecondMode) "i" else "φ",
                role = KeyRole.CONSTANT,
                onClick = { onToken(if (isSecondMode) "φ" else "i") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_imag"
            )
            CalculatorKey("1", KeyRole.DIGIT, { onDigit("1") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_1")
            CalculatorKey("2", KeyRole.DIGIT, { onDigit("2") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_2")
            CalculatorKey("3", KeyRole.DIGIT, { onDigit("3") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_3")
            CalculatorKey("+", KeyRole.OPERATOR, { onOperator("+") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_add")
        }

        // Row 6: AC | 0 | . | ⌫ | =
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKey(
                label = "AC",
                role = KeyRole.CLEAR,
                onClick = onClear,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_ac"
            )
            CalculatorKey("0", KeyRole.DIGIT, { onDigit("0") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_0")
            CalculatorKey(".", KeyRole.DIGIT, { onDigit(".") }, Modifier.weight(1f).fillMaxHeight(), testTag = "key_dot")
            CalculatorKey(
                label = "",
                role = KeyRole.CLEAR,
                onClick = onBackspace,
                icon = Icons.AutoMirrored.Outlined.Backspace,
                iconContentDescription = stringResource(R.string.cd_backspace),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_backspace"
            )
            CalculatorKey(
                label = "=",
                role = KeyRole.EQUALS,
                onClick = onEquals,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                testTag = "key_equals"
            )
        }
    }
}

@Composable
fun ExpandedSupportingPanel(
    onSymbolClick: (MathSymbol) -> Unit,
    onInsertToken: (String) -> Unit,
    onToggleSign: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val featuredIds = listOf(
        "integral", "derivative", "summation", "product",
        "limit", "gamma_func", "zeta_func", "erf_func",
        "ncr", "npr", "floor", "ceil",
        "abs", "log10", "log2", "nroot",
        "sinh", "cosh", "tanh", "infinity"
    )
    val featured = remember {
        featuredIds.mapNotNull { id -> SymbolCatalog.allSymbols.find { it.id == id } }
    }

    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.title_advanced_panel),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface
            )

            // 5 rows x 4 cols
            val rows = featured.chunked(4)
            rows.forEach { rowSymbols ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    rowSymbols.forEach { sym ->
                        CalculatorKey(
                            label = sym.glyph,
                            secondaryHint = if (sym.template != null) "fn" else null,
                            role = KeyRole.SCIENTIFIC,
                            onClick = { onSymbolClick(sym) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            testTag = "panel_sym_${sym.id}"
                        )
                    }
                }
            }

            // Bottom quick variable / operator row
            Row(
                modifier = Modifier
                    .height(50.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalculatorKey("x", KeyRole.CONSTANT, { onInsertToken("x") }, Modifier.weight(1f).fillMaxHeight(), testTag = "panel_var_x")
                CalculatorKey("k", KeyRole.CONSTANT, { onInsertToken("k") }, Modifier.weight(1f).fillMaxHeight(), testTag = "panel_var_k")
                CalculatorKey(",", KeyRole.DIGIT, { onInsertToken(", ") }, Modifier.weight(1f).fillMaxHeight(), testTag = "panel_comma")
                CalculatorKey("±", KeyRole.OPERATOR, onToggleSign, Modifier.weight(1f).fillMaxHeight(), testTag = "panel_sign")
            }
        }
    }
}
