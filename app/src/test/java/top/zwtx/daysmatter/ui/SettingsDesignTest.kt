package top.zwtx.daysmatter.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import top.zwtx.daysmatter.MainViewModel
import top.zwtx.daysmatter.TestKeyStore
import top.zwtx.daysmatter.data.LocalStore
import top.zwtx.daysmatter.data.ApiClient
import top.zwtx.daysmatter.data.Session
import top.zwtx.daysmatter.data.Snapshot

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-night")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsDesignTest {
  @get:Rule val keys = TestKeyStore()
  @get:Rule val compose = createComposeRule()
  private lateinit var vm: MainViewModel

  @Before fun seed() {
    val app = RuntimeEnvironment.getApplication()
    val store = LocalStore(app)
    store.saveSession(Session(7, "测试用户", "test@example.com", "synthetic-token"))
    store.saveSnapshot(7, Snapshot.fromJson(JSONObject().put("synced_at", System.currentTimeMillis())
      .put("profile", JSONObject().put("nickname", "测试用户").put("email", "test@example.com"))
      .put("categories", JSONArray().put(JSONObject().put("category_id", 1).put("category_name", "生活")
        .put("color", "#10B981").put("icon", "folder")))
      .put("events", JSONArray().put(JSONObject().put("event_id", 11).put("event_name", "下一次旅行")
        .put("category_id", 1).put("category_name", "生活").put("server_next_occurrence", java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai")).plusDays(6).toString())))))
    // Keep this rendering fixture on cached data; never call a production backend.
    vm = MainViewModel(app, ApiClient("http://127.0.0.1:1"))
  }

  @Test fun categoryManagementAndEditorUseThemeForegroundInNightMode() {
    var foreground = 0
    var secondary = 0
    val editing = mutableStateOf(false)
    compose.setContent {
      DaysMatterTheme(true) {
        foreground = MaterialTheme.colorScheme.onSurface.toArgb()
        secondary = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
        if (editing.value) {
          CategoryEditorScreen(vm, 1, {}, onBack = { editing.value = false })
        } else {
          CategoryListScreen(vm, {}, { editing.value = true })
        }
      }
    }
    capture("categories-night.png")
    assertUsesColor(compose.onNodeWithText("生活"), foreground)
    assertUsesColor(compose.onNodeWithContentDescription("编辑分类"), foreground)
    compose.onNodeWithContentDescription("编辑分类").performClick()
    compose.onNodeWithText("颜色").performScrollTo()
    assertUsesColor(compose.onNodeWithText("颜色"), secondary, minPixels = 1)
    assertUsesColor(compose.onNodeWithContentDescription("返回"), foreground)
    capture("category-editor-night.png")
  }

  /** Counts exact theme-foreground pixels inside the node's on-screen bounds. */
  private fun assertUsesColor(node: SemanticsNodeInteraction, expected: Int, minPixels: Int = 3) {
    val bounds = node.fetchSemanticsNode().boundsInRoot
    val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
    var pixels = 0
    for (y in bounds.top.toInt() until bounds.bottom.toInt()) for (x in bounds.left.toInt() until bounds.right.toInt()) {
      if (x in 0 until bitmap.width && y in 0 until bitmap.height && bitmap.getPixel(x, y) == expected) pixels++
    }
    assertTrue("暗色页面的文字／图标必须使用主题色，实际匹配像素数：" + pixels, pixels >= minPixels)
  }

  @Test fun settingsPagesShareReadableDayAndNightHierarchy() {
    val page = mutableStateOf("reminders")
    val dark = mutableStateOf(false)
    compose.setContent {
      DaysMatterTheme(dark.value) {
                when (page.value) {
          "reminders" -> LocalReminderScreen(vm, {})
          "widgets" -> WidgetManagementScreen(vm, {})
          "channels" -> ChannelListScreen(vm, {}, {})
          "channel-editor" -> ChannelEditorScreen(vm, null, {})
          "help" -> HelpScreen()
          else -> ProfileScreen(vm, {}, {}, {})
        }
      }
    }
    for (night in listOf(false, true)) {
      compose.runOnIdle { dark.value = night }
      for (screen in listOf("reminders", "widgets", "channels", "channel-editor", "help", "profile")) {
        compose.runOnIdle { page.value = screen }
        capture("$screen-${if (night) "night" else "light"}.png")
        when (screen) {
          "reminders" -> compose.onNodeWithText("同步事件").performScrollTo().assertIsDisplayed()
          "widgets" -> {
            compose.onNodeWithText("近期日程").performScrollTo().performClick()
            compose.onNodeWithText("重要日子").assertIsNotSelected()
            compose.onNodeWithText("近期日程").assertIsSelected()
          }
          "profile" -> {
            compose.onNodeWithText("分类管理").assertDoesNotExist()
            compose.onNodeWithText("设备偏好").performScrollTo().assertIsDisplayed()
          }
          "help" -> {
            compose.onNodeWithText("账号备份").performScrollTo().performClick()
            compose.onNodeWithText("JSON 备份包含", substring = true).assertExists()
            compose.onNodeWithText("查看第三方许可").performScrollTo().assertExists()
          }
        }
      }
    }
  }

  private fun capture(name: String) {
    val output = java.io.File("build/ui-previews").apply { mkdirs() }
    compose.onRoot().captureToImage().asAndroidBitmap().let { bitmap ->
      java.io.File(output, name).outputStream().use {
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
      }
    }
  }
}