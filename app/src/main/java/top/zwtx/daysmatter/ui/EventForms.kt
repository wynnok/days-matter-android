package top.zwtx.daysmatter.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import top.zwtx.daysmatter.MainViewModel
import top.zwtx.daysmatter.data.LocalReminder
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun EventEditorScreen(
  vm: MainViewModel, eventId: Int?, onSaved: (Int) -> Unit,
  onBack: () -> Unit = {}
) {
  val p = AppTheme.colors
  val existing = vm.snapshot?.events?.find { it.id == eventId }
  val initialLocal = eventId?.let(vm::localReminder) ?: LocalReminder()
  val categories = vm.snapshot?.categories.orEmpty()
  val channels = vm.snapshot?.channels.orEmpty().filter { it.active }
  val context = LocalContext.current
  var name by remember(eventId) { mutableStateOf(existing?.name.orEmpty()) }
  var targetDate by remember(eventId) {
    mutableStateOf(existing?.targetDate ?: LocalDate.now(ZoneId.of("Asia/Shanghai")).plusDays(1).toString())
  }
  var dateType by remember(eventId) { mutableIntStateOf(existing?.dateType ?: 0) }
  var categoryId by remember(eventId) { mutableIntStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: 0) }
  var repeatType by remember(eventId) { mutableIntStateOf(existing?.repeatType ?: 0) }
  var repeatValue by remember(eventId) { mutableStateOf((existing?.repeatValue ?: 1).toString()) }
  var pinned by remember(eventId) { mutableStateOf(existing?.pinned ?: false) }
  var webhookEnabled by remember(eventId) { mutableStateOf(existing?.webhookEnabled ?: false) }
  var channelId by remember(eventId) { mutableIntStateOf(existing?.channelId ?: 0) }
  var remindTitle by remember(eventId) { mutableStateOf(existing?.remindTitle.orEmpty()) }
  var remindContent by remember(eventId) { mutableStateOf(existing?.remindContent.orEmpty()) }
  var advanceDays by remember(eventId) { mutableIntStateOf(existing?.advanceDays ?: 0) }
  var remindTime by remember(eventId) { mutableStateOf(existing?.remindTime?.take(5) ?: "09:00") }
  var localEnabled by remember(eventId) { mutableStateOf(initialLocal.enabled) }
  var localAdvance by remember(eventId) { mutableIntStateOf(initialLocal.advanceDays) }
  var localTime by remember(eventId) { mutableStateOf(initialLocal.time) }
  var showLunarPicker by remember { mutableStateOf(false) }
  var showQuickCategory by remember { mutableStateOf(false) }
  var quickCategoryName by remember { mutableStateOf("") }
  val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    localEnabled = granted
    if (!granted) vm.showMessage("需要通知权限才能开启手机提醒")
  }

  AppColumnPage(
    title = if (eventId == null) "添加倒数日" else "编辑倒数日",
    subtitle = "日期、分类与提醒",
    onBack = onBack,
    bottomPadding = 40.dp
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("基本信息")
      InsetCard {
        Column {
          AppTextField(name, { name = it }, "事件名称", required = true, placeholder = "例如：妈妈的生日")
          GroupDivider()
          Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FieldLabel("日期类型")
            SegmentedControl(listOf("公历", "农历"), dateType, { dateType = it })
          }
          GroupDivider()
          if (dateType == 0) {
            SolarDateField("目标日期", targetDate, { targetDate = it }, required = true)
          } else {
            FieldValueRow(
              label = "目标日期",
              value = (lunarLabel(targetDate) ?: "农历日期") + " · " + targetDate,
              onClick = { showLunarPicker = true },
              required = true
            )
          }
          if (categories.isEmpty()) {
            GroupDivider()
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("添加倒数日之前，需要先创建分类", style = AppType.footnote, color = p.labelSecondary)
              TextButton(onClick = { showQuickCategory = true }) { Text("添加第一个分类") }
            }
          } else {
            GroupDivider()
            SelectionField(
              "分类", categoryId.toString(), categories.map { it.id.toString() to it.name },
              { categoryId = it.toInt() }, required = true
            )
          }
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("重复与展示")
      InsetCard {
        Column {
          SelectionField(
            "重复类型", repeatType.toString(),
            listOf("0" to "不重复", "1" to "按天", "2" to "按周", "3" to "按月", "4" to "按年"),
            { repeatType = it.toInt() }
          )
          if (repeatType != 0) {
            GroupDivider()
            AppTextField(
              repeatValue, { repeatValue = it },
              "每隔多少" + listOf("", "天", "周", "月", "年")[repeatType],
              required = true
            )
          }
          GroupDivider()
          SwitchRow("置顶", pinned, { pinned = it }, subtitle = "在列表中优先展示")
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("提醒")
      InsetCard {
        Column {
          SwitchRow(
            "站外提醒", webhookEnabled, { webhookEnabled = it },
            subtitle = "通过 Webhook 渠道发送"
          )
          if (webhookEnabled) {
            GroupDivider()
            if (channels.isEmpty()) {
              NoteRow("先到「我的 → 站外提醒」添加并启用渠道。")
            } else {
              SelectionField("提醒渠道", channelId.toString(), channels.map { it.id.toString() to it.name },
                { channelId = it.toInt() }, required = true)
            }
            GroupDivider()
            AppTextField(remindTitle, { remindTitle = it }, "提醒标题（可选）")
            GroupDivider()
            AppTextField(remindContent, { remindContent = it }, "提醒内容（可选）", singleLine = false, minLines = 3)
            NoteRow("可使用 {{event_name}}、{{target_date}}、{{days}}。")
            GroupDivider()
            AdvanceDaysField("提前提醒", advanceDays, { advanceDays = it })
            GroupDivider()
            TimeField("提醒时间（北京时间）", remindTime, { remindTime = it })
          }
          GroupDivider()
          SwitchRow(
            "本机通知", localEnabled,
            { enabled ->
              if (enabled && Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
              ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                localEnabled = enabled
              }
            },
            subtitle = "只在这台设备上提醒"
          )
          if (localEnabled) {
            GroupDivider()
            AdvanceDaysField("提前提醒", localAdvance, { localAdvance = it })
            GroupDivider()
            TimeField("提醒时间（北京时间）", localTime, { localTime = it })
            NoteRow("系统省电策略可能让通知稍晚送达；断网期间保留已安排的下一次提醒。")
          }
        }
      }
    }
    PrimaryButton("保存倒数日", onClick = {
      val step = repeatValue.toIntOrNull()
      when {
        name.isBlank() || name.length > 100 -> vm.showMessage("事件名称必填，且不能超过 100 字")
        runCatching { LocalDate.parse(targetDate) }.isFailure -> vm.showMessage("请选择合法的目标日期")
        categoryId == 0 -> vm.showMessage("请选择分类")
        repeatType != 0 && (step == null || step !in 1..365) -> vm.showMessage("重复间隔应为 1–365")
        webhookEnabled && channelId == 0 -> vm.showMessage("请选择启用中的 Webhook 渠道")
        remindTitle.length > 50 || remindContent.length > 200 -> vm.showMessage("提醒标题或内容过长")
        webhookEnabled && advanceDays !in 0..MAX_ADVANCE_DAYS ->
          vm.showMessage("提前提醒天数应为 0–" + MAX_ADVANCE_DAYS + " 天")
        localEnabled && localAdvance !in 0..MAX_ADVANCE_DAYS ->
          vm.showMessage("本机通知的提前提醒天数应为 0–" + MAX_ADVANCE_DAYS + " 天")
        else -> {
          val body = JSONObject()
            .put("event_name", name.trim())
            .put("target_date", targetDate)
            .put("date_type", dateType)
            .put("category_id", categoryId)
            .put("repeat_type", repeatType)
            .put("repeat_value", if (repeatType == 0) 1 else step)
            .put("top_flag", if (pinned) 0 else 1)
            .put("remind_flag", if (webhookEnabled) 0 else 1)
          if (webhookEnabled) {
            body.put("remind_channel_id", channelId)
              .put("remind_title", remindTitle.trim())
              .put("remind_content", remindContent.trim())
              .put("advance_days", advanceDays)
              .put("remind_time", remindTime + ":00")
          }
          vm.saveEvent(eventId, body, LocalReminder(localEnabled, localAdvance, localTime), onSaved)
        }
      }
    }, enabled = !vm.busy, loading = vm.busy)
    Spacer(Modifier.height(12.dp))
  }

  if (showLunarPicker) {
    LunarPickerDialog(targetDate, onDismiss = { showLunarPicker = false }) {
      targetDate = it
      showLunarPicker = false
    }
  }
  if (showQuickCategory) {
    AppDialog(
      title = "添加分类",
      confirmLabel = "创建",
      confirmEnabled = !vm.busy,
      onDismiss = { showQuickCategory = false },
      onConfirm = {
        if (quickCategoryName.isBlank()) {
          vm.showMessage("请填写分类名称")
        } else {
          val body = JSONObject()
            .put("category_name", quickCategoryName.trim())
            .put("color", "#6366f1")
            .put("icon", "folder")
          vm.write("POST", "/categories", body) { result ->
            showQuickCategory = false
            quickCategoryName = ""
            categoryId = result.getInt("category_id")
          }
        }
      }
    ) {
      InsetCard {
        AppTextField(quickCategoryName, { quickCategoryName = it }, "分类名称", required = true)
      }
    }
  }
}

@Composable
fun SubEventEditorScreen(
  vm: MainViewModel, parentEventId: Int, subEventId: Int?, onSaved: () -> Unit,
  onBack: () -> Unit = {}
) {
  val existing = vm.snapshot?.events?.find { it.id == parentEventId }?.subEvents?.find { it.id == subEventId }
  var name by remember(subEventId) { mutableStateOf(existing?.name.orEmpty()) }
  var targetDate by remember(subEventId) {
    mutableStateOf(existing?.targetDate ?: LocalDate.now(ZoneId.of("Asia/Shanghai")).plusDays(1).toString())
  }
  var dateType by remember(subEventId) { mutableIntStateOf(existing?.dateType ?: 0) }
  var showLunarPicker by remember { mutableStateOf(false) }

  AppColumnPage(
    title = if (subEventId == null) "添加子事件" else "编辑子事件",
    subtitle = "这个日子里的一个节点",
    onBack = onBack,
    bottomPadding = 40.dp
  ) {
    SectionLabel("子事件信息")
    InsetCard {
      Column {
        AppTextField(name, { name = it }, "子事件名称", required = true, placeholder = "例如：出发那天")
        GroupDivider()
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)) {
          FieldLabel("日期类型")
          SegmentedControl(listOf("公历", "农历"), dateType, { dateType = it })
        }
        GroupDivider()
        if (dateType == 0) {
          SolarDateField("目标日期", targetDate, { targetDate = it }, required = true)
        } else {
          FieldValueRow(
            label = "目标日期",
            value = (lunarLabel(targetDate) ?: "农历日期") + " · " + targetDate,
            onClick = { showLunarPicker = true },
            required = true
          )
        }
      }
    }
    PrimaryButton("保存子事件", onClick = {
      if (name.isBlank() || name.length > 100) {
        vm.showMessage("子事件名称必填，且不能超过 100 字")
      } else {
        val body = JSONObject()
          .put("event_name", name.trim())
          .put("target_date", targetDate)
          .put("date_type", dateType)
        vm.write(
          if (subEventId == null) "POST" else "PUT",
          if (subEventId == null) "/events/" + parentEventId + "/sub-events" else "/sub-events/" + subEventId,
          body, { onSaved() }
        )
      }
    }, enabled = !vm.busy, loading = vm.busy)
    Spacer(Modifier.height(12.dp))
  }
  if (showLunarPicker) {
    LunarPickerDialog(targetDate, onDismiss = { showLunarPicker = false }) {
      targetDate = it
      showLunarPicker = false
    }
  }
}
