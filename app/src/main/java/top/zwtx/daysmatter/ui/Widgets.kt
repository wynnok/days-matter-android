package top.zwtx.daysmatter.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun categoryColor(value: String): Color = try {
  Color(android.graphics.Color.parseColor(value))
} catch (_: Exception) {
  LightPalette.categoryFallback
}

/** Category glyph. [bare] draws just the tinted symbol, used inside filter pills. */
@Composable
fun CategoryIcon(
  identifier: String,
  color: String,
  size: Dp = 24.dp,
  bare: Boolean = false,
  tintOverride: Color? = null
) {
  Icon(
    painter = painterResource(CategoryIconResources.drawable(identifier)),
    contentDescription = null,
    tint = tintOverride ?: categoryColor(color),
    modifier = Modifier.size(size).then(if (bare) Modifier else Modifier.padding(2.dp))
  )
}

/** Solid category tile with a white glyph, sized for list rows. */
@Composable
fun CategoryGlyph(identifier: String, color: String, size: Dp = 34.dp, radius: Dp = 10.dp) {
  Box(
    Modifier.size(size).clip(RoundedCornerShape(radius)).background(categoryColor(color)),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      painter = painterResource(CategoryIconResources.drawable(identifier)),
      contentDescription = null,
      tint = Color.White.copy(alpha = 0.96f),
      modifier = Modifier.size(size * 0.52f)
    )
  }
}

@Composable
fun OfflineBanner(syncedAt: Long?) {
  val time = formatSyncTime(syncedAt)
  val p = AppTheme.colors
  Row(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(AppMetric.tileRadius))
      .background(p.fill).padding(horizontal = 12.dp, vertical = 9.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(p.labelTertiary))
    Text(
      if (time == null) "当前离线，暂无已同步数据。请联网后重试。"
      else "当前离线，显示 $time 同步的缓存数据。编辑需要联网。",
      style = AppType.caption, color = p.labelSecondary, modifier = Modifier.weight(1f)
    )
  }
}

fun formatSyncTime(syncedAt: Long?): String? = syncedAt?.takeIf { it > 0 }?.let {
  SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).apply {
    timeZone = TimeZone.getTimeZone("Asia/Shanghai")
  }.format(Date(it))
}

fun daysLabel(days: Int?): String = when {
  days == null -> pendingDateLabel(0)
  days == 0 -> "就是今天"
  days > 0 -> "还有 $days 天"
  else -> "已过 " + (-days) + " 天"
}

fun pendingDateLabel(repeatType: Int): String =
  if (repeatType != 0) "待同步下一次日期" else "日期待同步"

@Composable
fun FormFieldLabel(text: String, required: Boolean = false) {
  val p = AppTheme.colors
  Text(buildAnnotatedString {
    append(text)
    if (required) {
      append(" ")
      withStyle(SpanStyle(color = p.danger)) { append("*") }
    }
  }, style = AppType.footnote, color = p.labelSecondary)
}

@Composable
fun SelectionField(
  label: String,
  selected: String,
  choices: List<Pair<String, String>>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
  required: Boolean = false
) {
  var sheet by remember { mutableStateOf(false) }
  val current = choices.firstOrNull { it.first == selected }?.second ?: "请选择"
  FieldValueRow(
    label = label,
    value = current,
    onClick = { sheet = true },
    modifier = modifier,
    required = required,
    contentDescription = "选择" + label + "，当前为" + current
  )
  if (sheet) {
    OptionSheet(
      title = label,
      options = choices,
      selected = selected,
      onSelect = onSelect,
      onDismiss = { sheet = false }
    )
  }
}

@Composable
fun SolarDateField(label: String, value: String, onChange: (String) -> Unit, required: Boolean = false) {
  val context = LocalContext.current
  val initial = runCatching { LocalDate.parse(value) }.getOrElse { LocalDate.now() }
  FieldValueRow(
    label = label,
    value = readableOrRaw(value),
    onClick = {
      DatePickerDialog(
        context,
        { _, year, month, day -> onChange("%04d-%02d-%02d".format(year, month + 1, day)) },
        initial.year, initial.monthValue - 1, initial.dayOfMonth
      ).show()
    },
    required = required,
    icon = Icons.Outlined.CalendarToday
  )
}

@Composable
fun TimeField(label: String, value: String, onChange: (String) -> Unit) {
  val context = LocalContext.current
  val parts = value.split(':')
  val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
  val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
  FieldValueRow(
    label = label,
    value = value.take(5),
    onClick = {
      TimePickerDialog(context, { _, selectedHour, selectedMinute ->
        onChange("%02d:%02d".format(selectedHour, selectedMinute))
      }, hour, minute, true).show()
    },
    icon = Icons.Outlined.Schedule
  )
}

fun readableOrRaw(value: String): String = runCatching {
  LocalDate.parse(value).format(java.time.format.DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA))
}.getOrDefault(value)

@Composable
fun FormSection(title: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SectionLabel(title)
    InsetCard { Column(Modifier.fillMaxWidth()) { content() } }
  }
}

/** Small inline hint with a leading symbol, used under forms and settings groups. */
@Composable
fun InlineHint(text: String, modifier: Modifier = Modifier) {
  Text(text, style = AppType.caption, color = AppTheme.colors.labelSecondary,
    modifier = modifier.padding(horizontal = 4.dp))
}
