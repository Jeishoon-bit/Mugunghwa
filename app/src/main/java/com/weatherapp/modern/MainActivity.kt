package com.weatherapp.modern

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatherapp.modern.ui.Accent
import com.weatherapp.modern.ui.Bg
import com.weatherapp.modern.ui.Card
import com.weatherapp.modern.ui.CardSoft
import com.weatherapp.modern.ui.ForecastScreen
import com.weatherapp.modern.ui.HomeScreen
import com.weatherapp.modern.ui.OnAccent
import com.weatherapp.modern.ui.TextDim
import com.weatherapp.modern.ui.TextMain
import com.weatherapp.modern.ui.WeatherBackground
import com.weatherapp.modern.ui.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Accent,
                    background = Bg,
                    surface = Card,
                    surfaceVariant = CardSoft,
                    onSurface = TextMain,
                    onBackground = TextMain,
                    onPrimary = OnAccent,
                    outline = TextDim
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    val vm: WeatherViewModel = viewModel()
                    val state = vm.state
                    var showForecast by rememberSaveable { mutableStateOf(false) }

                    BackHandler(enabled = showForecast) { showForecast = false }

                    WeatherBackground {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(top = 8.dp, bottom = 10.dp)
                        ) {
                            if (showForecast && state.forecast != null) {
                                ForecastScreen(state = state, onBack = { showForecast = false })
                            } else {
                                HomeScreen(
                                    state = state,
                                    onRefresh = { vm.refresh() },
                                    onOpenSearch = { vm.openSearch() },
                                    onCloseSearch = { vm.closeSearch() },
                                    onQueryChange = { vm.onQueryChange(it) },
                                    onSelectPlace = { vm.selectPlace(it) },
                                    onOpenForecast = { showForecast = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
