package top.zwtx.daysmatter.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import top.zwtx.daysmatter.TestKeyStore
import top.zwtx.daysmatter.data.Event
import top.zwtx.daysmatter.data.LocalReminder
import top.zwtx.daysmatter.data.LocalStore
import top.zwtx.daysmatter.data.Session
import top.zwtx.daysmatter.data.Snapshot
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationRoutingTest {
  @get:Rule val keys = TestKeyStore()
  @Test fun eachActualNotificationOpensItsOwnAccountAndEvent() {
    val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    val store = LocalStore(context)
    store.saveSession(Session(7, "Test", "test@example.com", "synthetic-token"))
    val notifications = context.getSystemService(NotificationManager::class.java)
    for (id in listOf(11, 12)) {
      store.saveLocalReminder(7, id, LocalReminder(enabled = true))
      ReminderReceiver().onReceive(context, Intent().putExtra("event_id", id).putExtra("event_name", "Event $id")
        .putExtra("user_id", 7).putExtra("backend", top.zwtx.daysmatter.BuildConfig.API_BASE_URL))
    }
    val first = shadowOf(notifications).getNotification(11).contentIntent
    val second = shadowOf(notifications).getNotification(12).contentIntent
    assertNotEquals(first, second)
    first.send()
    val opened = shadowOf(context).nextStartedActivity
    assertEquals(11, opened.getIntExtra("event_id", 0))
    assertEquals(7, opened.getIntExtra("user_id", 0))
    assertEquals(top.zwtx.daysmatter.BuildConfig.API_BASE_URL.trimEnd('/'), opened.getStringExtra("backend"))
  }

  @Test fun eachOffsetSchedulesTheNextLocalNotificationFromTheCachedOccurrence() {
    val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    val store = LocalStore(context)
    store.saveSession(Session(7, "Test", "test@example.com", "synthetic-token"))
    val event = JSONObject().put("event_id", 11).put("event_name", "Event 11")
      .put("target_date", "2099-12-31").put("server_next_occurrence", "2099-12-31")
    val snapshot = Snapshot.fromJson(JSONObject().put("events", JSONArray().put(event)))
    store.saveSnapshot(7, snapshot)
    store.saveLocalReminder(7, 11, LocalReminder(true, listOf(7, 3, 0)))

    ReminderScheduler(context, store).reschedule(7, snapshot)
    val alarms = shadowOf(context.getSystemService(AlarmManager::class.java))
    val notifications = context.getSystemService(NotificationManager::class.java)
    for (date in listOf("2099-12-24", "2099-12-28", "2099-12-31")) {
      val timestamp = Instant.parse(date + "T01:00:00Z").toEpochMilli()
      val scheduled = requireNotNull(alarms.peekNextScheduledAlarm())
      assertEquals(timestamp, scheduled.triggerAtMs)
      alarms.fireAlarm(scheduled)
      shadowOf(Looper.getMainLooper()).idle()
      assertNotNull(shadowOf(notifications).getNotification(11))
      notifications.cancel(11)
    }
    assertNull(alarms.peekNextScheduledAlarm())
  }

  @Test fun weeklyReminderCanUseAnOccurrenceBeyondTheOneDisplayedInTheApp() {
    val event = Event.fromJson(JSONObject()
      .put("event_id", 11).put("target_date", "2099-12-03").put("repeat_type", 2)
      .put("server_next_occurrence", "2099-12-24")
      .put("server_reminder_dates", JSONArray(listOf("2099-12-24", "2099-12-31"))))
    val preference = LocalReminder(true, listOf(7))
    val now = Instant.parse("2099-12-24T00:00:00Z")

    assertEquals(ReminderTiming.Upcoming(Instant.parse("2099-12-24T01:00:00Z").toEpochMilli()),
      reminderTiming(event, preference, now))
  }
}
