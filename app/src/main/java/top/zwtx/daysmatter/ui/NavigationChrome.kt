package top.zwtx.daysmatter.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import top.zwtx.daysmatter.data.Category
import top.zwtx.daysmatter.R

internal val FloatingTabBottomGap = 10.dp

@Composable
private fun floatingTabHeight() = with(LocalDensity.current) {
  val contentHeight = AppMetric.tabIconSize + AppType.tabLabel.lineHeight.toDp() +
    2.dp + AppMetric.tabBarInset * 4
  maxOf(AppMetric.tabBarHeight, contentHeight)
}

@Composable
internal fun floatingTabContentClearance() = floatingTabHeight() + FloatingTabBottomGap + 30.dp

@Composable
fun HomeTopActions(grid: Boolean, onGridChange: () -> Unit) {
  NavIconButton(
    icon = if (grid) Icons.Default.ViewAgenda else Icons.Default.ViewModule,
    description = "切换布局",
    onClick = onGridChange
  )
}

/**
 * The category filter strip that sits inside the home header: always reachable,
 * horizontally scrollable, with a fixed entry point for managing categories.
 */
@Composable
fun CategoryStrip(
  categories: List<Category>,
  counts: Map<Int, Int>,
  selected: Int,
  onSelect: (Int) -> Unit,
  onManage: () -> Unit,
  modifier: Modifier = Modifier
) {
  val p = AppTheme.colors
  val scroll = rememberScrollState()
  Row(
    modifier.fillMaxWidth().height(AppMetric.chipHeight + 8.dp).padding(bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(Modifier.weight(1f).fillMaxHeight()) {
      Row(
        Modifier.fillMaxSize().horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        FilterPill(
          label = "全部",
          count = counts[-1] ?: 0,
          selected = selected == 0,
          onClick = { onSelect(0) }
        )
        categories.forEach { category ->
          FilterPill(
            label = category.name,
            count = counts[category.id] ?: 0,
            selected = selected == category.id,
            onClick = { onSelect(category.id) },
            glyph = {
              CategoryIcon(category.icon, category.color, size = 14.dp, bare = true,
                tintOverride = if (selected == category.id) p.canvas else null)
            }
          )
        }
          Spacer(Modifier.width(2.dp))
      }
      Box(
        Modifier.align(Alignment.CenterEnd).width(22.dp).fillMaxHeight()
          .background(Brush.horizontalGradient(listOf(Color.Transparent, p.canvas)))
      )
    }
    Spacer(Modifier.width(8.dp))
    TapArea(
      onClick = onManage,
      role = Role.Button,
      scale = 0.96f,
      modifier = Modifier.height(AppMetric.chipHeight)
        .semantics { contentDescription = "管理分类" }
    ) {
      Row(
        Modifier.fillMaxHeight().clip(CircleShape).background(p.fill)
          .border(AppMetric.hairline, p.separator, CircleShape)
          .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        Icon(Icons.Outlined.Tune, null, tint = p.labelSecondary, modifier = Modifier.size(14.dp))
        Text("管理", style = AppType.footnote.copy(fontWeight = FontWeight.SemiBold), color = p.labelSecondary)
      }
    }
  }
}

@Composable
fun GlassCapsule(
  hazeState: HazeState,
  modifier: Modifier = Modifier,
  shape: androidx.compose.ui.graphics.Shape = CircleShape,
  content: @Composable BoxScope.() -> Unit
) {
  val p = AppTheme.colors
  Box(
    modifier
      .shadow(12.dp, shape, ambientColor = p.glassShadow.copy(alpha = 0.08f), spotColor = p.glassShadow.copy(alpha = 0.12f))
      .clip(shape)
      .hazeEffect(
        state = hazeState,
        style = HazeStyle(
          backgroundColor = p.canvas,
          tints = listOf(HazeTint(p.glass)),
          blurRadius = AppMetric.glassBlurRadius,
          noiseFactor = 0f,
          fallbackTint = HazeTint(p.surface.copy(alpha = 0.94f))
        )
      )
      .background(
        Brush.verticalGradient(
          0f to p.glassHighlight.copy(alpha = if (p.isDark) 0.08f else 0.24f),
          0.42f to Color.Transparent,
          1f to p.glassHighlight.copy(alpha = if (p.isDark) 0.03f else 0.08f)
        )
      )
      .border(
        1.dp,
        Brush.linearGradient(
          0f to p.glassHighlight.copy(alpha = 0.8f),
          0.28f to p.glassEdge,
          0.62f to p.glassHighlight.copy(alpha = 0.12f),
          1f to p.glassHighlight.copy(alpha = 0.52f)
        ),
        shape
      ),
    content = content
  )
}

@Composable
fun FloatingTabBar(
  selectedPage: String,
  hazeState: HazeState,
  onHome: () -> Unit,
  onAdd: () -> Unit,
  onProfile: () -> Unit,
  modifier: Modifier = Modifier
) {
  val p = AppTheme.colors
  val height = floatingTabHeight()
  Box(modifier.fillMaxWidth().padding(horizontal = AppMetric.gutter).navigationBarsPadding()) {
    GlassCapsule(hazeState) {
      Row(
        Modifier.fillMaxWidth().height(height).padding(AppMetric.tabBarInset).semantics { selectableGroup() },
        verticalAlignment = Alignment.CenterVertically
      ) {
        TabItem("记录", selectedPage == "home", Icons.AutoMirrored.Filled.EventNote, onHome, Modifier.weight(1f))
        Box(Modifier.width(76.dp), contentAlignment = Alignment.Center) {
          TapArea(
            onClick = onAdd,
            role = Role.Button,
            scale = 0.92f,
            modifier = Modifier.size(AppMetric.tabAddWidth, AppMetric.tabAddHeight)
          ) {
            Box(
              Modifier.fillMaxSize().clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(p.accent.copy(alpha = 0.78f), p.accent)))
                .background(Brush.verticalGradient(listOf(p.glassHighlight.copy(alpha = 0.22f), Color.Transparent)))
                .border(AppMetric.hairline, p.glassHighlight.copy(alpha = 0.32f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(painterResource(R.drawable.ic_action_add), "添加倒数日",
                tint = p.onAccent, modifier = Modifier.size(26.dp))
            }
          }
        }
        TabItem("我的", selectedPage == "profile", Icons.Default.Person, onProfile, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun TabItem(
  label: String,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val p = AppTheme.colors
  val foreground by animateColorAsState(
    if (selected) p.glassSelectedLabel else p.label,
    animationSpec = androidx.compose.animation.core.tween(Motion.fade), label = "tabForeground"
  )
  val indicator by animateColorAsState(
    if (selected) p.glassSelection else Color.Transparent,
    animationSpec = androidx.compose.animation.core.tween(Motion.fade), label = "tabIndicator"
  )
  Box(modifier, contentAlignment = Alignment.Center) {
    TapArea(
      onClick = onClick, role = Role.Tab, scale = 0.94f,
      modifier = Modifier.widthIn(max = 112.dp).fillMaxWidth().fillMaxHeight()
        .semantics { this.selected = selected }
    ) {
      Column(
        Modifier.fillMaxSize().clip(CircleShape).background(indicator),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Icon(icon, null, tint = foreground, modifier = Modifier.size(AppMetric.tabIconSize))
        Text(
          label, color = foreground,
          style = if (selected) AppType.tabLabel.copy(fontWeight = FontWeight.SemiBold) else AppType.tabLabel
        )
      }
    }
  }
}

@Composable
fun SyncFailureCard(onRetry: () -> Unit, retrying: Boolean, modifier: Modifier = Modifier) {
  val p = AppTheme.colors
  InsetCard(modifier = modifier) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text("同步失败，显示上次成功获取的数据", style = AppType.footnote, color = p.label)
      TextAction(if (retrying) "正在重试…" else "重试同步", onRetry, enabled = !retrying)
    }
  }
}
