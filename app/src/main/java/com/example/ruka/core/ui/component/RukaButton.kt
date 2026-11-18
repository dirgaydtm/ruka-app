package com.example.ruka.core.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.GrayDisabled
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.ui.theme.Lime
import com.example.ruka.core.ui.theme.LimeDark
import com.example.ruka.core.ui.theme.Orange
import com.example.ruka.core.ui.theme.OrangeDark
import com.example.ruka.core.ui.theme.Red
import com.example.ruka.core.ui.theme.RedDark
import com.example.ruka.core.ui.theme.White
import com.example.ruka.core.ui.theme.Yellow
import com.example.ruka.core.ui.theme.YellowDark

enum class RukaButtonVariant { Primary, Secondary, Success, Neutral, Outline, Danger }

private class ButtonColors(val face: Color, val bevel: Color?, val content: Color, val border: Color?)

private fun RukaButtonVariant.colors(enabled: Boolean): ButtonColors = when {
    !enabled -> ButtonColors(GrayDisabled, null, GrayText, null)
    else -> when (this) {
        RukaButtonVariant.Primary -> ButtonColors(Orange, OrangeDark, White, null)
        RukaButtonVariant.Secondary -> ButtonColors(Yellow, YellowDark, Brown, null)
        RukaButtonVariant.Success -> ButtonColors(Lime, LimeDark, Brown, null)
        RukaButtonVariant.Neutral -> ButtonColors(White, GrayBorder, Brown, GrayBorder)
        RukaButtonVariant.Outline -> ButtonColors(Color.Transparent, null, Orange, Orange)
        RukaButtonVariant.Danger -> ButtonColors(Red, RedDark, White, null)
    }
}

private val ButtonHeight = 56.dp
private val BevelDepth = 4.dp
private val ButtonShape = RoundedCornerShape(26.dp)

/** 3D button: face sits on a darker bevel and sinks into it while pressed. */
@Composable
fun RukaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RukaButtonVariant = RukaButtonVariant.Primary,
    icon: Painter? = null,
    trailingIcon: Painter? = null,
    enabled: Boolean = true,
) {
    val colors = variant.colors(enabled)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val faceOffset by animateDpAsState(
        targetValue = if (pressed && colors.bevel != null) BevelDepth else 0.dp,
        label = "RukaButtonPress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        colors.bevel?.let {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(top = BevelDepth)
                    .background(it, ButtonShape),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ButtonHeight - BevelDepth)
                .offset { IntOffset(0, faceOffset.roundToPx()) }
                .background(colors.face, ButtonShape)
                .then(colors.border?.let { Modifier.border(1.5.dp, it, ButtonShape) } ?: Modifier)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
            icon?.let { Icon(it, contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp)) }
            Text(text, style = MaterialTheme.typography.titleMedium, color = colors.content)
            trailingIcon?.let { Icon(it, contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp)) }
        }
    }
}
