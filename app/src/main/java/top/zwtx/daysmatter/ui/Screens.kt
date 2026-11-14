package top.zwtx.daysmatter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Webhook
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import org.json.JSONObject
import top.zwtx.daysmatter.BuildConfig
import top.zwtx.daysmatter.MainViewModel
import top.zwtx.daysmatter.data.AppearanceMode
import top.zwtx.daysmatter.data.Event
import top.zwtx.daysmatter.data.Snapshot
import top.zwtx.daysmatter.data.forDisplay
import top.zwtx.daysmatter.data.overview
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/* ---------------------------------------------------------------------------
 * Auth
 * ------------------------------------------------------------------------- */

@Composable
fun AuthScreen(vm: MainViewModel, modifier: Modifier) {
  var register by remember { mutableStateOf(false) }
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirm by remember { mutableStateOf("") }
  val p = AppTheme.colors

  Column(
    modifier.fillMaxSize().background(p.canvas).verticalScroll(rememberScrollState())
      .statusBarsPadding().navigationBarsPadding().imePadding()
      .padding(horizontal = AppMetric.gutter).padding(top = 48.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(26.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("记住每一个\n值得期待的日子。", style = AppType.largeTitle, color = p.label)
      Text("账号内的日子、分类与提醒，会在你的设备之间同步。", style = AppType.footnote, color = p.labelSecondary)
    }
    InsetCard {
      Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SegmentedControl(listOf("登录", "注册"), if (register) 1 else 0, { register = it == 1 })
        Column(Modifier.fillMaxWidth()) {
          if (register) {
            AppTextField(name, { name = it }, "昵称", required = true, placeholder = "怎么称呼你")
            GroupDivider()
          }
          AppTextField(email, { email = it }, "邮箱", required = true, placeholder = "you@example.com")
          GroupDivider()
          AppTextField(
            password, { password = sanitizePasswordInput(it) }, "密码", required = true,
            placeholder = "至少 6 位",
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
          )
          if (register) {
            GroupDivider()
            AppTextField(
              confirm, { confirm = sanitizePasswordInput(it) }, "确认密码", required = true,
              visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
            )
          }
        }
        PrimaryButton(
          text = if (register) "创建账号" else "进入我的日子",
          enabled = !vm.busy,
          loading = vm.busy,
          onClick = {
            when {
              email.isBlank() || password.isBlank() -> vm.showMessage("请填写邮箱和密码")
              register && name.isBlank() -> vm.showMessage("请填写昵称")
              register && password.length < 6 -> vm.showMessage("密码至少 6 位")
              register && password != confirm -> vm.showMessage("两次密码不一致")
              register -> vm.register(name, email, password)
              else -> vm.login(email, password)
            }
          }
        )
      }
    }
    Text(
      "仅支持英文字母、数字和半角符号，不含空格。",
      style = AppType.caption, color = p.labelTertiary,
      modifier = Modifier.fillMaxWidth()
    )
    Text(
      "Days Matter",
      style = AppType.captionStrong, color = p.labelTertiary,
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
  }
}

/* ---------------------------------------------------------------------------
 * Home
 * ------------------------------------------------------------------------- */

@Composable
fun HomeScreen(
  snapshot: Snapshot?,
  grid: Boolean,
  offline: Boolean,
  syncFailed: Boolean,
  refreshing: Boolean,
  categoryFilter: Int,
  onRefresh: () -> Unit,
  onEventClick: (Int) -> Unit,
  onCategorySelect: (Int) -> Unit,
  onManageCategories: () -> Unit,
  onGridChange: () -> Unit,
  hazeState: HazeState = remember { HazeState() },
  modifier: Modifier = Modifier
) {
  val categories = snapshot?.categories.orEmpty()
  val allEvents = snapshot?.events.orEmpty()
  val events = allEvents
    .filter { categoryFilter == 0 || it.categoryId == categoryFilter }
    .sortedByNearestDay()
  val categoryName = categories.find { it.id == categoryFilter }?.name ?: "全部日子"
  val counts = remember(allEvents) {
    allEvents.groupingBy { it.categoryId }.eachCount() + (-1 to allEvents.size)
  }
  val emptyMessage = when {
    snapshot == null && offline -> "当前离线，暂无已同步的记录"
    snapshot == null && syncFailed -> "暂时无法同步，请下拉重试"
    snapshot == null -> "正在同步倒数日…"
    events.isEmpty() && syncFailed -> "上次成功获取时暂无记录，当前数据尚未更新"
    events.isEmpty() && categoryFilter == 0 -> "还没有倒数日，点击下方 + 添加"
    events.isEmpty() -> "此分类暂无倒数日"
    else -> null
  }
  val featured = remember(events) {
    events.firstOrNull { (it.daysDiff ?: -1) >= 0 }
      ?: events.maxByOrNull { it.daysDiff ?: Int.MIN_VALUE }
  }
  val today = LocalDate.now(ZoneId.of("Asia/Shanghai"))
    .format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA))

  AppListPage(
    title = "我的日子",
    subtitle = today,
    actions = { HomeTopActions(grid, onGridChange) },
    hazeState = hazeState,
    bottomPadding = floatingTabContentClearance(),
    refreshing = refreshing,
    onRefresh = onRefresh,
    content = {
      item {
        CategoryStrip(
          categories = categories,
          counts = counts,
          selected = categoryFilter,
          onSelect = onCategorySelect,
          onManage = onManageCategories,
          modifier = Modifier.padding(bottom = 2.dp)
        )
      }
      if (offline) {
        item { OfflineBanner(snapshot?.syncedAt) }
      }
      if (syncFailed && !offline && snapshot != null) {
        item { SyncFailureCard(onRetry = onRefresh, retrying = refreshing) }
      }
      item {
        NextUpCard(
          event = featured,
          loaded = snapshot != null,
          onClick = { featured?.let { onEventClick(it.id) } }
        )
      }
      if (snapshot == null || allEvents.isNotEmpty()) item {
        val summary = allEvents.overview()
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            MiniStat(if (snapshot == null) "—" else summary.total.toString(), "事件总数", Modifier.weight(1f))
            StatRule()
            MiniStat(if (snapshot == null) "—" else summary.upcoming.toString(), "近期 7 天", Modifier.weight(1f))
            StatRule()
            MiniStat(if (snapshot == null) "—" else summary.pending.toString(), "待同步", Modifier.weight(1f))
          }
          if (snapshot != null && summary.pending > 0) {
            Text(
              "其中 " + summary.pending + " 个事件日期待同步",
              style = AppType.caption, color = AppTheme.colors.labelTertiary,
              modifier = Modifier.padding(start = 4.dp)
            )
          }
        }
      }
      if (emptyMessage == null) {
        item {
          Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp).padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(categoryName, style = AppType.headline, color = AppTheme.colors.label, modifier = Modifier.weight(1f))
            Text(events.size.toString() + " 个日子",
              style = AppType.footnote, color = AppTheme.colors.labelSecondary)
          }
        }
      }
      if (emptyMessage != null) {
        item { HomeEmptyState(emptyMessage) }
      } else if (grid) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(AppMetric.itemGap)) {
            events.chunked(2).forEach { pair ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppMetric.itemGap)) {
                pair.forEach { event ->
                  EventGridCard(event, Modifier.weight(1f)) { onEventClick(event.id) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
              }
            }
          }
        }
      } else {
        item {
          InsetCard {
            Column {
              events.forEachIndexed { index, event ->
                EventListRow(event) { onEventClick(event.id) }
                if (index != events.lastIndex) GroupDivider(startInset = 64.dp)
              }
            }
          }
        }
      }
      item { Spacer(Modifier.height(8.dp)) }
    }
  )
}

@Composable
private fun NextUpCard(event: Event?, loaded: Boolean, onClick: () -> Unit) {
  val p = AppTheme.colors
  val tint = event?.categoryColor?.let { categoryColor(it) } ?: p.accent
  val shape = RoundedCornerShape(AppMetric.heroRadius)
  val countdown = countdownOf(event)
  InsetCard(onClick = if (event != null) onClick else null, shape = shape, color = p.heroSurface) {
    Box(
      Modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(p.heroSurfaceTop, p.heroSurface)))
        .drawBehind {
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(tint.copy(alpha = 0.26f), Color.Transparent),
              center = Offset(size.width * 0.96f, size.height * -0.12f),
              radius = size.width * 0.62f
            )
          )
        }
    ) {
      Column(Modifier.fillMaxWidth().padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
          if (event != null) {
            CategoryGlyph(event.categoryIcon, event.categoryColor, size = 26.dp, radius = 7.dp)
            Text(event.categoryName, style = AppType.footnoteStrong, color = p.heroLabelSecondary, maxLines = 1)
          } else {
            Text(if (loaded) "今天" else "还没有记录", style = AppType.footnoteStrong, color = p.heroLabelSecondary)
          }
          Spacer(Modifier.weight(1f))
          if (event?.pinned == true) {
            Text("置顶", style = AppType.caption, color = p.heroLabelSecondary)
          }
        }
        Spacer(Modifier.height(16.dp))
        Text(
          event?.name ?: "把重要的日子放在眼前",
          style = if (event == null) AppType.title2 else AppType.title1,
          color = p.heroLabel,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        if (event == null) {
          Spacer(Modifier.height(10.dp))
          Text(
            if (loaded) "添加倒数日，记录每一个值得期待的日期。" else "连上网络后，这里会出现最近的一个日子。",
            style = AppType.footnote, color = p.heroLabelSecondary
          )
          Spacer(Modifier.height(10.dp))
        } else {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.Bottom) {
          AnimatedNumber(
            text = countdown.text,
            style = AppType.numeralHero,
            color = if (countdown.past) p.heroLabelSecondary else p.heroLabel
          )
          if (countdown.unit.isNotEmpty()) {
            Text(
              countdown.unit,
              style = AppType.title3,
              color = p.heroLabelSecondary,
              modifier = Modifier.padding(start = 9.dp, bottom = 12.dp)
            )
          }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          Text(
            heroDate(event.nextOccurrence ?: event.targetDate),
            style = AppType.footnote, color = p.heroLabelSecondary, maxLines = 1, modifier = Modifier.weight(1f)
          )
          Text(repeatLabel(event), style = AppType.caption, color = p.heroLabelSecondary.copy(alpha = 0.85f))
        }
        }
      }
    }
  }
}

private fun repeatLabel(event: Event): String {
  val units = listOf("", "天", "周", "月", "年")
  return if (event.repeatType == 0) "目标日" else "每 " + event.repeatValue + " " + units.getOrElse(event.repeatType) { "" }
}

@Composable
private fun EventListRow(event: Event, onClick: () -> Unit) {
  val p = AppTheme.colors
  TapArea(onClick = onClick, highlight = p.label.copy(alpha = 0.04f), modifier = Modifier.fillMaxWidth()) {
    Row(
      Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      CategoryGlyph(event.categoryIcon, event.categoryColor, size = 36.dp, radius = 11.dp)
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(event.name, style = AppType.headline, color = p.label, maxLines = 1,
          overflow = TextOverflow.Ellipsis)
        Text(eventMeta(event), style = AppType.footnote, color = p.labelSecondary, maxLines = 1,
          overflow = TextOverflow.Ellipsis)
      }
      CountdownBadge(event)
    }
  }
}

private class Countdown(val text: String, val unit: String, val past: Boolean)

private fun countdownOf(event: Event?): Countdown {
  val days = event?.daysDiff
  return when {
    days == null -> Countdown("—", event?.let { pendingDateLabel(it.repeatType) } ?: "", false)
    days == 0 -> Countdown("今天", "", false)
    days < 0 -> Countdown((-days).toString(), "天前", true)
    else -> Countdown(days.toString(), "天后", false)
  }
}

@Composable
private fun CountdownBadge(event: Event) {
  val p = AppTheme.colors
  val countdown = countdownOf(event)
  val color = when {
    event.daysDiff == null -> p.labelTertiary
    countdown.past -> p.labelSecondary
    else -> p.accent
  }
  Row(verticalAlignment = Alignment.Bottom) {
    AnimatedNumber(text = countdown.text, style = AppType.numeralSmall, color = color)
    if (event.daysDiff != null && countdown.unit.isNotEmpty()) {
      Text(countdown.unit, style = AppType.caption, color = p.labelSecondary,
        modifier = Modifier.padding(start = 3.dp, bottom = 3.dp))
    }
  }
}

@Composable
private fun EventGridCard(event: Event, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val p = AppTheme.colors
  InsetCard(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(AppMetric.cardRadius)) {
    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        CategoryGlyph(event.categoryIcon, event.categoryColor, size = 30.dp, radius = 9.dp)
        Spacer(Modifier.weight(1f))
        if (event.pinned) Text("置顶", style = AppType.caption, color = p.labelTertiary)
      }
      Text(event.name, style = AppType.headline, color = p.label, minLines = 2, maxLines = 2,
        overflow = TextOverflow.Ellipsis)
      Row(verticalAlignment = Alignment.Bottom) {
        val countdown = countdownOf(event)
        AnimatedNumber(countdown.text, AppType.numeralDisplay,
          if (event.daysDiff == null) p.labelTertiary else p.accent)
        if (event.daysDiff != null && countdown.unit.isNotEmpty()) {
          Text(countdown.unit, style = AppType.caption, color = p.labelSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        }
      }
      Text(eventMeta(event), style = AppType.caption, color = p.labelSecondary, maxLines = 1,
        overflow = TextOverflow.Ellipsis)
    }
  }
}

private fun eventMeta(event: Event): String {
  if (event.daysDiff == null) return event.categoryName + " · " + pendingDateLabel(event.repeatType)
  val prefix = if (event.repeatType == 0) "" else "下次 "
  return event.categoryName + " · " + prefix + compactDate(event.nextOccurrence ?: event.targetDate)
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
  val p = AppTheme.colors
  Column(
    modifier.semantics(mergeDescendants = true) {},
    verticalArrangement = Arrangement.spacedBy(1.dp)
  ) {
    Text(label, style = AppType.caption, color = p.labelSecondary, maxLines = 1)
    Text(value, style = AppType.title3, color = p.label)
  }
}

@Composable
private fun StatRule() {
  Box(Modifier.width(AppMetric.hairline).height(16.dp).background(AppTheme.colors.separator))
}

@Composable
private fun HomeEmptyState(message: String) {
  InsetCard {
    Column(
      Modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(Icons.AutoMirrored.Filled.EventNote, null, tint = AppTheme.colors.labelTertiary, modifier = Modifier.size(26.dp))
      Text(message, style = AppType.footnote, color = AppTheme.colors.labelSecondary,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
  }
}

/* ---------------------------------------------------------------------------
 * Event detail
 * ------------------------------------------------------------------------- */

@Composable
fun EventDetailScreen(
  vm: MainViewModel,
  eventId: Int,
  onAddSub: () -> Unit,
  onEditSub: (Int) -> Unit,
  snapshot: Snapshot?,
  onBack: () -> Unit = {},
  onEdit: () -> Unit = {},
  onDelete: () -> Unit = {}
) {
  val p = AppTheme.colors
  val event = snapshot?.events?.find { it.id == eventId }
  var subToDelete by remember(eventId) { mutableStateOf<Int?>(null) }
  if (event == null) {
    AppColumnPage(title = "倒数日详情", onBack = onBack, bottomPadding = 40.dp) {
      EmptyStateBlock(
        icon = Icons.AutoMirrored.Filled.EventNote,
        title = "未找到这个日子",
        body = "它可能已被删除。同步后可以再确认一次。"
      )
    }
    return
  }
  val nextDate = event.nextOccurrence ?: event.targetDate
  val localReminder = vm.localReminder(event.id)

  AppColumnPage(
    title = "倒数日详情",
    subtitle = event.categoryName,
    onBack = onBack,
    actions = { TextAction("编辑", onEdit) },
    bottomPadding = 40.dp
  ) {
    DetailHero(event, nextDate)
    if (event.repeatType != 0) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel("日期与规则")
        InsetCard {
          Column {
            DetailValue("原始日期", readableDate(event.targetDate),
              if (event.dateType == 1) lunarLabel(event.targetDate) else null)
            GroupDivider()
            DetailValue("重复规则", "每 " + event.repeatValue + " " + listOf("", "天", "周", "月", "年").getOrElse(event.repeatType) { "" })
          }
        }
      }
    }
    if (event.webhookEnabled || localReminder.enabled) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel("提醒")
        InsetCard {
          Column {
            if (event.webhookEnabled) {
              val channelName = vm.snapshot?.channels?.find { it.id == event.channelId }?.name ?: "Webhook 渠道"
              DetailValue("站外提醒 · " + channelName, reminderOffset(event.advanceDays) + " · " + event.remindTime.take(5))
            }
            if (event.webhookEnabled && localReminder.enabled) GroupDivider()
            if (localReminder.enabled) {
              DetailValue("本机通知", reminderOffset(localReminder.advanceDays) + " · " + localReminder.time)
            }
          }
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("子事件", trailing = {
        TextAction("添加子事件", onAddSub)
      })
      if (event.subEvents.isEmpty()) {
        InsetCard {
          Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconTile(tint = p.labelTertiary.copy(alpha = 0.18f), icon = Icons.AutoMirrored.Filled.EventNote,
              size = 34.dp, glyphSize = 17.dp, glyphTint = p.labelSecondary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text("还没有子事件", style = AppType.headline, color = p.label)
              Text("添加一个小节点，让这个日子更完整", style = AppType.footnote, color = p.labelSecondary)
            }
          }
        }
      } else {
        InsetCard {
          Column {
            event.subEvents.forEachIndexed { index, sub ->
              val subDate = sub.nextOccurrence ?: sub.targetDate
              val note = if (sub.daysDiff == null) "日期待同步" else daysLabel(sub.daysDiff)
              val lunar = if (sub.dateType == 1 && sub.daysDiff != null) lunarLabel(subDate) else null
              ListRow(
                title = sub.name,
                subtitle = readableDate(subDate) + " · " + note + (lunar?.let { " · " + it } ?: ""),
                onClick = { onEditSub(sub.id) },
                trailing = {
                  NavIconButton(Icons.Outlined.DeleteOutline, "删除子事件", { subToDelete = sub.id },
                    tint = p.labelTertiary)
                }
              )
              if (index != event.subEvents.lastIndex) GroupDivider(startInset = 16.dp)
            }
          }
        }
      }
    }
    InsetCard {
      DestructiveRow("删除倒数日", onDelete)
    }
    Spacer(Modifier.height(8.dp))
  }
  subToDelete?.let { id ->
    ConfirmDeleteDialog("删除子事件", "确认删除这个子事件？", onDismiss = { subToDelete = null }) {
      subToDelete = null
      vm.write("DELETE", "/sub-events/" + id)
    }
  }
}

@Composable
private fun DetailHero(event: Event, nextDate: String) {
  val p = AppTheme.colors
  val shape = RoundedCornerShape(AppMetric.heroRadius)
  val tint = categoryColor(event.categoryColor)
  val countdown = countdownOf(event)
  InsetCard(shape = shape, color = p.heroSurface) {
    Box(
      Modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(p.heroSurfaceTop, p.heroSurface)))
        .drawBehind {
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(tint.copy(alpha = 0.24f), Color.Transparent),
              center = Offset(size.width * 0.98f, size.height * -0.05f),
              radius = size.width * 0.62f
            )
          )
        }
    ) {
      Column(Modifier.fillMaxWidth().padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
          CategoryGlyph(event.categoryIcon, event.categoryColor, size = 26.dp, radius = 7.dp)
          Text(event.categoryName, style = AppType.footnoteStrong, color = p.heroLabelSecondary)
        }
        Spacer(Modifier.height(16.dp))
        Text(event.name, style = AppType.title1, color = p.heroLabel, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.Bottom) {
          AnimatedNumber(countdown.text, AppType.numeralHero,
            if (countdown.past) p.heroLabelSecondary else p.heroLabel)
          if (countdown.unit.isNotEmpty()) {
            Text(countdown.unit, style = AppType.title3, color = p.heroLabelSecondary,
              modifier = Modifier.padding(start = 9.dp, bottom = 12.dp))
          }
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(AppMetric.hairline).background(p.heroSeparator))
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(if (event.repeatType == 0) "目标日期" else "下一次日期",
              style = AppType.caption, color = p.heroLabelSecondary)
            Text(if (event.daysDiff == null) "等待同步" else readableDate(nextDate),
              style = AppType.headline, color = p.heroLabel)
          }
        }
        if (event.dateType == 1 && event.daysDiff != null) {
          lunarLabel(nextDate)?.let {
            Text(it, style = AppType.footnote, color = p.heroLabelSecondary, modifier = Modifier.padding(top = 4.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun DetailValue(label: String, value: String, note: String? = null) {
  val p = AppTheme.colors
  Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(label, style = AppType.caption, color = p.labelSecondary)
    Text(value, style = AppType.body, color = p.label)
    if (note != null) Text(note, style = AppType.footnote, color = p.labelSecondary)
  }
}

private fun readableDate(value: String): String = runCatching {
  LocalDate.parse(value).format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA))
}.getOrDefault(value)

private fun compactDate(value: String): String = runCatching {
  val date = LocalDate.parse(value)
  val pattern = if (date.year == LocalDate.now(ZoneId.of("Asia/Shanghai")).year) "M月d日" else "yyyy年M月d日"
  date.format(DateTimeFormatter.ofPattern(pattern, Locale.CHINA))
}.getOrDefault(value)

private fun heroDate(value: String): String = runCatching {
  LocalDate.parse(value).format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA))
}.getOrDefault(value)

private fun reminderOffset(days: Int): String = if (days == 0) "当天" else "提前 " + days + " 天"

/* ---------------------------------------------------------------------------
 * Profile
 * ------------------------------------------------------------------------- */

@Composable
fun ProfileScreen(
  vm: MainViewModel,
  onChannels: () -> Unit,
  onExport: () -> Unit,
  onImport: () -> Unit,
  onHelp: () -> Unit = {},
  onLocalReminders: () -> Unit = {},
  onWidgets: () -> Unit = {},
  displaySnapshot: Snapshot? = vm.snapshot?.let { it.copy(events = it.events.map { event -> event.forDisplay() }) },
  hazeState: HazeState = remember { HazeState() }
) {
  val p = AppTheme.colors
  val profile = displaySnapshot?.profile
  val overview = displaySnapshot?.events?.overview()
  var editing by remember(vm.session?.userId) { mutableStateOf(false) }
  var confirmingExport by remember { mutableStateOf(false) }
  var choosingAppearance by remember { mutableStateOf(false) }
  var nickname by remember(profile?.nickname) { mutableStateOf(profile?.nickname.orEmpty()) }
  var email by remember(profile?.email) { mutableStateOf(profile?.email.orEmpty()) }
  val displayName = profile?.nickname?.ifBlank { vm.session?.name.orEmpty() } ?: vm.session?.name.orEmpty()
  val displayEmail = profile?.email ?: vm.session?.email.orEmpty()
  val appearanceLabel = when (vm.appearanceMode) {
    AppearanceMode.LIGHT -> "浅色模式"
    AppearanceMode.DARK -> "深色模式"
    AppearanceMode.SYSTEM -> "跟随系统"
  }
  val syncStatus = when {
    vm.offline -> "离线阅读中 · 等待同步"
    vm.busy -> "正在同步"
    vm.syncFailed -> "已登录 · 同步失败"
    vm.snapshot == null -> "已登录 · 暂未同步"
    else -> "已登录 · 数据已同步"
  }

  AppScrollPage(
    title = "我的",
    subtitle = "账号与设备偏好",
    hazeState = hazeState,
    bottomPadding = floatingTabContentClearance(),
    content = {
      item {
        InsetCard {
          Column {
            Row(
              Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              Avatar(displayName)
              Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(displayName.ifBlank { "未命名" }, style = AppType.title3, color = p.label,
                  maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(displayEmail, style = AppType.footnote, color = p.labelSecondary,
                  maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              TextAction("编辑", { editing = true }, enabled = profile != null && !vm.busy)
            }
            GroupDivider(startInset = 16.dp)
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("事件总数 " + (overview?.total?.toString() ?: "—") + " · 近期 7 天 " + (overview?.upcoming?.toString() ?: "—"),
                style = AppType.footnote, color = p.label)
              if (overview != null && overview.pending > 0) {
                Text("其中 " + overview.pending + " 个事件日期待同步", style = AppType.caption, color = p.labelSecondary)
              }
              Text("上次成功获取：" + (formatSyncTime(vm.snapshot?.syncedAt) ?: "尚未获取"),
                style = AppType.caption, color = p.labelTertiary)
            }
          }
        }
      }
      item {
        SettingsGroup("提醒与权限") {
          SettingsRow("本地提醒", "当前设备的通知、权限与测试",
            Icons.Outlined.NotificationsNone, p.tintOrange, onLocalReminders)
          GroupDivider(startInset = 16.dp)
          SettingsRow("站外提醒", "配置 Webhook 提醒渠道",
            Icons.Outlined.Webhook, p.tintGreen, onChannels)
        }
      }
      item {
        SettingsGroup("数据与同步") {
          ListRow(
            title = "同步账号数据",
            subtitle = syncStatus,
            leading = { IconTile(p.tintBlue, icon = Icons.Outlined.CloudSync) },
            trailing = {
              if (vm.refreshing) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = p.accent)
            },
            onClick = { if (!vm.busy) vm.refresh() }
          )
          GroupDivider(startInset = 62.dp)
          SettingsRow("导出数据", "保存账号 JSON 备份", Icons.Outlined.Download, p.tintIndigo) { confirmingExport = true }
          if (vm.lastExport > 0) {
            Text("最近导出：已保存 · " + (formatSyncTime(vm.lastExport) ?: ""),
              style = AppType.caption, color = p.labelTertiary,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
          }
          GroupDivider(startInset = 62.dp)
          SettingsRow("导入数据", "从 JSON 备份追加数据", Icons.Outlined.Upload, p.tintBlue, onImport)
          if (vm.importOutcome == top.zwtx.daysmatter.data.ImportOutcome.UNKNOWN ||
            vm.importOutcome == top.zwtx.daysmatter.data.ImportOutcome.REFRESH_FAILED) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                if (vm.importOutcome == top.zwtx.daysmatter.data.ImportOutcome.UNKNOWN)
                  "导入结果未知，可能已追加。先查看并核实账号数据，避免重复导入。"
                else "导入请求已完成，账号数据尚未刷新。",
                style = AppType.footnote, color = p.labelSecondary
              )
              TextAction("仅刷新账号数据", { vm.refreshImportData() }, enabled = !vm.busy)
              if (vm.importOutcome == top.zwtx.daysmatter.data.ImportOutcome.UNKNOWN) {
                TextAction("已核实，重新选择备份", { vm.acknowledgeImportOutcome() }, enabled = !vm.busy)
              }
            }
          }
        }
      }
      item {
        SettingsGroup("设备偏好") {
          SettingsRow("外观", appearanceLabel, Icons.Outlined.Palette, p.tintPurple) { choosingAppearance = true }
        }
      }
      item {
        SettingsGroup("桌面小组件") {
          SettingsRow("管理桌面小组件", "添加说明与已有实例配置", Icons.Outlined.Widgets, p.tintTeal, onWidgets)
        }
      }
      item {
        SettingsGroup("关于与帮助") {
          SettingsRow("帮助与关于", "日期、备份、提醒及版本声明", Icons.Outlined.HelpOutline, p.tintGray, onHelp)
        }
      }
      item {
        InsetCard { DestructiveRow("退出登录", vm::logout) }
      }
      item {
        Text(
          "Days Matter " + BuildConfig.VERSION_NAME,
          style = AppType.caption, color = p.labelTertiary,
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
      }
    }
  )

  if (confirmingExport) {
    AppDialog(
      title = "导出账号备份",
      confirmLabel = "选择保存位置",
      onConfirm = { confirmingExport = false; onExport() },
      onDismiss = { confirmingExport = false },
      confirmEnabled = !vm.busy
    ) {
      Text("把账号中的日子保存为 JSON 文件。", style = AppType.footnote, color = p.labelSecondary)
      BackupScope()
      SettingsNote("可能包含 Webhook 地址与凭据，请妥善保管。")
    }
  }
  if (editing) {
    AppDialog(
      title = "编辑资料",
      confirmLabel = if (vm.savingProfile) "保存中…" else "保存",
      confirmEnabled = !vm.busy,
      onDismiss = { if (!vm.savingProfile) editing = false },
      onConfirm = {
        if (nickname.isBlank() || email.isBlank()) vm.showMessage("昵称和邮箱不能为空")
        else vm.saveProfile(nickname, email) { editing = false }
      }
    ) {
      Text("昵称用于展示，邮箱用于登录。", style = AppType.footnote, color = p.labelSecondary)
      InsetCard {
        Column {
          AppTextField(nickname, { nickname = it }, "昵称", required = true, enabled = !vm.savingProfile)
          GroupDivider()
          AppTextField(email, { email = it }, "邮箱", required = true, enabled = !vm.savingProfile)
        }
      }
    }
  }
  if (choosingAppearance) {
    AppDialog(
      title = "外观",
      confirmLabel = null,
      onDismiss = { choosingAppearance = false },
      onConfirm = { choosingAppearance = false }
    ) {
      Text("仅应用于当前设备；小组件可单独设置配色。", style = AppType.footnote, color = p.labelSecondary)
      InsetCard {
        Column {
          listOf(
            Triple(AppearanceMode.LIGHT, "浅色模式", "始终使用浅色外观"),
            Triple(AppearanceMode.DARK, "深色模式", "始终使用深色外观"),
            Triple(AppearanceMode.SYSTEM, "跟随系统", "随设备设置自动切换")
          ).forEachIndexed { index, (mode, title, description) ->
            if (index > 0) GroupDivider(startInset = 16.dp)
            Row(
              Modifier.fillMaxWidth()
                .selectable(
                  selected = vm.appearanceMode == mode,
                  role = Role.RadioButton
                ) {
                  vm.updateAppearanceMode(mode)
                  choosingAppearance = false
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = AppType.body, color = p.label)
                Text(description, style = AppType.caption, color = p.labelSecondary)
              }
              if (vm.appearanceMode == mode) {
                Icon(Icons.Default.Check, "已选择", tint = p.accent, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun Avatar(name: String) {
  val p = AppTheme.colors
  Box(
    Modifier.size(54.dp).clip(CircleShape).background(p.accentSoft),
    contentAlignment = Alignment.Center
  ) {
    val initial = name.trim().firstOrNull()?.toString()
    if (initial != null) {
      Text(initial, style = AppType.title2, color = p.accent)
    } else {
      Icon(Icons.Outlined.Person, "默认头像", tint = p.accent, modifier = Modifier.size(26.dp))
    }
  }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SectionLabel(title)
    InsetCard { Column { content() } }
  }
}

@Composable
private fun SettingsRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  tint: Color,
  onClick: () -> Unit
) {
  ListRow(
    title = title,
    subtitle = subtitle,
    leading = { IconTile(tint, icon = icon) },
    showChevron = true,
    onClick = onClick
  )
}

/* ---------------------------------------------------------------------------
 * Shared dialogs and states
 * ------------------------------------------------------------------------- */

@Composable
fun ConfirmDeleteDialog(title: String, body: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
  AppDialog(
    title = title,
    message = body,
    confirmLabel = "删除",
    destructive = true,
    onConfirm = onConfirm,
    onDismiss = onDismiss
  )
}

@Composable
fun AppDialog(
  title: String,
  confirmLabel: String?,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  message: String? = null,
  confirmEnabled: Boolean = true,
  destructive: Boolean = false,
  dismissLabel: String? = "取消",
  content: (@Composable () -> Unit)? = null
) {
  val p = AppTheme.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = modifier,
    containerColor = p.surfaceRaised,
    shape = RoundedCornerShape(24.dp),
    title = { Text(title, style = AppType.headline, color = p.label) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        message?.let { Text(it, style = AppType.footnote, color = p.labelSecondary) }
        content?.invoke()
      }
    },
    confirmButton = {
      if (confirmLabel != null) {
        TextButton(onClick = onConfirm, enabled = confirmEnabled) {
          Text(confirmLabel, style = AppType.body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = if (destructive) p.danger else p.accent)
        }
      }
    },
    dismissButton = {
      if (dismissLabel != null) {
        TextButton(onClick = onDismiss) {
          Text(dismissLabel, style = AppType.body, color = p.accent)
        }
      }
    }
  )
}

@Composable
fun EmptyState(text: String) {
  Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    Text(text, style = AppType.body, color = AppTheme.colors.labelSecondary)
  }
}