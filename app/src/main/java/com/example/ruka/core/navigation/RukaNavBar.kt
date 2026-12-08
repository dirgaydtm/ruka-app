package com.example.ruka.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.CardShadow
import com.example.ruka.core.ui.theme.Orange
import com.example.ruka.core.ui.theme.Peach
import com.example.ruka.core.ui.theme.White

class NavItem(val label: String, val icon: Int, val selected: Boolean, val onClick: () -> Unit)

/** Floating pill: the active tab grows into an orange capsule with its label, the rest stay as icons. */
@Composable
fun RukaNavBar(items: List<NavItem>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .fillMaxWidth()
            .shadow(14.dp, CircleShape, spotColor = CardShadow)
            .background(White, CircleShape)
            .border(1.5.dp, Peach, CircleShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { NavPill(it) }
    }
}

@Composable
private fun NavPill(item: NavItem) {
    val bg by animateColorAsState(if (item.selected) Orange else Color.Transparent, spring(stiffness = Spring.StiffnessMediumLow), label = "NavBg")
    val fg by animateColorAsState(if (item.selected) White else Brown.copy(alpha = 0.55f), label = "NavFg")
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(bg)
            .selectable(selected = item.selected, role = Role.Tab, onClick = item.onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(item.icon), contentDescription = item.label, tint = fg, modifier = Modifier.size(24.dp))
        AnimatedVisibility(
            visible = item.selected,
            enter = expandHorizontally(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkHorizontally() + fadeOut(),
        ) {
            Text(item.label, style = MaterialTheme.typography.titleSmall, color = fg, modifier = Modifier.padding(start = 8.dp), maxLines = 1)
        }
    }
}
