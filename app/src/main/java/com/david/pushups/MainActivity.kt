package com.david.pushups

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min

private val Gold = Color(0xFFFFC45C)
private val GoldBright = Color(0xFFFFD77A)
private val Bg = Color(0xFF090A0D)
private val Panel = Color(0xFF121419)
private val Muted = Color(0xFF777B84)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9,10,13)
        window.navigationBarColor = android.graphics.Color.rgb(9,10,13)
        setContent { PushupsApp() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PushupsApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pushups", 0) }
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    var values by remember {
        mutableStateOf(prefs.all.filterKeys { it.startsWith("d_") }.mapNotNull { (k,v) ->
            runCatching { LocalDate.parse(k.removePrefix("d_")) to (v as Int) }.getOrNull()
        }.toMap())
    }
    fun save(date: LocalDate, count: Int) {
        values = values + (date to count)
        prefs.edit().putInt("d_$date", count).apply()
    }
    val haptic = LocalHapticFeedback.current
    val count = values[selected] ?: 0
    var celebrating by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    var resetProgress by remember { mutableFloatStateOf(0f) }
    val resetTransition = rememberInfiniteTransition(label = "reset")
    val glow by animateFloatAsState(if (count >= 50) 1f else (count / 50f), tween(450), label = "glow")
    val completedDays = values.filterValues { it >= 50 }.keys
    val currentStreak = remember(completedDays) {
        var d = today
        if (d !in completedDays) d = d.minusDays(1)
        var n = 0
        while (d in completedDays) { n++; d = d.minusDays(1) }
        n
    }
    val bestStreak = remember(completedDays) {
        var best = 0; var run = 0; var prev: LocalDate? = null
        completedDays.sorted().forEach { d -> run = if (prev?.plusDays(1) == d) run + 1 else 1; best = maxOf(best, run); prev = d }
        best
    }
    LaunchedEffect(count) { if (count == 50) { celebrating = true; delay(1400); celebrating = false } }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Gold)) {
        Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(horizontal = 17.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("⚙", color = Color(0xFFB8BBC2), fontSize = 24.sp, modifier = Modifier.padding(end = 4.dp))
            }
            Spacer(Modifier.height(22.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF17191F), Color(0xFF101216)))).padding(15.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.combinedClickable(onClick = { month = month.minusMonths(1) }).padding(horizontal = 8.dp))
                    Text(month.month.getDisplayName(TextStyle.FULL, Locale.FRENCH).replaceFirstChar { it.titlecase(Locale.FRENCH) } + " " + month.year, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Text("›", color = Color.White, fontSize = 34.sp, modifier = Modifier.combinedClickable(onClick = { month = month.plusMonths(1) }).padding(horizontal = 8.dp))
                }
                Spacer(Modifier.height(13.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("L","M","M","J","V","S","D").forEach { Text(it, color = Color(0xFFB9BBC1), fontSize = 13.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center) }
                }
                Spacer(Modifier.height(12.dp))
                val firstOffset = (month.atDay(1).dayOfWeek.value - 1)
                val cells = List(firstOffset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
                LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.heightIn(max = 410.dp), userScrollEnabled = false, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(cells) { date ->
                        if (date == null) Spacer(Modifier.aspectRatio(1f)) else {
                            val v = values[date] ?: 0
                            val isSelected = date == selected
                            Box(Modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
                                DayOrb(date.dayOfMonth, v, isSelected, date == today, Modifier.fillMaxSize(), onTap = { selected = date; save(date, v + 10); haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }, onReset = { selected = date; save(date, 0); haptic.performHapticFeedback(HapticFeedbackType.LongPress) })
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF17191F), Color(0xFF211D18)))).padding(vertical = 17.dp, horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔥", fontSize = 25.sp); Text("Série actuelle", color = Color.LightGray, fontSize = 12.sp); Text("$currentStreak jours", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(Modifier.width(1.dp).height(42.dp).background(Color(0xFF34363C)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("◎", color = Gold, fontSize = 27.sp); Text("Meilleure série", color = Color.LightGray, fontSize = 12.sp); Text("$bestStreak jours", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.weight(1f))
            // The selected day's interactive orb is intentionally shown as a compact bottom action.
            Row(Modifier.fillMaxWidth().padding(bottom = 13.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("${selected.dayOfMonth} ${selected.month.getDisplayName(TextStyle.SHORT, Locale.FRENCH)}", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.width(16.dp))
                Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) {
                    DayOrb(count, count, true, selected == today, Modifier.fillMaxSize(), isAction = true,
                        onTap = { save(selected, count + 10); haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
                        onReset = { save(selected, 0); haptic.performHapticFeedback(HapticFeedbackType.LongPress) })
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("$count pushups", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (count >= 50) "Objectif atteint !" else "Toucher pour +10", color = if (count >= 50) Gold else Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayOrb(day: Int, value: Int, selected: Boolean, today: Boolean, modifier: Modifier = Modifier, isAction: Boolean = false, onTap: () -> Unit = {}, onReset: () -> Unit = {}) {
    var holding by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(holding) {
        if (holding) {
            progress = 0f
            val start = System.currentTimeMillis()
            while (holding && progress < 1f) { progress = ((System.currentTimeMillis() - start) / 3000f).coerceIn(0f,1f); delay(16) }
            if (progress >= 1f) { onReset(); holding = false }
        } else progress = 0f
    }
    val fraction = (value / 50f).coerceIn(0f,1f)
    val goldAlpha = if (value >= 50) 1f else (0.12f + fraction * 0.78f)
    val infinite = rememberInfiniteTransition(label = "shine")
    val shimmer by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "shimmer")
    Box(modifier
        .clip(CircleShape)
        .background(if (value >= 50) Color(0xFF292015) else Color(0xFF17191E))
        .border(if (selected || value > 0) (if (selected) 1.8.dp else 1.dp) else 1.dp, if (value > 0) Gold.copy(alpha = goldAlpha) else Color(0xFF30333A), CircleShape)
        .combinedClickable(onClick = onTap, onLongClick = { holding = true })
        .padding(2.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(2.dp)) {
            if (value > 0) {
                drawArc(brush = Brush.sweepGradient(listOf(Gold.copy(alpha=.15f), GoldBright, Color(0xFFFFA72E), GoldBright)), startAngle = -90f, sweepAngle = 360f * fraction, useCenter = false, style = Stroke(width = size.minDimension * .065f, cap = StrokeCap.Round))
                if (value >= 50) {
                    repeat(8) { i ->
                        val a = Math.toRadians((shimmer + i * 45.0)); val r = size.minDimension * .43f
                        val p = Offset(center.x + kotlin.math.cos(a).toFloat()*r, center.y + kotlin.math.sin(a).toFloat()*r)
                        drawCircle(GoldBright.copy(alpha=.65f), radius=size.minDimension*.018f, center=p)
                    }
                }
            }
            if (holding) drawArc(GoldBright, -90f, progress*360f, false, style=Stroke(width=size.minDimension*.09f, cap=StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (!isAction) Text(day.toString(), color = if (selected) Color.White.copy(alpha=.9f) else Color(0xFFB9BBC1), fontSize = 12.sp)
            Text(if (isAction) value.toString() else if (value >= 50) "✓" else if (value > 0) value.toString() else "", color = if (value > 0) GoldBright else Color.White, fontSize = if (isAction) 22.sp else 14.sp, fontWeight = FontWeight.SemiBold)
            if (holding) Text("${(3 - progress*3).toInt()+1}", color = GoldBright, fontSize = 9.sp)
        }
    }
}
