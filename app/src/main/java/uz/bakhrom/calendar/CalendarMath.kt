package uz.bakhrom.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.IsoFields
import java.util.Locale

/** Hafta dushanbadan boshlanadi. */
val WEEK_DAYS: List<DayOfWeek> = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
)

/** [YearMonth] ni bitta Int ga siqadi — rememberSaveable uchun qulay. */
fun YearMonth.toIndex(): Int = year * 12 + (monthValue - 1)

fun yearMonthOf(index: Int): YearMonth = YearMonth.of(index / 12, index % 12 + 1)

/**
 * Oy katakchalari: oldingi/keyingi oy kunlari bilan to'ldirilgan, har doim
 * 7 ga karrali. Grid shakli o'zgarib ketmasligi uchun oxirigacha to'ldiriladi.
 */
fun monthCells(month: YearMonth): List<LocalDate> {
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val start = first.minusDays(lead.toLong())
    val total = ((lead + month.lengthOfMonth() + 6) / 7) * 7
    return List(total) { start.plusDays(it.toLong()) }
}

fun DayOfWeek.shortLabel(locale: Locale = Locale.getDefault()): String =
    getDisplayName(TextStyle.SHORT, locale)

fun YearMonth.title(locale: Locale = Locale.getDefault()): String =
    "${month.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.titlecase(locale) }} $year"

fun LocalDate.fullLabel(locale: Locale = Locale.getDefault()): String =
    "$dayOfMonth ${month.getDisplayName(TextStyle.FULL, locale)} $year, " +
        dayOfWeek.getDisplayName(TextStyle.FULL, locale)

/** Tanlangan kun bugundan qancha uzoqligini so'z bilan aytadi. */
fun relativeLabel(date: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days == 0L -> "Bugun"
        days == 1L -> "Ertaga"
        days == -1L -> "Kecha"
        days > 0 -> "$days kundan keyin"
        else -> "${-days} kun oldin"
    }
}

/** ISO bo'yicha yilning nechanchi haftasi. */
fun LocalDate.weekOfYear(): Int = get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)

/** Yil oxirigacha qolgan kunlar. */
fun LocalDate.daysLeftInYear(): Int = lengthOfYear() - dayOfYear
