package top.zwtx.daysmatter.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import top.zwtx.daysmatter.data.Event
import top.zwtx.daysmatter.data.LocalReminder
import top.zwtx.daysmatter.data.LocalStore
import top.zwtx.daysmatter.data.Snapshot
import java.time.Instant

internal const val REMINDER_TRIGGER_AT = "reminder_trigger_at"

class ReminderScheduler(private val context: Context, private val store: LocalStore) {
  private val alarms = context.getSystemService(AlarmManager::class.java)

  private fun pendingIntent(
    userId: Int, eventId: Int, event: Event? = null, triggerAt: Long = 0
  ): PendingIntent {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      data = Uri.parse("daysmatter://reminder/$userId/$eventId")
      if (event != null) {
        putExtra(REMINDER_TRIGGER_AT, triggerAt)
        putExtra("event_name", event.name)
        putExtra("event_id", event.id)
        putExtra("user_id", userId)
        putExtra("backend", top.zwtx.daysmatter.BuildConfig.API_BASE_URL.trimEnd('/'))
      }
    }
    return PendingIntent.getBroadcast(
      context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  fun cancel(userId: Int, eventId: Int) {
    alarms.cancel(pendingIntent(userId, eventId))
  }

  fun cancelAll(userId: Int) {
    store.reminderEventIds(userId).forEach { cancel(userId, it) }
  }

  fun reschedule(userId: Int, snapshot: Snapshot) {
    val currentIds = snapshot.events.mapTo(mutableSetOf()) { it.id }
    store.reminderEventIds(userId).forEach { id ->
      cancel(userId, id)
      if (id !in currentIds) store.removeLocalReminder(userId, id)
    }
    snapshot.events.forEach { event ->
      scheduleNext(userId, event, store.localReminder(userId, event.id))
    }
  }

  fun scheduleNext(userId: Int, event: Event, preference: LocalReminder, after: Instant = Instant.now()) {
    if (!preference.enabled) return
    val timing = reminderTiming(event, preference, after) as? ReminderTiming.Upcoming ?: return
    alarms.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP, timing.timestamp, pendingIntent(userId, event.id, event, timing.timestamp)
    )
  }
}
