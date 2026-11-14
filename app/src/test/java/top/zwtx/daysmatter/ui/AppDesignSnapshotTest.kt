package top.zwtx.daysmatter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import org.json.JSONArray
import org.json.JSONObject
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
import top.zwtx.daysmatter.data.ApiClient
import top.zwtx.daysmatter.data.LocalStore
import top.zwtx.daysmatter.data.Session
import top.zwtx.daysmatter.data.Snapshot
import top.zwtx.daysmatter.data.forDisplay
import java.time.LocalDate
import java.time.ZoneId

/** Renders the redesigned surfaces to build/ui-previews for visual review. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppDesignSnapshotTest {
  @get:Rule val keys = TestKeyStore()
  @get:Rule val compose = createComposeRule()
  private lateinit var vm: MainViewModel

  private fun day(offset: Long): String =
    LocalDate.now(ZoneId.of("Asia/Shanghai")).plusDays(offset).toString()

  @Before fun seed() {
    val app = RuntimeEnvironment.getApplication()
    val categories = JSONArray()
      .put(JSONObject().put("category_id", 1).put("category_name", "生活")
        .put("color", "#FF6B35").put("icon", "home"))
      .put(JSONObject().put("category_id", 2).put("category_name", "工作")
        .put("color", "#0C8599").put("icon", "briefcase"))
      .put(JSONObject().put("category_id", 3).put("category_name", "旅行")
        .put("color", "#6366F1").put("icon", "plane"))
      .put(JSONObject().put("category_id", 4).put("category_name", "纪念")
        .put("color", "#D6336C").put("icon", "heart"))
    val sub = JSONObject().put("sub_event_id", 11).put("parent_event_id", 1)
      .put("event_name", "出发").put("target_date", day(12)).put("server_next_occurrence", day(12))
    val events = JSONArray()
      .put(JSONObject().put("event_id", 1).put("event_name", "去京都看红叶").put("category_id", 3)
        .put("category_name", "旅行").put("category_color", "#6366F1").put("category_icon", "plane")
        .put("repeat_type", 0).put("top_flag", 0).put("target_date", day(12))
        .put("server_next_occurrence", day(12)).put("sub_event_list", JSONArray().put(sub)))
      .put(JSONObject().put("event_id", 2).put("event_name", "妈妈的生日").put("category_id", 4)
        .put("category_name", "纪念").put("category_color", "#D6336C").put("category_icon", "heart")
        .put("repeat_type", 4).put("repeat_value", 1).put("top_flag", 1)
        .put("target_date", day(3)).put("server_next_occurrence", day(3))
        .put("remind_flag", 0).put("remind_channel_id", 1).put("advance_days", 1)
        .put("remind_time", "09:00:00"))
      .put(JSONObject().put("event_id", 3).put("event_name", "项目上线").put("category_id", 2)
        .put("category_name", "工作").put("category_color", "#0C8599").put("category_icon", "briefcase")
        .put("target_date", day(0)).put("server_next_occurrence", day(0)))
      .put(JSONObject().put("event_id", 4).put("event_name", "搬进新家").put("category_id", 1)
        .put("category_name", "生活").put("category_color", "#FF6B35").put("category_icon", "home")
        .put("target_date", day(-20)).put("server_next_occurrence", day(-20)))
      .put(JSONObject().put("event_id", 5).put("event_name", "读完《百年孤独》").put("category_id", 1)
        .put("category_name", "生活").put("category_color", "#FF6B35").put("category_icon", "home")
        .put("target_date", day(45)).put("server_next_occurrence", day(45)))
      .put(JSONObject().put("event_id", 6).put("event_name", "年假出发").put("category_id", 3)
        .put("category_name", "旅行").put("category_color", "#6366F1").put("category_icon", "plane")
        .put("repeat_type", 3).put("repeat_value", 1).put("target_date", day(200))
        .put("server_next_occurrence", JSONObject.NULL))
    val channels = JSONArray().put(JSONObject().put("channel_id", 1).put("channel_name", "工作群通知")
      .put("account", "https://example.com/hook/very-long-token-value").put("format_type", "wecom")
      .put("is_active", 1).put("has_auth_token", 1))
    val store = LocalStore(app)
    store.saveSession(Session(7, "林见夏", "lin@example.com", "synthetic-token"))
    store.saveSnapshot(7, Snapshot.fromJson(JSONObject().put("synced_at", System.currentTimeMillis())
      .put("profile", JSONObject().put("nickname", "林见夏").put("email", "lin@example.com"))
      .put("categories", categories).put("events", events).put("channels", channels)))
    vm = MainViewModel(app, ApiClient("http://127.0.0.1:1"))
  }

  private fun displaySnapshot(): Snapshot? =
    vm.snapshot?.let { snapshot -> snapshot.copy(events = snapshot.events.map { it.forDisplay() }) }

  @Composable
  private fun Home(dark: Boolean, grid: Boolean = false) {
    val haze = HazeState()
    DaysMatterTheme(dark) {
      Box(Modifier.fillMaxSize()) {
        HomeScreen(
          snapshot = displaySnapshot(), grid = grid, offline = false, syncFailed = false,
          refreshing = false, categoryFilter = 0, onRefresh = {}, onEventClick = {},
          onCategorySelect = {}, onManageCategories = {}, onGridChange = {},
          hazeState = haze
        )
        FloatingTabBar("home", haze, {}, {}, {}, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
      }
    }
  }

  @Test fun homeLight() {
    compose.setContent { Home(dark = false) }
    capture("new-home-light.png")
  }

  @Test fun homeDark() {
    compose.setContent { Home(dark = true) }
    capture("new-home-dark.png")
  }

  @Test fun homeScrolled() {
    compose.setContent { Home(dark = false) }
    compose.onRoot().performTouchInput { swipeUp(startY = 700f, endY = 220f) }
    compose.waitForIdle()
    capture("new-home-scrolled.png")
  }

  @Test fun homeScrolledDark() {
    compose.setContent { Home(dark = true) }
    compose.onRoot().performTouchInput { swipeUp(startY = 700f, endY = 220f) }
    compose.waitForIdle()
    capture("new-home-scrolled-dark.png")
  }

  @Test fun homeEmpty() {
    compose.setContent {
      DaysMatterTheme(false) {
        Box(Modifier.fillMaxSize()) {
          HomeScreen(
            snapshot = displaySnapshot()?.copy(events = emptyList()), grid = false, offline = false,
            syncFailed = false, refreshing = false, categoryFilter = 0, onRefresh = {}, onEventClick = {},
            onCategorySelect = {}, onManageCategories = {}, onGridChange = {}
          )
          FloatingTabBar("home", HazeState(), {}, {}, {}, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
        }
      }
    }
    capture("new-home-empty.png")
  }

  @Test fun detailWithRules() {
    compose.setContent {
      DaysMatterTheme(false) {
        EventDetailScreen(vm, 2, {}, {}, displaySnapshot())
      }
    }
    capture("new-detail-rules.png")
  }

  @Test fun iconSheet() {
    compose.setContent { DaysMatterTheme(false) { CategoryEditorScreen(vm, 3, {}) } }
    compose.onNodeWithText("分类图标").performClick()
    compose.waitForIdle()
    capture("new-icon-sheet.png")
  }

  @Test fun homeGrid() {
    compose.setContent { Home(dark = false, grid = true) }
    capture("new-home-grid.png")
  }

  @Test fun detail() {
    compose.setContent {
      DaysMatterTheme(false) {
        EventDetailScreen(vm, 1, {}, {}, displaySnapshot())
      }
    }
    capture("new-detail-light.png")
    compose.runOnIdle {}
  }

  @Test fun profile() {
    val haze = HazeState()
    compose.setContent {
      DaysMatterTheme(false) {
        Box(Modifier.fillMaxSize()) {
          ProfileScreen(vm, {}, {}, {}, hazeState = haze)
          FloatingTabBar("profile", haze, {}, {}, {}, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
        }
      }
    }
    capture("new-profile-light.png")
    compose.onNodeWithText("外观").performClick()
    capture("new-appearance-dialog.png")
  }

  @Test fun auth() {
    compose.setContent {
      DaysMatterTheme(false) {
        AuthScreen(vm, Modifier.fillMaxSize())
      }
    }
    capture("new-auth-light.png")
  }

  @Test fun categories() {
    compose.setContent { DaysMatterTheme(false) { CategoryListScreen(vm, {}, {}) } }
    capture("new-categories-light.png")
  }

  @Test fun categoriesDark() {
    compose.setContent { DaysMatterTheme(true) { CategoryListScreen(vm, {}, {}) } }
    capture("new-categories-dark.png")
  }

  @Test fun categoryEditor() {
    compose.setContent { DaysMatterTheme(false) { CategoryEditorScreen(vm, 3, {}) } }
    capture("new-category-editor-light.png")
  }

  @Test fun eventForm() {
    compose.setContent { DaysMatterTheme(false) { EventEditorScreen(vm, 2, {}) } }
    capture("new-event-form-light.png")
  }

  @Test fun eventFormDark() {
    compose.setContent { DaysMatterTheme(true) { EventEditorScreen(vm, 2, {}) } }
    capture("new-event-form-dark.png")
  }

  @Test fun widgetConfig() {
    compose.setContent {
      top.zwtx.daysmatter.widget.WidgetConfigurationScreen(
        upcoming = false,
        signedIn = true,
        snapshot = displaySnapshot(),
        selected = 2,
        onSelectEvent = {},
        window = 7,
        onSelectWindow = {},
        categoryId = 0,
        onSelectCategory = {},
        appearance = top.zwtx.daysmatter.data.AppearanceMode.SYSTEM,
        onSelectAppearance = {},
        error = null,
        canSave = true,
        onSave = {},
        onCancel = {},
        onOpenApp = {},
        preview = {
          Box(
            Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp))
              .background(AppTheme.colors.surface)
          )
        }
      )
    }
    capture("new-widget-config.png")
  }

  @Test fun channels() {
    compose.setContent { DaysMatterTheme(false) { ChannelListScreen(vm, {}, {}) } }
    capture("new-channels-light.png")
  }

  @Test fun reminders() {
    compose.setContent { DaysMatterTheme(false) { LocalReminderScreen(vm, {}) } }
    capture("new-reminders-light.png")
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