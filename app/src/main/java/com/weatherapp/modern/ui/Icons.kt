package com.weatherapp.modern.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.tan

val IconCloud = Color(0xFF4A3526)
val IconSun = Color(0xFFE39B2F)
val IconRain = Color(0xFF4F93D1)
val IconSnow = Color(0xFF6FA9CE)

private fun rad(deg: Float): Float = Math.toRadians(deg.toDouble()).toFloat()

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    val k = 0.5523f * r
    moveTo(cx, cy - r)
    curveTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
    curveTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
    curveTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
    curveTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
    close()
}

private fun PathBuilder.arc(cx: Float, cy: Float, r: Float, startDeg: Float, sweepDeg: Float) {
    val segments = max(1, ceil(abs(sweepDeg) / 90f).toInt())
    val step = sweepDeg / segments
    moveTo(cx + r * cos(rad(startDeg)), cy + r * sin(rad(startDeg)))
    for (i in 0 until segments) {
        val a0 = rad(startDeg + step * i)
        val a1 = rad(startDeg + step * (i + 1))
        val k = (4f / 3f) * tan((a1 - a0) / 4f) * r
        curveTo(
            cx + r * cos(a0) - k * sin(a0), cy + r * sin(a0) + k * cos(a0),
            cx + r * cos(a1) + k * sin(a1), cy + r * sin(a1) - k * cos(a1),
            cx + r * cos(a1), cy + r * sin(a1)
        )
    }
}

/** Nube de contorno, dibujada alrededor del punto (cx, cy) con escala s. */
private fun PathBuilder.cloud(cx: Float, cy: Float, s: Float) {
    fun x(v: Float) = cx + (v - 12.6f) * s
    fun y(v: Float) = cy + (v - 10.4f) * s
    moveTo(x(7.0f), y(16.6f))
    curveTo(x(4.6f), y(16.6f), x(2.7f), y(14.7f), x(2.7f), y(12.4f))
    curveTo(x(2.7f), y(10.3f), x(4.4f), y(8.6f), x(6.5f), y(8.4f))
    curveTo(x(7.3f), y(5.9f), x(9.6f), y(4.2f), x(12.3f), y(4.2f))
    curveTo(x(14.6f), y(4.2f), x(16.6f), y(5.4f), x(17.6f), y(7.2f))
    curveTo(x(20.4f), y(7.4f), x(22.5f), y(9.7f), x(22.5f), y(12.5f))
    curveTo(x(22.5f), y(14.8f), x(20.6f), y(16.6f), x(18.3f), y(16.6f))
    close()
}

private fun PathBuilder.line(x1: Float, y1: Float, x2: Float, y2: Float) {
    moveTo(x1, y1)
    lineTo(x2, y2)
}

private fun PathBuilder.wave(cx: Float, y: Float, half: Float) {
    val w = half / 2f
    moveTo(cx - half, y)
    curveTo(cx - w, y - 3.1f, cx - w, y + 3.1f, cx, y)
    curveTo(cx + w, y - 3.1f, cx + w, y + 3.1f, cx + half, y)
}

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(block).build()

private fun ImageVector.Builder.draw(
    color: Color,
    width: Float = 0f,
    fillColor: Color? = null,
    block: PathBuilder.() -> Unit
) {
    if (fillColor != null) {
        path(
            fill = SolidColor(fillColor),
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    } else {
        path(
            stroke = SolidColor(color),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }
}

private const val W = 1.7f

object Wi {

    /** Sol con rayos, en ámbar. */
    val Sun: ImageVector = icon("wi_sun") {
        draw(IconSun, W) { circle(12f, 12f, 4.5f) }
        draw(IconSun, W) {
            for (i in 0 until 8) {
                val a = rad(i * 45f)
                line(
                    12f + cos(a) * 6.9f, 12f + sin(a) * 6.9f,
                    12f + cos(a) * 9.4f, 12f + sin(a) * 9.4f
                )
            }
        }
    }

    /** Luna creciente, en ámbar. */
    val Moon: ImageVector = icon("wi_moon") {
        draw(IconSun, W) {
            moveTo(15.6f, 3.4f)
            curveTo(10.3f, 4.6f, 6.6f, 8.9f, 6.6f, 13.4f)
            curveTo(6.6f, 17.6f, 9.4f, 20.4f, 13.2f, 20.6f)
            curveTo(8.4f, 18.4f, 7.0f, 13.6f, 9.4f, 9.4f)
            curveTo(10.8f, 6.9f, 13.1f, 4.8f, 15.6f, 3.4f)
        }
    }

    /** Sol con nube. */
    val PartlySun: ImageVector = icon("wi_partly_sun") {
        draw(IconSun, W) { circle(8.2f, 6.8f, 3.2f) }
        draw(IconSun, W) {
            val rays = floatArrayOf(120f, 150f, 180f, 210f, 240f, 270f)
            for (d in rays) {
                val a = rad(d)
                line(
                    8.2f + cos(a) * 5.0f, 6.8f + sin(a) * 5.0f,
                    8.2f + cos(a) * 6.7f, 6.8f + sin(a) * 6.7f
                )
            }
        }
        draw(IconCloud, W) { cloud(14.6f, 16.4f, 0.76f) }
    }

    /** Nube y luna. */
    val PartlyMoon: ImageVector = icon("wi_partly_moon") {
        draw(IconSun, 1.5f) {
            moveTo(13.4f, 2.6f)
            curveTo(10.4f, 3.4f, 8.2f, 5.9f, 8.2f, 8.7f)
            curveTo(8.2f, 10.9f, 9.5f, 12.6f, 11.4f, 13.2f)
            curveTo(9.1f, 11.6f, 8.6f, 8.5f, 10.2f, 6.1f)
            curveTo(11.0f, 4.8f, 12.1f, 3.6f, 13.4f, 2.6f)
        }
        draw(IconCloud, W) { cloud(14.2f, 16.2f, 0.78f) }
    }

    val Cloud: ImageVector = icon("wi_cloud") {
        draw(IconCloud, W) { cloud(12f, 11.6f, 1f) }
    }

    /** Niebla: tres líneas onduladas. */
    val Fog: ImageVector = icon("wi_fog") {
        draw(IconCloud, 1.9f) {
            wave(12f, 7f, 8.4f)
            wave(12f, 12f, 9.6f)
            wave(12f, 17f, 7.4f)
        }
    }

    /** Llovizna: nube con gotas cortas. */
    val Drizzle: ImageVector = icon("wi_drizzle") {
        draw(IconCloud, W) { cloud(12f, 9.2f, 0.9f) }
        draw(IconRain, 1.6f) {
            line(8.9f, 15.6f, 8.5f, 17.4f)
            line(12.3f, 15.6f, 11.9f, 17.4f)
            line(15.7f, 15.6f, 15.3f, 17.4f)
            line(10.6f, 19.4f, 10.3f, 20.6f)
            line(14.0f, 19.4f, 13.7f, 20.6f)
        }
    }

    /** Lluvia: nube con gotas largas. */
    val Rain: ImageVector = icon("wi_rain") {
        draw(IconCloud, W) { cloud(12f, 8.6f, 0.9f) }
        draw(IconRain, 1.7f) {
            line(9.6f, 14.3f, 8.1f, 19.6f)
            line(13.4f, 14.3f, 11.9f, 19.6f)
            line(17.2f, 14.3f, 15.7f, 19.6f)
        }
    }

    /** Nieve: copo de seis brazos. */
    val Snow: ImageVector = icon("wi_snow") {
        draw(IconSnow, 1.5f) {
            for (i in 0 until 3) {
                val a = rad(90f + i * 60f)
                line(
                    12f + cos(a) * 8.2f, 12f + sin(a) * 8.2f,
                    12f - cos(a) * 8.2f, 12f - sin(a) * 8.2f
                )
            }
            for (i in 0 until 6) {
                val a = rad(90f + i * 60f)
                val bx = 12f + cos(a) * 5.6f
                val by = 12f + sin(a) * 5.6f
                for (side in floatArrayOf(-40f, 40f)) {
                    val b = rad(90f + i * 60f + side)
                    line(bx, by, 12f + cos(b) * 8.0f, 12f + sin(b) * 8.0f)
                }
            }
        }
    }

    /** Aguanieve: nube con gotas y copo. */
    val Sleet: ImageVector = icon("wi_sleet") {
        draw(IconCloud, W) { cloud(12f, 8.6f, 0.9f) }
        draw(IconRain, 1.7f) {
            line(9.6f, 14.4f, 8.2f, 19.6f)
            line(13.0f, 14.6f, 12.2f, 17.0f)
        }
        draw(IconSnow, 1.3f) {
            val cx = 16.6f
            val cy = 18.8f
            for (i in 0 until 3) {
                val a = rad(90f + i * 60f)
                line(
                    cx + cos(a) * 2.4f, cy + sin(a) * 2.4f,
                    cx - cos(a) * 2.4f, cy - sin(a) * 2.4f
                )
            }
        }
    }

    /** Tormenta: nube, rayo ámbar y lluvia. */
    val Storm: ImageVector = icon("wi_storm") {
        draw(IconCloud, W) { cloud(12f, 8.4f, 0.88f) }
        draw(IconRain, 1.6f) {
            line(8.9f, 14.6f, 7.9f, 18.4f)
            line(15.6f, 14.6f, 14.6f, 18.4f)
        }
        draw(IconSun, fillColor = IconSun) {
            moveTo(13.4f, 12.2f)
            lineTo(9.9f, 16.8f)
            lineTo(12.0f, 16.8f)
            lineTo(10.9f, 20.6f)
            lineTo(14.6f, 15.7f)
            lineTo(12.5f, 15.7f)
            lineTo(13.4f, 12.2f)
            close()
        }
    }

    /** Viento: tres líneas con gancho. */
    val Wind: ImageVector = icon("wi_wind") {
        draw(IconCloud, 1.8f) {
            line(3.4f, 7f, 13.4f, 7f)
            arc(13.4f, 9.2f, 2.2f, -90f, -180f)
            line(3.4f, 12.4f, 19.2f, 12.4f)
            arc(19.2f, 14.4f, 2f, -90f, -160f)
            line(6.4f, 17.8f, 14.6f, 17.8f)
        }
    }

    /** Gota, para la humedad. */
    val Drop: ImageVector = icon("wi_drop") {
        draw(IconRain, 1.6f) {
            moveTo(12f, 3.4f)
            curveTo(12f, 3.4f, 6.6f, 9.9f, 6.6f, 14.1f)
            curveTo(6.6f, 17.1f, 9f, 19.5f, 12f, 19.5f)
            curveTo(15f, 19.5f, 17.4f, 17.1f, 17.4f, 14.1f)
            curveTo(17.4f, 9.9f, 12f, 3.4f, 12f, 3.4f)
            close()
        }
    }

    /** Paraguas, para la lluvia. */
    val Umbrella: ImageVector = icon("wi_umbrella") {
        draw(IconRain, 1.6f) {
            moveTo(2.4f, 12.2f)
            curveTo(3.4f, 6.9f, 7.4f, 3.6f, 12f, 3.6f)
            curveTo(16.6f, 3.6f, 20.6f, 6.9f, 21.6f, 12.2f)
            curveTo(19.5f, 10.5f, 17.6f, 10.6f, 15.7f, 12.2f)
            curveTo(13.8f, 10.5f, 11.9f, 10.6f, 10f, 12.2f)
            curveTo(8.1f, 10.5f, 6.2f, 10.6f, 4.3f, 12.2f)
            close()
        }
        draw(IconCloud, 1.6f) {
            moveTo(12f, 12.2f)
            lineTo(12f, 18.1f)
            curveTo(12f, 20f, 14.6f, 20f, 14.6f, 18.4f)
        }
    }

    /** Sin datos. */
    val Unknown: ImageVector = icon("wi_unknown") {
        draw(IconCloud, W) { cloud(12f, 11.6f, 0.95f) }
        draw(IconCloud, 1.6f) {
            moveTo(10.2f, 10.4f)
            curveTo(10.4f, 9.0f, 11.6f, 8.2f, 12.8f, 8.4f)
            curveTo(14.1f, 8.6f, 14.8f, 9.8f, 14.5f, 10.9f)
            curveTo(14.2f, 12.0f, 12.8f, 12.1f, 12.8f, 13.6f)
        }
        draw(IconCloud, 2f) { line(12.8f, 15.3f, 12.9f, 15.4f) }
    }

    fun forCode(code: Int, isDay: Boolean = true): ImageVector = when (code) {
        0 -> if (isDay) Sun else Moon
        1, 2 -> if (isDay) PartlySun else PartlyMoon
        3 -> Cloud
        45, 48 -> Fog
        51, 53, 55, 56, 57 -> Drizzle
        61, 63, 65, 80, 81, 82 -> Rain
        71, 73, 75, 77 -> Snow
        66, 67, 85, 86 -> Sleet
        95, 96, 99 -> Storm
        else -> Unknown
    }
}
