package com.weatherapp.modern.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class Place(
    val name: String,
    val country: String,
    val admin: String,
    val lat: Double,
    val lon: Double
)

data class Current(
    val temp: Int,
    val feels: Int,
    val humidity: Int,
    val wind: Int,
    val rain: Int,
    val code: Int,
    val isDay: Boolean,
    val sunrise: String,
    val sunset: String
)

data class Hour(
    val label: String,
    val temp: Int,
    val code: Int,
    val rain: Int
)

data class Day(
    val label: String,
    val dateLabel: String,
    val code: Int,
    val tempMax: Int,
    val tempMin: Int,
    val rain: Int,
    val wind: Int,
    val uv: Int
)

data class Forecast(
    val current: Current,
    val hours: List<Hour>,
    val days: List<Day>
)

object WeatherCode {
    fun label(code: Int): String = when (code) {
        0 -> "Despejado"
        1 -> "Casi despejado"
        2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        56, 57 -> "Llovizna helada"
        61 -> "Lluvia ligera"
        63 -> "Lluvia"
        65 -> "Lluvia fuerte"
        66, 67 -> "Lluvia helada"
        71, 73, 75 -> "Nieve"
        77 -> "Nieve granulada"
        80, 81 -> "Chubascos"
        82 -> "Chubascos fuertes"
        85, 86 -> "Nieve fuerte"
        95 -> "Tormenta"
        96, 99 -> "Tormenta con granizo"
        else -> "Sin datos"
    }
}

object WeatherApi {
    private const val BASE = "https://api.open-meteo.com/v1/forecast"
    private const val GEO = "https://geocoding-api.open-meteo.com/v1/search"

    private val weekdays = arrayOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")

    fun forecast(lat: Double, lon: Double): Forecast {
        val url = "$BASE?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,is_day," +
            "weather_code,wind_speed_10m,precipitation_probability" +
            "&hourly=temperature_2m,weather_code,precipitation_probability" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,wind_speed_10m_max,uv_index_max,sunrise,sunset" +
            "&timezone=auto&forecast_days=7"

        val json = JSONObject(get(url))
        val cur = json.getJSONObject("current")
        val daily = json.getJSONObject("daily")

        val current = Current(
            temp = cur.getDouble("temperature_2m").roundToInt(),
            feels = cur.getDouble("apparent_temperature").roundToInt(),
            humidity = cur.getInt("relative_humidity_2m"),
            wind = cur.getDouble("wind_speed_10m").roundToInt(),
            rain = cur.optInt("precipitation_probability", 0),
            code = cur.getInt("weather_code"),
            isDay = cur.optInt("is_day", 1) == 1,
            sunrise = daily.getJSONArray("sunrise").getString(0).substring(11, 16),
            sunset = daily.getJSONArray("sunset").getString(0).substring(11, 16)
        )

        val h = json.getJSONObject("hourly")
        val hTimes = h.getJSONArray("time")
        val hTemps = h.getJSONArray("temperature_2m")
        val hCodes = h.getJSONArray("weather_code")
        val hRain = h.getJSONArray("precipitation_probability")

        val currentHour = cur.getString("time").take(13)
        var start = 0
        for (i in 0 until hTimes.length()) {
            if (hTimes.getString(i).take(13) >= currentHour) {
                start = i
                break
            }
        }

        val hours = mutableListOf<Hour>()
        val end = minOf(start + 24, hTimes.length())
        for (i in start until end) {
            val time = hTimes.getString(i)
            val hour = time.substring(11, 13).toInt()
            hours.add(
                Hour(
                    label = if (i == start) "Ahora" else String.format(Locale.US, "%02d:00", hour),
                    temp = hTemps.getDouble(i).roundToInt(),
                    code = hCodes.getInt(i),
                    rain = hRain.percent(i, 0)
                )
            )
        }

        val dates = daily.getJSONArray("time")
        val dCodes = daily.getJSONArray("weather_code")
        val dMax = daily.getJSONArray("temperature_2m_max")
        val dMin = daily.getJSONArray("temperature_2m_min")
        val dRain = daily.getJSONArray("precipitation_probability_max")
        val dWind = daily.getJSONArray("wind_speed_10m_max")
        val dUv = daily.getJSONArray("uv_index_max")

        val days = mutableListOf<Day>()
        for (i in 0 until minOf(7, dates.length())) {
            val date = dates.getString(i)
            val label = when (i) {
                0 -> "Hoy"
                1 -> "Mañana"
                else -> weekday(date)
            }
            days.add(
                Day(
                    label = label,
                    dateLabel = date.substring(8, 10) + "/" + date.substring(5, 7),
                    code = dCodes.getInt(i),
                    tempMax = dMax.getDouble(i).roundToInt(),
                    tempMin = dMin.getDouble(i).roundToInt(),
                    rain = dRain.percent(i, 0),
                    wind = dWind.getDouble(i).roundToInt(),
                    uv = dUv.getDouble(i).roundToInt()
                )
            )
        }

        return Forecast(current = current, hours = hours, days = days)
    }

    fun searchPlaces(query: String): List<Place> {
        val url = "$GEO?name=" + URLEncoder.encode(query, "UTF-8") +
            "&count=6&language=es&format=json"
        val json = JSONObject(get(url))
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            Place(
                name = o.getString("name"),
                country = o.optString("country", ""),
                admin = o.optString("admin1", ""),
                lat = o.getDouble("latitude"),
                lon = o.getDouble("longitude")
            )
        }
    }

    private fun weekday(date: String): String {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = fmt.parse(date) ?: return date
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = parsed }
            weekdays[cal.get(Calendar.DAY_OF_WEEK) - 1]
        } catch (e: Exception) {
            date
        }
    }

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        conn.requestMethod = "GET"
        conn.setRequestProperty("Accept", "application/json")
        try {
            if (conn.responseCode !in 200..299) error("HTTP " + conn.responseCode)
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun JSONArray.percent(index: Int, fallback: Int): Int {
        if (isNull(index)) return fallback
        return getDouble(index).roundToInt()
    }
}
