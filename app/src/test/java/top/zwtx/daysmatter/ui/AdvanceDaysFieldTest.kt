package top.zwtx.daysmatter.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 提前提醒天数自定义输入：验证可以输入超过旧 7 天上限的值，越界值给出提示，行内展示跟着当前值走。
 *
 * 弹窗本身不做交互测试：Material3 文本框位于 Dialog 窗口时，Robolectric 的 Compose 空闲检测会一直失败
 * （AppNotIdleException），这是测试环境的限制，与实现无关；弹窗内的输入控件 AdvanceDaysInput 已单独覆盖。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class AdvanceDaysFieldTest {
  @get:Rule val compose = createComposeRule()

  private fun mountInput(initial: String) {
    compose.setContent {
      var draft by androidx.compose.runtime.remember { mutableStateOf(initial) }
      DaysMatterTheme(false) {
        AdvanceDaysInput("提前天数", draft, { draft = it })
      }
    }
  }

  @Test
  fun typedValueBeyondTheOldSevenDayLimitIsAccepted() {
    mountInput("7")
    compose.onNodeWithContentDescription("提前天数").performTextReplacement("30")
    compose.onNodeWithContentDescription("提前天数").assertTextEquals("30")
  }

  @Test
  fun commaSeparatedDaysCanBeEntered() {
    mountInput("7")
    compose.onNodeWithContentDescription("提前天数").performTextReplacement("7，3,0")
    compose.onNodeWithContentDescription("提前天数").assertTextEquals("7，3,0")
  }

  @Test
  fun valueOutsideTheSharedWindowShowsHint() {
    mountInput("7")
    compose.onNodeWithContentDescription("提前天数").performTextReplacement("366")
    compose.onNodeWithText("请输入 0–365 的整数，用逗号分隔").assertExists()
  }

  @Test
  fun rowShowsCurrentValue() {
    compose.setContent {
      DaysMatterTheme(false) {
        AdvanceDaysField("提前提醒", listOf(7, 3, 0), {})
      }
    }
    compose.onNodeWithContentDescription("选择提前提醒，当前为提前 7、3 天、当天").assertExists()
  }
}
