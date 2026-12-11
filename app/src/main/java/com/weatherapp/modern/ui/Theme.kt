package com.weatherapp.modern.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgTop = Color(0xFFF7EFE3)
val Bg = Color(0xFFFDF9F2)
val Card = Color(0xFFFFFDF9)
val CardSoft = Color(0xFFF1E4D1)
val Accent = Color(0xFF8A5A3B)
val AccentSoft = Color(0xFFD9C0A2)
val TextMain = Color(0xFF3A2A1F)
val TextDim = Color(0xFF8C7663)
val OnAccent = Color(0xFFFFFAF1)

@Composable
fun WeatherBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, Bg, Bg)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentSoft.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(size.width * 0.82f, 0f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.82f, 0f)
            )
        }
        content()
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier) {
    Text(
        "MUGUNGHWA",
        color = Accent,
        fontSize = 10.sp,
        letterSpacing = 3.4.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.dp, CardSoft, RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(
            value,
            color = TextMain,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(2.dp))
        Text(label, color = TextDim, fontSize = 10.sp)
    }
}

@Composable
fun Pill(text: String) {
    Text(
        text,
        color = Accent,
        fontSize = 10.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(CardSoft.copy(alpha = 0.7f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun RoundButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text,
        color = OnAccent,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp)
    )
}

@Composable
fun IconCircle(
    icon: ImageVector,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    iconSize: Dp = 18.dp
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(Card)
            .border(1.dp, CardSoft, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = TextMain,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

@Composable
fun WeatherHero(icon: ImageVector, temp: String, label: String, subtitle: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(136.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top) {
            Text(temp, color = TextMain, fontSize = 80.sp, fontWeight = FontWeight.Bold)
            Text(
                "°",
                color = TextDim,
                fontSize = 34.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        Text(label, color = TextMain, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = TextDim, fontSize = 11.sp)
    }
}
