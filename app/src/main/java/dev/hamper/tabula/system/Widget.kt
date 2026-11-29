package dev.hamper.tabula.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider as DayNight
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.hamper.tabula.MainActivity
import dev.hamper.tabula.data.dayWord
import dev.hamper.tabula.data.daysTo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import dev.hamper.tabula.store

// the app's look of 18. 11. (ui/Smer.kt C+, ui/Theme.kt Tmavy): its paper and ink, the deep green, the dark page
private val Bg = DayNight(day = Color(0xFFF3EEE3), night = Color(0xFF232B28))
private val Ink = DayNight(day = Color(0xFF161512), night = Color(0xFFEEEBE3))
private val Dim = DayNight(day = Color(0xFF5D564C), night = Color(0xFFB3BAB4))
private val Cta = DayNight(day = Color(0xFF1C6B4E), night = Color(0xFFD9E8DF))
private val OnCta = DayNight(day = Color(0xFFFFFDF8), night = Color(0xFF1E3A30))
private val Tint = DayNight(day = Color(0xFFD6EADF), night = Color(0xFF24382F))

private fun route(ctx: Context, r: String) = Intent(Intent.ACTION_VIEW, Uri.parse("tabula://$r"), ctx, MainActivity::class.java)

class TabulaWidget : GlanceAppWidget() {
    private var note = dev.hamper.tabula.screens.WidgetNote("", "", "", "domov")
    private var course = ""
    private var word = "testu"
    private var window = false
    private var over = false
    private var short = ""
    override val sizeMode = SizeMode.Responsive(setOf(DpSize(120.dp, 120.dp), DpSize(250.dp, 120.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val store = dev.hamper.tabula.Tabula.store(context)
        val days = daysTo(store.testDay())
        course = store.course.short
        word = store.course.test.word.gen
        // an exam without a day yet (LA1's skúška before its KOS terms): the count is to the exam period, not to the exam
        window = store.testWindow() != null
        over = store.testOver()
        short = store.course.test.short
        // the estimate and the problem as the home says them: a fact, not the day's plan (Teo, 28. 11.)
        note = dev.hamper.tabula.screens.widgetNote(store)
        provideContent { GlanceTheme { Body(context, days) } }
    }

    @Composable
    private fun Body(ctx: Context, days: Int) {
        val wide = LocalSize.current.width >= 240.dp
        Box(GlanceModifier.fillMaxSize().background(Bg).cornerRadius(26.dp).clickable(actionStartActivity(route(ctx, "domov"))).padding(16.dp)) {
            if (wide) Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(GlanceModifier.defaultWeight()) { Count(days) }
                Spacer(GlanceModifier.width(12.dp))
                Column(GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) { Next(ctx) }
            } else Column(GlanceModifier.fillMaxSize()) {
                Count(days)
                Spacer(GlanceModifier.defaultWeight())
                Text(note.value, style = TextStyle(color = Dim, fontSize = 13.sp), maxLines = 1)
            }
        }
    }

    @Composable
    private fun Count(days: Int) {
        // in the exam period itself (no day picked) there is nothing to count down to
        Text(when { over -> "Za tebou"; window && days <= 0 -> "skúškové"; else -> "$days ${dayWord(days)}" }, style = TextStyle(color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        Text(when { over -> "$short z $course"; window && days <= 0 -> "termín v KOS ($course)"; window -> "do skúškového ($course)"; else -> "do $word z $course" }, style = TextStyle(color = Dim, fontSize = 13.sp), maxLines = 1)
    }

    @Composable
    private fun Next(ctx: Context) {
        Text(note.label, style = TextStyle(color = Dim, fontSize = 13.sp), maxLines = 1)
        Text(note.value, style = TextStyle(color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium), maxLines = 2)
        Spacer(GlanceModifier.height(8.dp))
        Box(
            GlanceModifier.fillMaxWidth().height(48.dp).background(Cta).cornerRadius(16.dp).clickable(actionStartActivity(route(ctx, note.route))),
            contentAlignment = Alignment.Center,
        ) { Text(note.action, style = TextStyle(color = OnCta, fontSize = 15.sp, fontWeight = FontWeight.Bold)) }
    }
}

class TabulaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = TabulaWidget()
    companion object {
        fun refresh(ctx: Context) { CoroutineScope(Dispatchers.Default).launch { TabulaWidget().updateAll(ctx) } }
    }
}
