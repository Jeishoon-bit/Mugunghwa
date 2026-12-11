package com.weatherapp.modern.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherapp.modern.data.Place
import com.weatherapp.modern.data.WeatherCode

@Composable
fun HomeScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectPlace: (Place) -> Unit,
    onOpenForecast: () -> Unit
) {
    if (state.searchOpen) {
        SearchScreen(state, onCloseSearch, onQueryChange, onSelectPlace)
        return
    }

    Box(Modifier.fillMaxSize()) {
        val forecast = state.forecast
        when {
            forecast == null && state.loading -> {
                CircularProgressIndicator(
                    color = Accent,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            forecast == null -> {
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Wi.Cloud,
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(104.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        state.error ?: "Sin datos",
                        color = TextDim,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    RoundButton("Reintentar", onClick = onRefresh)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenSearch)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, null, tint = Accent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Buscar ciudad", color = Accent, fontSize = 12.sp)
                    }
                }
            }

            else -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Header(
                        city = state.place?.name ?: "",
                        updatedAt = state.updatedAt,
                        refreshing = state.refreshing,
                        onRefresh = onRefresh,
                        onOpenSearch = onOpenSearch
                    )

                    Spacer(Modifier.height(22.dp))

                    WeatherHero(
                        icon = Wi.forCode(forecast.current.code, forecast.current.isDay),
                        temp = "${forecast.current.temp}",
                        label = WeatherCode.label(forecast.current.code),
                        subtitle = "Sensación ${forecast.current.feels}°  ·  ${forecast.current.sunrise} — ${forecast.current.sunset}"
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Viento", "${forecast.current.wind} km/h", Modifier.weight(1f), Wi.Wind)
                        StatCard("Humedad", "${forecast.current.humidity}%", Modifier.weight(1f), Wi.Drop)
                        StatCard("Lluvia", "${forecast.current.rain}%", Modifier.weight(1f), Wi.Umbrella)
                    }

                    Spacer(Modifier.height(26.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionTitle("Hoy")
                        Spacer(Modifier.weight(1f))
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CardSoft.copy(alpha = 0.6f))
                                .clickable(onClick = onOpenForecast)
                                .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("7 días", color = Accent, fontSize = 11.sp)
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                null,
                                tint = Accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(forecast.hours) { hour ->
                            val active = hour.label == "Ahora"
                            Column(
                                Modifier
                                    .width(70.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (active) CardSoft.copy(alpha = 0.75f) else Card)
                                    .border(
                                        if (active) 1.4.dp else 1.dp,
                                        if (active) Accent else CardSoft,
                                        RoundedCornerShape(22.dp)
                                    )
                                    .padding(vertical = 13.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    hour.label,
                                    color = if (active) Accent else TextDim,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                )
                                Spacer(Modifier.height(7.dp))
                                Icon(
                                    Wi.forCode(hour.code),
                                    null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.height(7.dp))
                                Text(
                                    "${hour.temp}°",
                                    color = TextMain,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${hour.rain}%",
                                    color = if (active) Accent else TextDim,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    if (state.error != null) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Card)
                                .border(1.dp, CardSoft, RoundedCornerShape(16.dp))
                                .clickable(onClick = onRefresh)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Warning, null, tint = Accent, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(state.error, color = TextDim, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.verticalGradient(listOf(Card, CardSoft.copy(alpha = 0.45f))))
                            .border(1.dp, CardSoft, RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenForecast)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionTitle("Próximos días")
                            Spacer(Modifier.weight(1f))
                            Text("Ver 7 días", color = Accent, fontSize = 11.sp)
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                null,
                                tint = Accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            forecast.days.drop(1).forEach { day ->
                                Column(
                                    Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(day.label, color = TextDim, fontSize = 9.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Icon(
                                        Wi.forCode(day.code),
                                        null,
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text("${day.tempMax}°", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${day.tempMin}°", color = TextDim, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun Header(
    city: String,
    updatedAt: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            BrandMark()
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Place,
                    null,
                    tint = Accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    city,
                    color = TextMain,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(7.dp))
            Pill(if (refreshing) "Actualizando…" else "Actualizado $updatedAt")
        }
        Spacer(Modifier.width(10.dp))
        IconCircle(Icons.Filled.Refresh, onRefresh)
        Spacer(Modifier.width(8.dp))
        IconCircle(Icons.Filled.Search, onOpenSearch)
    }
}

@Composable
private fun SearchScreen(
    state: WeatherUiState,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelect: (Place) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(Icons.AutoMirrored.Filled.ArrowBack, onClose, size = 38.dp, iconSize = 17.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                BrandMark()
                Spacer(Modifier.height(4.dp))
                Text(
                    "Buscar ciudad",
                    color = TextMain,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Escribe una ciudad…", color = TextDim, fontSize = 14.sp) },
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Filled.Search, null, tint = TextDim, modifier = Modifier.size(17.dp))
            },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = CardSoft,
                focusedContainerColor = Card,
                unfocusedContainerColor = Card,
                cursorColor = Accent,
                focusedTextColor = TextMain,
                unfocusedTextColor = TextMain
            )
        )

        Spacer(Modifier.height(16.dp))

        if (state.searchLoading) {
            CircularProgressIndicator(
                color = Accent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
        }

        if (state.results.isEmpty() && state.query.trim().length >= 2 && !state.searchLoading) {
            Text("Sin resultados", color = TextDim, fontSize = 13.sp)
        }

        LazyColumn(Modifier.fillMaxWidth()) {
            items(state.results) { place ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(place) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CardSoft.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Place,
                            null,
                            tint = Accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(place.name, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        val sub = listOf(place.admin, place.country)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                        if (sub.isNotEmpty()) {
                            Text(sub, color = TextDim, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
