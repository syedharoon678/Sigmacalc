package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.math.AngleUnit
import com.example.ui.CalculatorUiState
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DisplayPanel(
    state: CalculatorUiState,
    onCycleAngleUnit: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenHistory: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onUseAns: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // Auto-scroll toward end as expression grows
    LaunchedEffect(state.expression.length, state.cursorPosition) {
        if (state.cursorPosition >= state.expression.length - 1) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainer,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.surfaceContainerHigh.copy(alpha = 0.45f),
                            colors.surfaceContainer
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top Telemetry Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Angle Mode Pill (minimum 48dp touch height via minimumInteractiveComponentSize)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onCycleAngleUnit)
                            .testTag("angle_unit_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.primaryContainer
                    ) {
                        Text(
                            text = state.angleUnit.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    // Scientific Notation Toggle
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleScientific)
                            .testTag("sci_mode_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.scientificNotation) colors.secondaryContainer else colors.surfaceContainerHighest
                    ) {
                        Text(
                            text = "SCI",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.scientificNotation) colors.onSecondaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    if (state.hasLastAnswer) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onUseAns)
                                .testTag("ans_chip"),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.tertiaryContainer
                        ) {
                            Text(
                                text = "Ans",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onTertiaryContainer,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Expression Area with Cursor & Syntax Highlighting
            val exprFontSize = when {
                state.expression.length > 26 -> 22.sp
                state.expression.length > 16 -> 28.sp
                else -> 36.sp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (state.expression.isEmpty()) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                        color = colors.onSurfaceVariant.copy(alpha = 0.35f),
                        maxLines = 1,
                        modifier = Modifier.testTag("expression_display")
                    )
                } else {
                    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
                    val cursorAlpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0.15f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(550),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "cursor_alpha"
                    )

                    val highlighted = highlightMathExpression(
                        expr = state.expression,
                        cursorPos = if (state.justEvaluated) -1 else state.cursorPosition,
                        cursorAlpha = cursorAlpha,
                        operatorColor = colors.secondary,
                        functionColor = colors.primary,
                        constantColor = colors.tertiary,
                        defaultColor = colors.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = highlighted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = exprFontSize,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("expression_display")
                        )
                    }
                }
            }

            // Live Preview / Error / Cursor Navigation Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Fine Cursor Nudge Arrows for editing ∫(...) or Σ(...)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onMoveCursor(-1) },
                        enabled = state.expression.isNotEmpty() && state.cursorPosition > 0,
                        modifier = Modifier.testTag("cursor_left_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_cursor_left),
                            tint = if (state.expression.isNotEmpty() && state.cursorPosition > 0) {
                                colors.onSurfaceVariant
                            } else {
                                colors.onSurfaceVariant.copy(alpha = 0.25f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMoveCursor(1) },
                        enabled = state.expression.isNotEmpty() && state.cursorPosition < state.expression.length,
                        modifier = Modifier.testTag("cursor_right_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_cursor_right),
                            tint = if (state.expression.isNotEmpty() && state.cursorPosition < state.expression.length) {
                                colors.onSurfaceVariant
                            } else {
                                colors.onSurfaceVariant.copy(alpha = 0.25f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Result / Error / Copy
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    AnimatedContent(
                        targetState = Pair(state.errorMessage, state.livePreview),
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                        label = "preview_anim"
                    ) { (error, preview) ->
                        when {
                            error != null -> {
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("error_display")
                                )
                            }
                            preview.isNotEmpty() -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "= $preview",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 20.sp
                                        ),
                                        color = colors.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("live_preview_display")
                                    )
                                    IconButton(
                                        onClick = { clipboard.setText(AnnotatedString(preview)) },
                                        modifier = Modifier.testTag("copy_preview_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_result),
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            state.justEvaluated && state.expression.isNotEmpty() -> {
                                IconButton(
                                    onClick = { clipboard.setText(AnnotatedString(state.expression)) },
                                    modifier = Modifier.testTag("copy_result_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy_result),
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun highlightMathExpression(
    expr: String,
    cursorPos: Int,
    cursorAlpha: Float,
    operatorColor: Color,
    functionColor: Color,
    constantColor: Color,
    defaultColor: Color
): AnnotatedString {
    val opChars = setOf('+', '−', '-', '×', '÷', '^', '=', '%')
    val funcChars = setOf('∫', 'Σ', '∏', '∂', '√', '∛', 'Γ', 'ζ', '⌊', '⌋', '⌈', '⌉', '!')
    val constChars = setOf('π', 'e', 'τ', 'φ', 'γ', '∞', 'i')

    return buildAnnotatedString {
        for (idx in 0..expr.length) {
            if (idx == cursorPos) {
                withStyle(
                    SpanStyle(
                        color = functionColor.copy(alpha = cursorAlpha),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append("|")
                }
            }
            if (idx < expr.length) {
                val ch = expr[idx]
                val color = when {
                    ch in opChars -> operatorColor
                    ch in funcChars -> functionColor
                    ch in constChars -> constantColor
                    ch.isLetter() -> functionColor.copy(alpha = 0.92f)
                    else -> defaultColor
                }
                withStyle(SpanStyle(color = color)) {
                    append(ch)
                }
            }
        }
    }
}
