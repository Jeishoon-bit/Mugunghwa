package com.weatherapp.modern.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherapp.modern.data.WeatherCode

@Composable
fun ForecastScreen(
    state: WeatherUiState,
    onBack: () -> Unit
) {
    val forecast = state.forecast ?: return
    var selected by remember { mutableIntStateOf(1) }
    val day = forecast.days.getOrNull(selected) ?: forecast.days.first()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(Icons.AutoMirrored.Filled.ArrowBack, onBack, size = 38.dp, iconSize = 17.dp)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BrandMark()
                Spacer(Modifier.height(3.dp))
                Text("7 días", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Card)
                    .border(1.dp, CardSoft, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Place, null, tint = Accent, modifier = Modifier.size(17.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        WeatherHero(
            icon = Wi.forCode(day.code),
            temp = "${day.tempMax}",
            label = WeatherCode.label(day.code),
            subtitle = "${day.label} · ${day.dateLabel}  ·  Mínima ${day.tempMin}°"
        )

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Viento", "${day.wind} km/h", Modifier.weight(1f), Wi.Wind)
            StatCard("Lluvia", "${day.rain}%", Modifier.weight(1f), Wi.Umbrella)
            StatCard("UV", "${day.uv}", Modifier.weight(1f), Wi.Sun)
        }

        Spacer(Modifier.height(26.dp))

        SectionTitle("Semana")
        Spacer(Modifier.height(12.dp))

        forecast.days.forEachIndexed { index, item ->
            val active = index == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) CardSoft.copy(alpha = 0.55f) else Card)
                    .border(
                        1.dp,
                        if (active) AccentSoft else CardSoft,
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { selected = index }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.label,
                    color = TextMain,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.width(62.dp)
                )
                Icon(
                    Wi.forCode(item.code),
                    null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    WeatherCode.label(item.code),
                    color = TextDim,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("${item.tempMax}°", color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Text("${item.tempMin}°", color = TextDim, fontSize = 12.sp)
            }
            Spacer(Modifier.height(7.dp))
        }

        Spacer(Modifier.height(20.dp))
    }
}
