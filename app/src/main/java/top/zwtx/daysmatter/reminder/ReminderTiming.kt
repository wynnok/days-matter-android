package top.zwtx.daysmatter.reminder

import top.zwtx.daysmatter.data.Event
import top.zwtx.daysmatter.data.LocalReminder
import top.zwtx.daysmatter.data.normalizeAdvanceDays
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed interface ReminderTiming {
  data class Upcoming(val timestamp: Long) : ReminderTiming
  data object NeedsSync : ReminderTiming
  data object Passed : ReminderTiming
  data object Invalid : ReminderTiming
}

fun reminderTiming(event: Event, preference: LocalReminder, now: Instant = Instant.now()): ReminderTiming {
  val zone = ZoneId.of("Asia/Shanghai")
  val localNow = now.atZone(zone)
  val today = localNow.toLocalDate()
  val dates = event.reminderDates.ifEmpty { listOfNotNull(event.nextOccurrence) }
    .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
    .filter { event.repeatType == 0 || !it.isBefore(today) }
    .sorted()
  if (dates.isEmpty()) return ReminderTiming.NeedsSync

  val offsets = normalizeAdvanceDays(preference.advanceDays) ?: return ReminderTiming.Invalid
  val time = runCatching { LocalTime.parse(preference.time) }.getOrNull() ?: return ReminderTiming.Invalid
  val earliestDate = today.plusDays(if (time > localNow.toLocalTime()) 0 else 1)
  val reminderDate = offsets.mapNotNull { days ->
    val earliestOccurrence = earliestDate.plusDays(days.toLong())
    val match = dates.binarySearch(earliestOccurrence)
    val index = if (match >= 0) match else -match - 1
    dates.getOrNull(index)?.minusDays(days.toLong())
  }.minOrNull() ?: return ReminderTiming.Passed
  return ReminderTiming.Upcoming(reminderDate.atTime(time).atZone(zone).toInstant().toEpochMilli())
}

fun ReminderTiming.label(): String = when (this) {
  is ReminderTiming.Upcoming -> "下一次已知提醒：" + Instant.ofEpochMilli(timestamp).atZone(ZoneId.of("Asia/Shanghai"))
    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "（东八区）"
  ReminderTiming.NeedsSync -> "发生日期待同步，请联网确认下一次日期"
  ReminderTiming.Passed -> "本次提醒时间已过，无法据此判断之前是否送达"
  ReminderTiming.Invalid -> "提醒参数无效，请重新配置"
}
