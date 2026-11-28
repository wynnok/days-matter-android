package top.zwtx.daysmatter.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/** 提前提醒天数允许的最大值，与网页端 `advance_days` 的校验范围保持一致。 */
const val MAX_ADVANCE_DAYS = 365

/** 把用户输入解析成合法天数；空白、非数字或超出 0–365 时返回 null。 */
fun parseAdvanceDays(raw: String): Int? {
  val text = raw.trim()
  if (text.isEmpty() || text.any { it !in '0'..'9' }) return null
  return text.toIntOrNull()?.takeIf { it in 0..MAX_ADVANCE_DAYS }
}

/** 行内展示用的文案，例如 "7 天"。 */
fun advanceDaysLabel(days: Int): String = "$days 天"

/** 提前提醒天数的输入控件：只接受数字，超出 0–365 时在下方给出提示文案。 */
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
      { input -> onDraftChange(input.filter { it in '0'..'9' }) },
      label,
      required = true,
      supporting = if (invalid) "请输入 0–" + MAX_ADVANCE_DAYS + " 的整数天" else null,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
  }
}

/** 提前提醒天数：点开弹窗手动输入，替代原来 1–7 天的固定选项。 */
@Composable
fun AdvanceDaysField(
  label: String,
  days: Int,
  onChange: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  var editing by remember { mutableStateOf(false) }
  var draft by remember(days, editing) { mutableStateOf(days.toString()) }
  FieldValueRow(
    label = label,
    value = advanceDaysLabel(days),
    onClick = {
      draft = days.toString()
      editing = true
    },
    modifier = modifier
  )
  if (editing) {
    val parsed = parseAdvanceDays(draft)
    AppDialog(
      title = label,
      message = "可提前 0–" + MAX_ADVANCE_DAYS + " 天提醒，0 表示当天提醒",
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
