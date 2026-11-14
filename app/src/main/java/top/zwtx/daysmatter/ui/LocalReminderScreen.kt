package top.zwtx.daysmatter.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import top.zwtx.daysmatter.MainViewModel
import top.zwtx.daysmatter.reminder.ReminderNotifications
import top.zwtx.daysmatter.reminder.label
import top.zwtx.daysmatter.reminder.reminderTiming
import java.time.Instant

@Composable
fun LocalReminderScreen(
  vm: MainViewModel,
  onConfigure: (Int) -> Unit,
  displayInstant: Instant = Instant.now(),
  onBack: () -> Unit = {}
) {
  val p = AppTheme.colors
  val context = LocalContext.current
  val lifecycle = LocalLifecycleOwner.current.lifecycle
  val notifications = remember(context) { ReminderNotifications(context).also { it.createChannel() } }
  var revision by remember { mutableIntStateOf(0) }
  val now = displayInstant
  DisposableEffect(lifecycle) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) revision++
    }
    lifecycle.addObserver(observer)
    onDispose { lifecycle.removeObserver(observer) }
  }
  val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { revision++ }
  val granted = remember(revision) { notifications.permissionGranted }
  val enabled = remember(revision) { notifications.appEnabled }
  val channel = remember(revision) { notifications.channelEnabled }
  val events = vm.snapshot?.events?.filter { vm.localReminder(it.id).enabled }
  val ready = granted && enabled && channel
  val openSettings: () -> Unit = {
    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
  }
  val testNotification: () -> Unit = { vm.showMessage(notifications.test()); revision++ }

  AppScrollPage(
    title = "本地提醒",
    subtitle = "当前设备",
    onBack = onBack,
    bottomPadding = 40.dp
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          IconTile(tint = if (ready) p.accent else p.labelTertiary, icon = Icons.Outlined.NotificationsActive, size = 40.dp, radius = 11.dp)
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(if (ready) "通知已就绪" else "通知需要设置", style = AppType.title3, color = p.label)
            Text("为重要的日子，留一声及时的提醒。", style = AppType.footnote, color = p.labelSecondary)
          }
        }
        SettingsSection("通知状态") {
          SettingsStatus("通知权限", if (granted) "已授予" else "未授予", granted)
          GroupDivider(startInset = 16.dp)
          SettingsStatus("系统应用通知", if (enabled) "已开启" else "已关闭", enabled)
          GroupDivider(startInset = 16.dp)
          SettingsStatus("事件提醒渠道", if (channel) "已开启" else "已关闭", channel)
          if (!granted && Build.VERSION.SDK_INT >= 33) {
            GroupDivider(startInset = 16.dp)
            Column(Modifier.padding(12.dp)) {
              PrimaryButton("申请通知权限", onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) })
            }
          }
          GroupDivider(startInset = 16.dp)
          Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("系统通知设置", openSettings, modifier = Modifier.weight(1f))
            if (ready) {
              PrimaryButton("测试通知", testNotification, modifier = Modifier.weight(1f))
            } else {
              SecondaryButton("测试通知", testNotification, modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
    item {
      SettingsSection("已启用提醒的事件", (events?.size ?: 0).toString() + " 个") {
        when {
          events == null -> SettingsEmpty(Icons.Outlined.NotificationsNone, "尚无已同步数据", "同步事件后，可查看本地提醒。")
          events.isEmpty() -> SettingsEmpty(Icons.Outlined.NotificationsNone, "还没有启用提醒", "在事件编辑页，为需要的日子开启本地提醒。")
          else -> events.forEachIndexed { index, event ->
            if (index > 0) GroupDivider(startInset = 16.dp)
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(event.name, style = AppType.headline, color = p.label)
              Text(reminderTiming(event, vm.localReminder(event.id), now).label(), style = AppType.footnote,
                color = p.labelSecondary)
              TextAction("配置 " + event.name + " 的本地提醒", { onConfigure(event.id) })
            }
          }
        }
        GroupDivider(startInset = 16.dp)
        Column(Modifier.padding(12.dp)) {
          SecondaryButton(
            text = if (vm.refreshing) "同步中…" else "同步事件",
            onClick = vm::refresh,
            enabled = !vm.busy,
            icon = Icons.Outlined.Sync
          )
        }
      }
    }
    item {
      SettingsDisclosure("提醒为什么没有出现？", "检查通知设置、后台运行与省电限制") {
        Text("测试只验证当前通知展示，不保证未来精确送达。", style = AppType.footnote, color = p.labelSecondary)
        SettingsNote("省电、后台限制或系统延迟可能影响定时提醒；请检查通知权限、事件提醒渠道和电池设置。")
      }
    }
    item { NoteRow("本地提醒只属于当前设备；站外提醒渠道属于账号，分别管理。") }
  }
}