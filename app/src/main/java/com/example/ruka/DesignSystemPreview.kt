package com.example.ruka

// TEMPORARY: design system showcase. Delete this file + its call in MainActivity.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ruka.core.ui.component.RukaBadge
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaButtonVariant
import com.example.ruka.core.ui.component.RukaCard
import com.example.ruka.core.ui.component.RukaTextField
import com.example.ruka.core.ui.theme.Blue
import com.example.ruka.core.ui.theme.BlueDark
import com.example.ruka.core.ui.theme.BlueLight
import com.example.ruka.core.ui.theme.Brown
import com.example.ruka.core.ui.theme.BrownLight
import com.example.ruka.core.ui.theme.GrayBackground
import com.example.ruka.core.ui.theme.GrayBorder
import com.example.ruka.core.ui.theme.GrayDisabled
import com.example.ruka.core.ui.theme.GrayText
import com.example.ruka.core.ui.theme.Lime
import com.example.ruka.core.ui.theme.LimeDark
import com.example.ruka.core.ui.theme.LimeLight
import com.example.ruka.core.ui.theme.Orange
import com.example.ruka.core.ui.theme.OrangeDark
import com.example.ruka.core.ui.theme.OrangeLight
import com.example.ruka.core.ui.theme.Peach
import com.example.ruka.core.ui.theme.PeachDark
import com.example.ruka.core.ui.theme.PeachLight
import com.example.ruka.core.ui.theme.Red
import com.example.ruka.core.ui.theme.RedLight
import com.example.ruka.core.ui.theme.RedText
import com.example.ruka.core.ui.theme.RukaTheme
import com.example.ruka.core.ui.theme.Yellow
import com.example.ruka.core.ui.theme.YellowDark
import com.example.ruka.core.ui.theme.YellowLight

@Composable
fun DesignSystemPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Ruka Design System", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
        Section("Warna") { Palette() }
        Section("Tipografi (Poppins)") { TypeScale() }
        Section("Tombol") { Buttons() }
        Section("Input") { Inputs() }
        Section("Kartu & Status") { SampleBookingCard() }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Palette() {
    val groups = listOf(
        "Orange" to listOf(OrangeLight, Orange, OrangeDark),
        "Lime" to listOf(LimeLight, Lime, LimeDark),
        "Yellow" to listOf(YellowLight, Yellow, YellowDark),
        "Blue" to listOf(BlueLight, Blue, BlueDark),
        "Peach" to listOf(PeachLight, Peach, PeachDark),
        "Brown" to listOf(BrownLight, Brown),
        "Gray" to listOf(GrayBackground, GrayBorder, GrayDisabled, GrayText),
        "Red" to listOf(RedLight, Red, RedText),
    )
    RukaCard(Modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            groups.forEach { (name, shades) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { shades.forEach { Swatch(it) } }
                }
            }
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Box(
        Modifier
            .size(32.dp)
            .background(color, MaterialTheme.shapes.extraSmall)
            .border(1.dp, GrayBorder, MaterialTheme.shapes.extraSmall),
    )
}

@Composable
private fun TypeScale() {
    val t = MaterialTheme.typography
    val styles: List<Pair<String, TextStyle>> = listOf(
        "displaySmall" to t.displaySmall,
        "headlineMedium" to t.headlineMedium,
        "titleLarge" to t.titleLarge,
        "titleMedium" to t.titleMedium,
        "bodyLarge" to t.bodyLarge,
        "bodyMedium" to t.bodyMedium,
        "labelLarge" to t.labelLarge,
        "bodySmall" to t.bodySmall,
    )
    RukaCard {
        styles.forEach { (name, style) ->
            Text("$name · Ruang Rapat A", style = style, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun Buttons() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RukaButton("Ajukan Peminjaman", onClick = {}, icon = painterResource(R.drawable.ic_calendar_month))
        RukaButton("Setujui", onClick = {}, variant = RukaButtonVariant.Success)
        RukaButton("Lihat Jadwal", onClick = {}, variant = RukaButtonVariant.Secondary)
        RukaButton("Batal", onClick = {}, variant = RukaButtonVariant.Neutral)
        RukaButton("Masuk dengan Akun Lain", onClick = {}, variant = RukaButtonVariant.Outline)
        RukaButton("Tolak", onClick = {}, variant = RukaButtonVariant.Danger)
        RukaButton("Disabled", onClick = {}, enabled = false)
    }
}

@Composable
private fun Inputs() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    RukaCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RukaTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                placeholder = "nama@student.ac.id",
                leadingIcon = painterResource(R.drawable.ic_email),
            )
            RukaTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Minimal 8 karakter",
                leadingIcon = painterResource(R.drawable.ic_lock),
                isPassword = true,
            )
        }
    }
}

@Composable
private fun SampleBookingCard() {
    RukaCard(Modifier.fillMaxWidth()) {
        Text("Lab Komputer 2", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text("Gedung C · Kapasitas 40", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Senin, 14 Des 2026 · 09.00–11.00", style = MaterialTheme.typography.bodySmall, color = GrayText)
        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RukaBadge("Menunggu", containerColor = YellowLight, contentColor = Brown)
            RukaBadge("Disetujui", containerColor = LimeLight, contentColor = Brown)
            RukaBadge("Ditolak", containerColor = RedLight, contentColor = RedText)
        }
    }
}

@Preview(heightDp = 2200)
@Composable
private fun DesignSystemPreviewPreview() {
    RukaTheme { DesignSystemPreview() }
}
