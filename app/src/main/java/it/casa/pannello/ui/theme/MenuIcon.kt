package it.casa.pannello.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import it.casa.pannello.ui.weather.WeatherIcon
import it.casa.pannello.weather.IconKind

enum class MenuIconKind { CAMERA, ACCOUNT, WEATHER, QUALITY, PHONE, INFO, UPDATE }

/** Icone del menu disegnate dall'app (stesso stile pulito delle icone meteo). */
@Composable
fun MenuIcon(kind: MenuIconKind, size: Dp, modifier: Modifier = Modifier) {
    if (kind == MenuIconKind.WEATHER) {
        WeatherIcon(IconKind.SUN_CLOUD, size, modifier)
        return
    }
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val c = Sage.Deeper
        val white = Color.White.copy(alpha = 0.92f)
        when (kind) {
            MenuIconKind.CAMERA -> {
                drawRoundRect(c, Offset(s * 0.08f, s * 0.28f), Size(s * 0.60f, s * 0.46f), CornerRadius(s * 0.10f))
                drawPath(Path().apply {
                    moveTo(s * 0.72f, s * 0.47f); lineTo(s * 0.93f, s * 0.33f); lineTo(s * 0.93f, s * 0.69f); lineTo(s * 0.72f, s * 0.55f); close()
                }, c)
                drawCircle(white, s * 0.10f, Offset(s * 0.38f, s * 0.51f))
            }
            MenuIconKind.ACCOUNT -> {
                drawCircle(c, s * 0.19f, Offset(s * 0.5f, s * 0.32f))
                drawArc(c, 180f, 180f, true, Offset(s * 0.16f, s * 0.58f), Size(s * 0.68f, s * 0.60f))
            }
            MenuIconKind.QUALITY -> {
                listOf(0.28f to 0.34f, 0.50f to 0.68f, 0.72f to 0.46f).forEach { (y, x) ->
                    drawLine(c, Offset(s * 0.14f, s * y), Offset(s * 0.86f, s * y), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
                    drawCircle(white, s * 0.10f, Offset(s * x, s * y))
                    drawCircle(c, s * 0.10f, Offset(s * x, s * y), style = Stroke(s * 0.05f))
                }
            }
            MenuIconKind.PHONE -> {
                drawRoundRect(c, Offset(s * 0.28f, s * 0.08f), Size(s * 0.44f, s * 0.84f), CornerRadius(s * 0.09f))
                drawRoundRect(white, Offset(s * 0.34f, s * 0.16f), Size(s * 0.32f, s * 0.56f), CornerRadius(s * 0.03f))
                drawCircle(white, s * 0.035f, Offset(s * 0.5f, s * 0.82f))
            }
            MenuIconKind.INFO -> {
                drawCircle(c, s * 0.42f, center)
                drawCircle(white, s * 0.045f, Offset(s * 0.5f, s * 0.30f))
                drawRoundRect(white, Offset(s * 0.465f, s * 0.42f), Size(s * 0.07f, s * 0.30f), CornerRadius(s * 0.03f))
            }
            MenuIconKind.UPDATE -> {
                drawCircle(c, s * 0.42f, center)
                drawLine(white, Offset(s * 0.5f, s * 0.72f), Offset(s * 0.5f, s * 0.32f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
                drawLine(white, Offset(s * 0.34f, s * 0.47f), Offset(s * 0.5f, s * 0.31f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
                drawLine(white, Offset(s * 0.66f, s * 0.47f), Offset(s * 0.5f, s * 0.31f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
            }
            MenuIconKind.WEATHER -> Unit
        }
    }
}
