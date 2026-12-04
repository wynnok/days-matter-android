package top.zwtx.daysmatter.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import top.zwtx.daysmatter.data.MAX_ADVANCE_DAYS
import top.zwtx.daysmatter.data.normalizeAdvanceDays

fun parseAdvanceDays(raw: String): List<Int>? {
  val days = raw.split(',', '，').map { part ->
    val value = part.trim()
    if (value.isEmpty() || value.any { it !in '0'..'9' }) return null
    value.toIntOrNull() ?: return null
  }
  return normalizeAdvanceDays(days)
}

fun advanceDaysLabel(days: List<Int>): String {
  val offsets = days.filter { it > 0 }
  return listOfNotNull(
    offsets.takeIf { it.isNotEmpty() }?.joinToString("、", prefix = "提前 ", postfix = " 天"),
    "当天".takeIf { 0 in days }
  ).joinToString("、")
}

@Composable
fun AdvanceDaysInput(
  label: String,
  draft: String,
  onDraftChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val invalid = draft.isNotEmpty() && parseAdvanceDays(draft) == null
  InsetCard(modifier) {
    AppTextField(
      draft,
      onDraftChange,
      label,
      required = true,
      supporting = if (invalid) "请输入 0–$MAX_ADVANCE_DAYS 的整数，用逗号分隔" else null
    )
  }
}

@Composable
fun AdvanceDaysField(
  label: String,
  days: List<Int>,
  onChange: (List<Int>) -> Unit,
  modifier: Modifier = Modifier
) {
  var editing by remember { mutableStateOf(false) }
  var draft by remember { mutableStateOf("") }
  FieldValueRow(
    label = label,
    value = advanceDaysLabel(days),
    onClick = {
      draft = days.joinToString(",")
      editing = true
    },
    modifier = modifier
  )
  if (editing) {
    val parsed = parseAdvanceDays(draft)
    AppDialog(
      title = label,
      message = "用逗号分隔，如 7,3,0。每项为 0–$MAX_ADVANCE_DAYS 天，0 表示当天提醒。",
      confirmLabel = "保存",
      confirmEnabled = parsed != null,
      onConfirm = {
        if (parsed != null) onChange(parsed)
        editing = false
      },
      onDismiss = { editing = false }
    ) {
      AdvanceDaysInput("提前天数", draft, { draft = it })
    }
  }
}
