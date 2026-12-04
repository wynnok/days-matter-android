package top.zwtx.daysmatter.reminder

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import top.zwtx.daysmatter.R
import top.zwtx.daysmatter.data.LocalStore
import java.time.Instant

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val target = top.zwtx.daysmatter.EventTarget.fromIntent(intent) ?: return
    val store = LocalStore(context)
    val session = store.loadSession() ?: return
    if (session.userId != target.userId || target.backend != top.zwtx.daysmatter.BuildConfig.API_BASE_URL.trimEnd('/')) return
    val preference = store.localReminder(session.userId, target.eventId)
    if (!preference.enabled) return

    // 每个事件只占用一个系统闹钟。送达后用已缓存的发生日期安排剩余提醒。
    store.loadSnapshot(session.userId)?.events?.find { it.id == target.eventId }?.let { event ->
      val delivered = Instant.ofEpochMilli(intent.getLongExtra(REMINDER_TRIGGER_AT, 0))
      ReminderScheduler(context, store).scheduleNext(session.userId, event, preference, maxOf(Instant.now(), delivered))
    }
    val support = ReminderNotifications(context)
    support.createChannel()
    if (!support.permissionGranted || !support.appEnabled || !support.channelEnabled) return

    val eventName = intent.getStringExtra("event_name") ?: return
    val notifications = context.getSystemService(NotificationManager::class.java)
    val channelId = ReminderNotifications.CHANNEL
    val openApp = PendingIntent.getActivity(
      context, 0, target.intent(context),
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = Notification.Builder(context, channelId)
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle(eventName)
      .setContentText("你设定的倒数日提醒已到达")
      .setAutoCancel(true)
      .setContentIntent(openApp)
      .build()
    notifications.notify(target.eventId, notification)
  }
}
