package com.monitracker.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.monitracker.app.ui.theme.BronzeOutline
import com.monitracker.app.ui.theme.Champagne
import com.monitracker.app.ui.theme.ChampagneDeep
import com.monitracker.app.ui.theme.ChampagneGlow
import com.monitracker.app.ui.theme.DimGrey
import com.monitracker.app.ui.theme.GraphiteHigh
import com.monitracker.app.ui.theme.GraphiteLow
import com.monitracker.app.ui.theme.MutedStone
import com.monitracker.app.ui.theme.ObsidianDeep
import com.monitracker.app.ui.theme.OnChampagne
import com.monitracker.app.ui.theme.PaleChampagne
import com.monitracker.app.ui.theme.WarmGraphite

private val MoniButtonShape = RoundedCornerShape(14.dp)

/**
 * Primary action: glossy champagne gradient, dark text, soft gold shadow.
 * Kept deliberately restrained — one gradient, one top-edge sheen.
 */
@Composable
fun MoniPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val fill = when {
        !enabled -> Brush.verticalGradient(listOf(GraphiteHigh, WarmGraphite))
        pressed -> Brush.verticalGradient(listOf(ChampagneDeep, Champagne))
        else -> Brush.verticalGradient(listOf(ChampagneGlow, Champagne, ChampagneDeep))
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = MoniButtonShape,
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = MoniButtonShape,
                ambientColor = Champagne.copy(alpha = 0.35f),
                spotColor = Color.Black
            )
            .clip(MoniButtonShape)
            .background(fill)
            .drawBehind {
                if (enabled) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.55f
                        ),
                        size = Size(size.width, size.height * 0.55f)
                    )
                }
            },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = OnChampagne,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = DimGrey
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
            hoveredElevation = 0.dp,
            focusedElevation = 0.dp
        ),
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Secondary action: warm graphite gradient with a bronze hairline outline and
 * champagne label. Visually quieter than the primary button.
 */
@Composable
fun MoniSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = PaleChampagne,
    borderColor: Color = BronzeOutline,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val fill = when {
        !enabled -> Brush.verticalGradient(listOf(GraphiteLow, ObsidianDeep))
        pressed -> Brush.verticalGradient(listOf(GraphiteLow, ObsidianDeep))
        else -> Brush.verticalGradient(listOf(GraphiteHigh, GraphiteLow))
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = MoniButtonShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) borderColor else DimGrey.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(MoniButtonShape)
            .background(fill),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = DimGrey
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
            hoveredElevation = 0.dp,
            focusedElevation = 0.dp
        ),
        contentPadding = contentPadding,
        content = content
    )
}

/** Tertiary action: no heavy background, champagne or muted text. */
@Composable
fun MoniTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = PaleChampagne,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = contentColor,
            disabledContentColor = DimGrey
        ),
        content = content
    )
}

/** Floating primary action with the same glossy champagne treatment. */
@Composable
fun MoniFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = Color.Transparent,
        contentColor = OnChampagne,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = Champagne.copy(alpha = 0.40f),
                spotColor = Color.Black
            )
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(ChampagneGlow, Champagne, ChampagneDeep)))
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.55f
                    ),
                    size = Size(size.width, size.height * 0.55f)
                )
            },
        content = content
    )
}

/** Muted helper for inline text actions that should not draw attention. */
@Composable
fun MoniQuietTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) = MoniTextButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    contentColor = MutedStone,
    content = content
)
