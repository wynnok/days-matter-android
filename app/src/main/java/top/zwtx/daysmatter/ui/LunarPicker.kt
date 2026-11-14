package top.zwtx.daysmatter.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nlf.calendar.Lunar
import com.nlf.calendar.LunarMonth
import com.nlf.calendar.LunarYear
import com.nlf.calendar.Solar
import java.time.LocalDate

fun lunarLabel(solarDate: String): String? = try {
  val date = LocalDate.parse(solarDate)
  val lunar = Solar.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunar
  "农历 " + lunar.year + " 年" + lunar.monthInChinese + "月" + lunar.dayInChinese
} catch (_: Exception) {
  null
}

@Composable
fun LunarPickerDialog(initialSolarDate: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
  val initialLunar = remember(initialSolarDate) {
    runCatching {
      val date = LocalDate.parse(initialSolarDate)
      Solar.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunar
    }.getOrNull()
  }
  var yearText by remember(initialSolarDate) { mutableStateOf((initialLunar?.year ?: LocalDate.now().year).toString()) }
  val year = yearText.toIntOrNull()?.takeIf { it in 1900..2100 }
  val months = remember(year) {
    year?.let { runCatching { LunarYear.fromYear(it).monthsInYear.map { month -> month.month } }.getOrNull() }
      ?: (1..12).toList()
  }
  var month by remember(initialSolarDate) { mutableIntStateOf(initialLunar?.month ?: 1) }
  val selectedMonth = month.takeIf { it in months } ?: months.first()
  val dayCount = remember(year, selectedMonth) {
    year?.let { runCatching { LunarMonth.fromYm(it, selectedMonth).dayCount }.getOrNull() } ?: 30
  }
  var day by remember(initialSolarDate) { mutableIntStateOf(initialLunar?.day ?: 1) }
  val selectedDay = day.coerceIn(1, dayCount)

  AppDialog(
    title = "选择农历日期",
    confirmLabel = "确定",
    confirmEnabled = year != null,
    onConfirm = {
      if (year != null) {
        runCatching { Lunar.fromYmd(year, selectedMonth, selectedDay).solar.toYmd() }
          .onSuccess(onSelect)
      }
    },
    onDismiss = onDismiss
  ) {
    InsetCard {
      Column(Modifier.fillMaxWidth()) {
        AppTextField(yearText, { yearText = it }, "农历年份（1900–2100）", required = true)
        GroupDivider()
        MenuRow(
          label = "月份",
          value = if (selectedMonth < 0) "闰" + (-selectedMonth) + "月" else selectedMonth.toString() + "月",
          choices = months.map {
            it.toString() to if (it < 0) "闰" + (-it) + "月" else it.toString() + "月"
          },
          onSelect = { month = it.toInt() }
        )
        GroupDivider()
        MenuRow(
          label = "日期",
          value = selectedDay.toString() + "日",
          choices = (1..dayCount).map { it.toString() to it.toString() + "日" },
          onSelect = { day = it.toInt() }
        )
      }
    }
  }
}

/** Compact picker row used inside dialogs, where a bottom sheet would stack windows. */
@Composable
private fun MenuRow(
  label: String,
  value: String,
  choices: List<Pair<String, String>>,
  onSelect: (String) -> Unit
) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    Row(
      Modifier.fillMaxWidth().clickable(role = Role.Button) { expanded = true }
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        FieldLabel(label)
        Text(value, style = AppType.body, color = AppTheme.colors.label)
      }
      Icon(Icons.Outlined.ExpandMore, "选择" + label, tint = AppTheme.colors.labelTertiary,
        modifier = Modifier.size(18.dp))
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.widthIn(min = 180.dp, max = 260.dp)
    ) {
      choices.forEach { (raw, title) ->
        DropdownMenuItem(text = { Text(title) }, onClick = { onSelect(raw); expanded = false })
      }
    }
  }
}
