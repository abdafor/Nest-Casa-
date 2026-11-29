package it.casa.pannello.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.casa.pannello.ui.theme.Corners
import it.casa.pannello.ui.theme.FocusGuard
import it.casa.pannello.ui.theme.GlassButton
import it.casa.pannello.ui.theme.GlassFocusable
import it.casa.pannello.ui.theme.GlassPanel
import it.casa.pannello.ui.theme.Sage
import it.casa.pannello.ui.theme.Txt
import it.casa.pannello.ui.weather.DropIcon
import it.casa.pannello.ui.weather.LocalScenePalette
import it.casa.pannello.ui.weather.WeatherIcon
import it.casa.pannello.weather.WeatherData
import it.casa.pannello.weather.WeatherUi

/** Dettagli in testo semplice (niente emoji: stesso stile pulito del resto dell'app). */
private fun details(w: WeatherData): List<String> = buildList {
    add("Percepita ${w.feels}°")
    add("Min ${w.min}°  ·  Max ${w.max}°")
    w.rainPercent?.let { add("Pioggia $it%") }
    add("Vento ${w.windKmh} km/h")
    add("Alba ${w.sunrise}")
    add("Tramonto ${w.sunset}")
}

/**
 * Meteo a schermo intero, sullo stesso sfondo animato della home: situazione attuale con
 * dettagli, prossime 24 ore (scorri con ◀ ▶) e prossimi 5 giorni. Tutto entra nello schermo,
 * senza tagli né scorrimenti verticali. Indietro = home.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeatherScreen(weather: WeatherUi, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val first = remember { FocusRequester() }
    val pal = LocalScenePalette.current
    val data = (weather as? WeatherUi.Ok)?.data

    FocusGuard(first, Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val k = maxWidth.value / 1920f
            fun d(x: Float): Dp = (x * k).dp
            val tile = RoundedCornerShape(d(36f))
            val label = Modifier.padding(start = d(18f))

            Column(Modifier.fillMaxSize().padding(horizontal = d(96f), vertical = d(40f))) {
                if (data == null) {
                    Txt(
                        if (weather is WeatherUi.Loading) "Meteo in caricamento…" else "Meteo non disponibile",
                        (64f * k).sp, color = pal.text, weight = FontWeight.W200, ellipsis = false,
                    )
                    Spacer(Modifier.height(d(30f)))
                    GlassButton("‹  Indietro", onBack, focusRequester = first)
                } else {
                    // ---- adesso ----
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        WeatherIcon(data.icon, d(150f))
                        Spacer(Modifier.width(d(10f)))
                        Txt(
                            "${data.temp}°", (150f * k).sp, color = pal.text, weight = FontWeight.W200, maxLines = 1,
                            ellipsis = false, wrap = false, letterSpacing = (-5f * k).sp, lineHeight = (160f * k).sp,
                        )
                        Spacer(Modifier.width(d(44f)))
                        Column(Modifier.weight(1f)) {
                            Txt("${data.description} · ${data.place}", (48f * k).sp, color = pal.text, weight = FontWeight.Medium, ellipsis = false)
                            Spacer(Modifier.height(d(10f)))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(d(14f)),
                                verticalArrangement = Arrangement.spacedBy(d(12f)),
                            ) {
                                details(data).forEach {
                                    GlassPanel(shape = Corners.Pill) {
                                        Txt(it, (26f * k).sp, Modifier.padding(horizontal = d(24f), vertical = d(10f)), ellipsis = false, wrap = false)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(d(18f)))

                    // ---- prossime ore ----
                    Txt("PROSSIME ORE", (22f * k).sp, label, color = pal.soft, weight = FontWeight.Medium, ellipsis = false, wrap = false, letterSpacing = (3f * k).sp)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().height(d(236f)),
                        horizontalArrangement = Arrangement.spacedBy(d(20f)),
                        contentPadding = PaddingValues(horizontal = d(18f), vertical = d(18f)),
                    ) {
                        itemsIndexed(data.hours) { i, h ->
                            GlassFocusable({}, Modifier.width(d(150f)).fillMaxHeight(), tile, if (i == 0) first else null) {
                                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Txt(h.time, (24f * k).sp, color = Sage.InkSoft, weight = FontWeight.Medium, maxLines = 1, ellipsis = false, wrap = false)
                                    WeatherIcon(h.icon, d(64f))
                                    Txt("${h.temp}°", (36f * k).sp, weight = FontWeight.SemiBold, maxLines = 1, ellipsis = false, wrap = false)
                                    h.rain?.let {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            DropIcon(d(22f))
                                            Spacer(Modifier.width(d(4f)))
                                            Txt("$it%", (22f * k).sp, color = Sage.InkSoft, ellipsis = false, wrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ---- prossimi 5 giorni ----
                    Txt("PROSSIMI 5 GIORNI", (22f * k).sp, label, color = pal.soft, weight = FontWeight.Medium, ellipsis = false, wrap = false, letterSpacing = (3f * k).sp)
                    Row(
                        Modifier.fillMaxWidth().height(d(236f)).padding(horizontal = d(18f), vertical = d(18f)),
                        horizontalArrangement = Arrangement.spacedBy(d(20f)),
                    ) {
                        data.days.forEach { day ->
                            GlassFocusable({}, Modifier.weight(1f).fillMaxHeight(), tile) {
                                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Txt(day.label, (28f * k).sp, weight = FontWeight.SemiBold, maxLines = 1, ellipsis = false, align = TextAlign.Center)
                                    WeatherIcon(day.icon, d(70f))
                                    Txt("${day.min}° / ${day.max}°", (30f * k).sp, weight = FontWeight.SemiBold, maxLines = 1, ellipsis = false, wrap = false)
                                    day.rain?.let {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            DropIcon(d(22f))
                                            Spacer(Modifier.width(d(4f)))
                                            Txt("$it%", (22f * k).sp, color = Sage.InkSoft, ellipsis = false, wrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    GlassButton("‹  Indietro", onBack, Modifier.padding(start = d(18f)))
                }
            }
        }
    }
}
