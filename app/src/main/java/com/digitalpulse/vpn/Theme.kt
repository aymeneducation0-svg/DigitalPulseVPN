package com.digitalpulse.vpn

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object DP {
    val Bg = Color(0xFF03100A)
    val Surface = Color(0xFF0A1F16)
    val Card = Color(0xFF0F2A1E)
    val Accent = Color(0xFF2BFF9A)
    val Accent2 = Color(0xFF00B894)
    val Gold = Color(0xFFFFC857)
    val Text = Color(0xFFEAFBF2)
    val Sub = Color(0xFF8FB5A3)
    val Danger = Color(0xFFFF5470)
    val bgBrush = Brush.verticalGradient(listOf(Color(0xFF07301D), Bg, Color(0xFF020A06)))
    val accentBrush = Brush.horizontalGradient(listOf(Accent2, Accent))
    val font = FontFamily.SansSerif
}

@Composable
fun DPTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = DP.Accent, onPrimary = Color.Black,
            background = DP.Bg, onBackground = DP.Text,
            surface = DP.Surface, onSurface = DP.Text,
            secondary = DP.Accent2, surfaceVariant = DP.Card
        ),
        content = content
    )
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(DP.Card, DP.Surface)))
            .border(1.dp, DP.Accent.copy(alpha = .18f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(text.uppercase(), color = DP.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.6.sp, fontFamily = DP.font, modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
fun GradientButton(text: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DP.accentBrush)
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.Black)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = DP.font)
    }
}

@Composable
fun dpFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DP.Accent, unfocusedBorderColor = DP.Accent.copy(alpha = .25f),
    focusedLabelColor = DP.Accent, unfocusedLabelColor = DP.Sub,
    cursorColor = DP.Accent, focusedTextColor = DP.Text, unfocusedTextColor = DP.Text
)
