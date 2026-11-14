package top.zwtx.daysmatter.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w320dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FloatingTabBarTest {
  @get:Rule val compose = createComposeRule()

  @Test fun tabsExposeSelectionAndAllThreeActionsRemainReachable() {
    val page = mutableStateOf("home")
    var additions = 0
    compose.setContent {
      DaysMatterTheme(false) {
        FloatingTabBar(
          page.value, remember { HazeState() },
          onHome = { page.value = "home" },
          onAdd = { additions++ },
          onProfile = { page.value = "profile" }
        )
      }
    }
    compose.onNodeWithText("记录").assertIsSelected()
    compose.onNodeWithText("我的").assertIsNotSelected().performClick()
    compose.onNodeWithText("我的").assertIsSelected()
    compose.onNodeWithText("记录").assertIsNotSelected().performClick()
    compose.onNodeWithText("记录").assertIsSelected()
    compose.onNodeWithContentDescription("添加倒数日").performClick()
    compose.runOnIdle { assertEquals(1, additions) }
  }

  @Test fun narrowScreenAndLargeTextKeepAllControlsVisibleInBothThemes() {
    val dark = mutableStateOf(false)
    compose.setContent {
      val density = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
        DaysMatterTheme(dark.value) {
          Box(Modifier.fillMaxSize()) {
            FloatingTabBar(
              "home", remember { HazeState() }, {}, {}, {},
              Modifier.align(Alignment.BottomCenter)
            )
          }
        }
      }
    }
    for (night in listOf(false, true)) {
      compose.runOnIdle { dark.value = night }
      compose.onNodeWithText("记录").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
      compose.onNodeWithText("我的").assertIsDisplayed().assertWidthIsAtLeast(48.dp)
      compose.onNodeWithContentDescription("添加倒数日").assertIsDisplayed()
        .assertHeightIsAtLeast(44.dp).assertWidthIsAtLeast(48.dp)
    }
  }
}
