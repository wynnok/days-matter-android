package top.zwtx.daysmatter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

/* ---------------------------------------------------------------------------
 * Surfaces
 * ------------------------------------------------------------------------- */

/** A grouped surface: white in light, graphite in dark, hairline only where needed. */
@Composable
fun InsetCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  shape: Shape = RoundedCornerShape(AppMetric.cardRadius),
  color: Color = AppTheme.colors.surface,
  contentPadding: PaddingValues = PaddingValues(0.dp),
  content: @Composable ColumnScope.() -> Unit
) {
  val p = AppTheme.colors
  val body: @Composable BoxScope.() -> Unit = {
    Column(
      Modifier.fillMaxWidth().clip(shape).background(color)
        .border(AppMetric.hairline, if (p.isDark) p.separator else Color.Transparent, shape)
        .padding(contentPadding),
      content = content
    )
  }
  if (onClick == null) {
    Box(modifier.fillMaxWidth()) { body() }
  } else {
    TapArea(onClick = onClick, modifier = modifier.fillMaxWidth(), highlight = p.label.copy(alpha = 0.04f)) {
      body()
    }
  }
}

@Composable
fun GroupDivider(startInset: Dp = AppMetric.tightGutter, color: Color = AppTheme.colors.separator) {
  HorizontalDivider(
    modifier = Modifier.padding(start = startInset),
    thickness = AppMetric.hairline,
    color = color
  )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
  Row(
    modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text, style = AppType.footnote, color = AppTheme.colors.labelSecondary, modifier = Modifier.weight(1f))
    trailing?.invoke()
  }
}

/* ---------------------------------------------------------------------------
 * Rows
 * ------------------------------------------------------------------------- */

@Composable
fun ListRow(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  leading: (@Composable () -> Unit)? = null,
  value: String? = null,
  trailing: (@Composable () -> Unit)? = null,
  showChevron: Boolean = false,
  divider: Boolean = false,
  titleColor: Color = AppTheme.colors.label,
  titleStyle: TextStyle = AppType.body,
  onClick: (() -> Unit)? = null,
  contentDescription: String? = null
) {
  val p = AppTheme.colors
  val row: @Composable BoxScope.() -> Unit = {
    Row(
      Modifier.fillMaxWidth().heightIn(min = AppMetric.rowHeight)
        .padding(start = AppMetric.tightGutter, end = if (trailing == null && !showChevron) AppMetric.tightGutter else 12.dp,
          top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      leading?.invoke()
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = titleStyle, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
        subtitle?.let {
          Text(it, style = AppType.footnote, color = p.labelSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
      }
      value?.let {
        Text(it, style = AppType.body, color = p.labelSecondary, maxLines = 1)
      }
      trailing?.invoke()
      if (showChevron) Chevron()
    }
    if (divider) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = if (leading != null) 62.dp else AppMetric.tightGutter)) {
      HorizontalDivider(thickness = AppMetric.hairline, color = p.separator)
    }
  }
  val described = if (contentDescription == null) modifier
  else modifier.semantics(mergeDescendants = true) { this.contentDescription = contentDescription }
  if (onClick == null) Box(described.fillMaxWidth()) { row() }
  else TapArea(onClick = onClick, modifier = described.fillMaxWidth(), highlight = p.label.copy(alpha = 0.04f)) { row() }
}

@Composable
fun Chevron(tint: Color = AppTheme.colors.labelTertiary) {
  Icon(
    Icons.AutoMirrored.Filled.KeyboardArrowRight,
    contentDescription = null,
    tint = tint,
    modifier = Modifier.size(18.dp)
  )
}

/** Solid tinted icon square with a white glyph, as used across Apple's settings surfaces. */
@Composable
fun IconTile(
  tint: Color,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  drawable: Int? = null,
  size: Dp = 30.dp,
  radius: Dp = 8.dp,
  glyphSize: Dp = 17.dp,
  glyphTint: Color = Color.White
) {
  Box(
    modifier.size(size).clip(RoundedCornerShape(radius)).background(tint),
    contentAlignment = Alignment.Center
  ) {
    when {
      drawable != null -> Icon(painterResource(drawable), null, tint = glyphTint, modifier = Modifier.size(glyphSize))
      icon != null -> Icon(icon, null, tint = glyphTint, modifier = Modifier.size(glyphSize))
    }
  }
}

/* ---------------------------------------------------------------------------
 * Controls
 * ------------------------------------------------------------------------- */

@Composable
fun TapArea(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  role: Role? = null,
  scale: Float = 0.985f,
  highlight: Color = Color.Transparent,
  content: @Composable BoxScope.() -> Unit
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val focused by interaction.collectIsFocusedAsState()
  val scaleValue by animateFloatAsState(if (pressed && enabled) scale else 1f, Motion.press, label = "tapScale")
  val scaleModifier = if (scaleValue != 1f) {
    Modifier.graphicsLayer { scaleX = scaleValue; scaleY = scaleValue }
  } else Modifier
  Box(
    modifier
      .then(scaleModifier)
      .clickable(
        interactionSource = interaction,
        indication = null,
        enabled = enabled,
        role = role,
        onClick = onClick
      )
  ) {
    content()
    if (pressed && highlight != Color.Transparent) {
      Box(Modifier.matchParentSize().background(highlight))
    }
    if (focused) {
      val ring = AppTheme.colors.accent
      Box(
        Modifier.matchParentSize().drawBehind {
          drawRoundRect(
            color = ring,
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
          )
        }
      )
    }
  }
}

@Composable
fun PrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  loading: Boolean = false
) {
  val p = AppTheme.colors
  val shape = RoundedCornerShape(AppMetric.controlRadius)
  val active = enabled && !loading
  TapArea(
    onClick = onClick,
    enabled = active,
    role = Role.Button,
    scale = 0.98f,
    modifier = modifier.fillMaxWidth().height(AppMetric.controlHeight)
  ) {
    Box(
      Modifier.fillMaxSize().clip(shape)
        .background(if (active) p.accent else p.accent.copy(alpha = 0.32f)),
      contentAlignment = Alignment.Center
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (loading) {
          androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = p.onAccent
          )
        }
        Text(text, style = AppType.headline, color = p.onAccent)
      }
    }
  }
}

@Composable
fun SecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null
) {
  val p = AppTheme.colors
  val shape = RoundedCornerShape(AppMetric.controlRadius)
  TapArea(
    onClick = onClick,
    enabled = enabled,
    role = Role.Button,
    scale = 0.98f,
    modifier = modifier.fillMaxWidth().height(AppMetric.controlHeight)
  ) {
    Row(
      Modifier.fillMaxSize().clip(shape).background(p.fill)
        .border(AppMetric.hairline, p.separator, shape),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      icon?.let {
        Icon(it, null, tint = p.label, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
      }
      Text(text, style = AppType.headline, color = if (enabled) p.label else p.labelTertiary)
    }
  }
}

/**
 * 文字按钮：文字在 44dp 触控区内垂直居中，不贴上沿；与图标按钮同处一行时由调用方对齐两者中线。
 * [horizontalPadding] 是文字两侧的留白；需要让文字与卡片内边距对齐的调用方传 0.dp。
 */
@Composable
fun TextAction(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  color: Color = AppTheme.colors.accent,
  enabled: Boolean = true,
  horizontalPadding: Dp = 2.dp
) {
  TapArea(onClick = onClick, enabled = enabled, role = Role.Button, scale = 0.96f, modifier = modifier) {
    Box(
      Modifier.heightIn(min = 44.dp).padding(horizontal = horizontalPadding, vertical = 6.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(text, style = AppType.callout.copy(fontWeight = FontWeight.SemiBold), color = if (enabled) color else color.copy(alpha = 0.4f))
    }
  }
}

@Composable
fun DestructiveRow(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  contentDescription: String? = null
) {
  val p = AppTheme.colors
  val described = if (contentDescription == null) modifier else modifier.semantics { this.contentDescription = contentDescription }
  TapArea(onClick = onClick, enabled = enabled, role = Role.Button, modifier = described.fillMaxWidth()) {
    Box(Modifier.fillMaxWidth().height(AppMetric.rowHeight), contentAlignment = Alignment.Center) {
      Text(text, style = AppType.body, color = p.danger)
    }
  }
}

@Composable
fun SwitchRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  enabled: Boolean = true,
  contentDescription: String? = null
) {
  val p = AppTheme.colors
  Row(
    modifier.fillMaxWidth().heightIn(min = AppMetric.rowHeight)
      .padding(horizontal = AppMetric.tightGutter, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(title, style = AppType.body, color = p.label)
      subtitle?.let { Text(it, style = AppType.footnote, color = p.labelSecondary) }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
      modifier = if (contentDescription == null) Modifier else Modifier.semantics { this.contentDescription = contentDescription },
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = p.accent,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = p.fillStrong,
        uncheckedBorderColor = Color.Transparent
      )
    )
  }
}

@Composable
fun SegmentedControl(
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val p = AppTheme.colors
  val track = RoundedCornerShape(9.dp)
  BoxWithConstraints(
    modifier.fillMaxWidth().height(34.dp).clip(track).background(p.fill)
  ) {
    val inner = maxWidth - 6.dp
    val segment = inner / options.size
    val offset by animateDpAsState(segment * selectedIndex, Motion.settleDp, label = "segment")
    Box(
      Modifier.offset(x = 3.dp + offset, y = 3.dp).width(segment).fillMaxHeight().padding(vertical = 3.dp)
        .shadow(if (p.isDark) 0.dp else 1.5.dp, RoundedCornerShape(7.dp), clip = false)
        .clip(RoundedCornerShape(7.dp)).background(if (p.isDark) p.fillStrong else p.surfaceRaised)
    )
    Row(Modifier.fillMaxSize()) {
      options.forEachIndexed { index, label ->
        TapArea(
          onClick = { onSelect(index) },
          scale = 1f,
          role = Role.Tab,
          modifier = Modifier.weight(1f).fillMaxHeight()
            .semantics {
              this.selected = index == selectedIndex
            }
        ) {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              label,
              style = AppType.footnote.copy(fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Medium),
              color = if (index == selectedIndex) p.label else p.labelSecondary
            )
          }
        }
      }
    }
  }
}

@Composable
fun FilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  count: Int? = null,
  glyph: (@Composable () -> Unit)? = null
) {
  val p = AppTheme.colors
  val shape = RoundedCornerShape(AppMetric.chipHeight / 2)
  val background = if (selected) p.label else p.surface
  val foreground = if (selected) p.canvas else p.label
  TapArea(
    onClick = onClick,
    role = Role.Tab,
    scale = 0.96f,
    modifier = modifier.height(AppMetric.chipHeight).semantics { this.selected = selected }
  ) {
    Row(
      Modifier.fillMaxHeight().clip(shape).background(background)
        .border(AppMetric.hairline, if (selected) Color.Transparent else p.separator, shape)
        .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      glyph?.invoke()
      Text(label, style = AppType.footnote.copy(fontWeight = FontWeight.SemiBold), color = foreground, maxLines = 1)
      count?.let {
        Text("$it", style = AppType.caption, color = foreground.copy(alpha = 0.55f))
      }
    }
  }
}

/* ---------------------------------------------------------------------------
 * Header and pages
 * ------------------------------------------------------------------------- */

@Composable
fun NavIconButton(
  icon: ImageVector,
  description: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = AppTheme.colors.label
) {
  TapArea(onClick = onClick, role = Role.Button, scale = 0.92f, modifier = modifier.size(44.dp)) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Icon(icon, description, tint = tint, modifier = Modifier.size(21.dp))
    }
  }
}

/** Header row height grows with the font scale so the title never clips. */
@Composable
internal fun headerRowHeight(): Dp = if (LocalDensity.current.fontScale >= 1.3f) 64.dp else 52.dp

@Composable
internal fun headerSubtitleHeight(): Dp = if (LocalDensity.current.fontScale >= 1.3f) 30.dp else 24.dp

@Composable
internal fun headerExpandedHeight(hasSubtitle: Boolean): Dp {
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  return statusTop + headerRowHeight() + (if (hasSubtitle) headerSubtitleHeight() else 0.dp) + 4.dp
}

@Composable
internal fun headerContentTop(hasSubtitle: Boolean): Dp = headerExpandedHeight(hasSubtitle) + 8.dp

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun PageHeader(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  collapsed: Boolean,
  hazeState: HazeState,
  modifier: Modifier = Modifier,
  scrollFraction: Float = if (collapsed) 1f else 0f
) {
  val p = AppTheme.colors
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val rowHeight = headerRowHeight()
  val expanded = headerExpandedHeight(subtitle != null)
  val collapsedHeight = statusTop + rowHeight
  val height by animateDpAsState(if (collapsed) collapsedHeight else expanded, Motion.gentleDp, label = "headerHeight")
  val progress by animateFloatAsState(if (collapsed) 1f else 0f, Motion.settle, label = "headerProgress")
  val titleStart = if (onBack != null) 56.dp else AppMetric.gutter
  // The material tracks the scroll itself, so content never shows through the bar while
  // the collapse animation catches up. At the top it is fully transparent.
  val materialAlpha = maxOf(progress, scrollFraction.coerceIn(0f, 1f))
  val material = if (materialAlpha > 0.001f) {
    Modifier.hazeEffect(
      state = hazeState,
      style = HazeMaterials.ultraThin(containerColor = p.headerGlass.copy(alpha = 0.45f * materialAlpha))
    )
  } else {
    Modifier
  }
  Column(
    modifier.fillMaxWidth().height(height).clipToBounds()
      .then(material)
      .background(p.headerGlass.copy(alpha = 0.92f * materialAlpha))
  ) {
    Spacer(Modifier.height(statusTop))
    Row(
      Modifier.fillMaxWidth().height(rowHeight).padding(start = 6.dp, end = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (onBack != null) {
        NavIconButton(Icons.AutoMirrored.Filled.ArrowBackIos, "返回", onBack)
      } else {
        Spacer(Modifier.width(8.dp))
      }
      Box(Modifier.weight(1f).padding(start = 6.dp), contentAlignment = Alignment.CenterStart) {
        if (progress < 0.99f) {
          Text(
            title,
            style = AppType.largeTitle,
            color = p.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer { alpha = 1f - progress }
          )
        }
        if (progress > 0.02f) {
          Text(
            title,
            style = AppType.headline,
            color = p.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer { alpha = progress }
          )
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        actions()
      }
    }
    if (subtitle != null && progress < 0.99f) {
      Text(
        subtitle,
        style = AppType.footnote,
        color = p.labelSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
          .padding(start = titleStart, end = AppMetric.gutter).padding(bottom = 4.dp)
          .graphicsLayer {
            alpha = 1f - progress
            translationY = -6.dp.toPx() * progress
          }
      )
    }
    Box(Modifier.fillMaxWidth().height(AppMetric.hairline).background(p.separator.copy(alpha = 0.9f * progress)))
  }
}

@Composable
fun AppListPage(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  hazeState: HazeState = remember { HazeState() },
  bottomPadding: Dp = 28.dp,
  listState: LazyListState = rememberLazyListState(),
  horizontalPadding: Dp = AppMetric.gutter,
  refreshing: Boolean = false,
  onRefresh: (() -> Unit)? = null,
  content: LazyListScope.() -> Unit
) {
  val p = AppTheme.colors
  val collapsed by remember(listState) {
    derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 24 }
  }
  val scrollFraction by remember(listState) {
    derivedStateOf {
      if (listState.firstVisibleItemIndex > 0) 1f
      else (listState.firstVisibleItemScrollOffset / 12f).coerceIn(0f, 1f)
    }
  }
  val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  Box(Modifier.fillMaxSize().background(p.canvas)) {
    val list: @Composable () -> Unit = {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().hazeSource(hazeState),
        contentPadding = PaddingValues(
          start = horizontalPadding,
          end = horizontalPadding,
          top = headerContentTop(subtitle != null),
          bottom = bottomPadding + navBottom
        ),
        verticalArrangement = Arrangement.spacedBy(AppMetric.itemGap)
      ) { content() }
    }
    if (onRefresh != null) {
      androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
      ) { list() }
    } else {
      list()
    }
    PageHeader(
      title = title,
      subtitle = subtitle,
      onBack = onBack,
      actions = actions,
      collapsed = collapsed,
      hazeState = hazeState,
      scrollFraction = scrollFraction
    )
  }
}

@Composable
fun AppColumnPage(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  hazeState: HazeState = remember { HazeState() },
  bottomPadding: Dp = 28.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val p = AppTheme.colors
  val scroll = rememberScrollState()
  val collapsed by remember(scroll) { derivedStateOf { scroll.value > 24 } }
  val scrollFraction by remember(scroll) { derivedStateOf { (scroll.value / 12f).coerceIn(0f, 1f) } }
  val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  Box(Modifier.fillMaxSize().background(p.canvas)) {
    Column(
      Modifier.fillMaxSize().hazeSource(hazeState).imePadding().verticalScroll(scroll)
        .padding(
          start = AppMetric.gutter,
          end = AppMetric.gutter,
          top = headerContentTop(subtitle != null),
          bottom = bottomPadding + navBottom
        ),
      verticalArrangement = Arrangement.spacedBy(AppMetric.groupGap)
    ) { content() }
    PageHeader(
      title = title,
      subtitle = subtitle,
      onBack = onBack,
      actions = actions,
      collapsed = collapsed,
      hazeState = hazeState,
      scrollFraction = scrollFraction
    )
  }
}

/* ---------------------------------------------------------------------------
 * Form controls
 * ------------------------------------------------------------------------- */

@Composable
fun FieldLabel(text: String, required: Boolean = false) {
  val p = AppTheme.colors
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text(text, style = AppType.footnote, color = p.labelSecondary)
    if (required) Text(" *", style = AppType.footnote, color = p.danger)
  }
}

@Composable
fun AppTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String? = null,
  required: Boolean = false,
  supporting: String? = null,
  singleLine: Boolean = true,
  minLines: Int = 1,
  enabled: Boolean = true,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  visualTransformation: VisualTransformation = VisualTransformation.None
) {
  val p = AppTheme.colors
  Column(modifier.fillMaxWidth().padding(start = AppMetric.tightGutter, end = AppMetric.tightGutter, top = 10.dp, bottom = 10.dp)) {
    FieldLabel(label, required)
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      singleLine = singleLine,
      minLines = minLines,
      modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        .semantics { contentDescription = label },
      placeholder = placeholder?.let { { Text(it, style = AppType.body, color = p.labelTertiary) } },
      textStyle = AppType.body,
      keyboardOptions = keyboardOptions,
      visualTransformation = visualTransformation,
      shape = RoundedCornerShape(AppMetric.tileRadius),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = p.fill,
        unfocusedContainerColor = p.fill,
        disabledContainerColor = p.fill.copy(alpha = 0.6f),
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = Color.Transparent,
        cursorColor = p.accent,
        focusedTextColor = p.label,
        unfocusedTextColor = p.label,
        disabledTextColor = p.labelTertiary
      )
    )
    supporting?.let {
      Text(it, style = AppType.caption, color = p.labelSecondary, modifier = Modifier.padding(top = 2.dp))
    }
  }
}

/** A tappable value row used for dates, times and pickers. */
@Composable
fun FieldValueRow(
  label: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  required: Boolean = false,
  icon: ImageVector? = null,
  contentDescription: String? = null
) {
  val p = AppTheme.colors
  val desc = contentDescription ?: "选择$label，当前为$value"
  TapArea(
    onClick = onClick,
    role = Role.Button,
    scale = 0.99f,
    highlight = p.label.copy(alpha = 0.04f),
    modifier = modifier.fillMaxWidth().semantics { this.contentDescription = desc }
  ) {
    Row(
      Modifier.fillMaxWidth().heightIn(min = AppMetric.rowHeight)
        .padding(horizontal = AppMetric.tightGutter, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        FieldLabel(label, required)
        Text(value, style = AppType.body, color = p.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      icon?.let { Icon(it, null, tint = p.labelTertiary, modifier = Modifier.size(16.dp)) }
      Chevron()
    }
  }
}

/** A sheet-based picker that replaces the old dropdown menus. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun OptionSheet(
  title: String,
  options: List<Pair<String, String>>,
  selected: String?,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val p = AppTheme.colors
  val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = state,
    containerColor = p.canvas,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    dragHandle = {
      Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.width(36.dp).height(5.dp).clip(CircleShape).background(p.labelTertiary.copy(alpha = 0.4f)))
      }
    }
  ) {
    Column(Modifier.fillMaxWidth().padding(horizontal = AppMetric.gutter).padding(bottom = 28.dp)) {
      Text(title, style = AppType.title3, color = p.label, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp))
      InsetCard(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
        options.forEachIndexed { index, (value, label) ->
          if (index > 0) GroupDivider()
          ListRow(
            title = label,
            titleColor = if (value == selected) p.accent else p.label,
            trailing = if (value == selected) {
              { Icon(Icons.Default.Check, "已选择", tint = p.accent, modifier = Modifier.size(18.dp)) }
            } else null,
            onClick = { onSelect(value); onDismiss() }
          )
        }
      }
    }
  }
}

/* ---------------------------------------------------------------------------
 * Feedback and states
 * ------------------------------------------------------------------------- */

@Composable
fun EmptyStateBlock(
  icon: ImageVector,
  title: String,
  body: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
) {
  val p = AppTheme.colors
  Column(
    modifier.fillMaxWidth().padding(vertical = 44.dp, horizontal = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Box(Modifier.size(52.dp).clip(CircleShape).background(p.fill), contentAlignment = Alignment.Center) {
      Icon(icon, null, tint = p.labelSecondary, modifier = Modifier.size(23.dp))
    }
    Text(title, style = AppType.headline, color = p.label, textAlign = TextAlign.Center)
    Text(body, style = AppType.footnote, color = p.labelSecondary, textAlign = TextAlign.Center)
    if (actionLabel != null && onAction != null) {
      TextAction(actionLabel, onAction, modifier = Modifier.padding(top = 4.dp))
    }
  }
}

@Composable
fun NoteRow(text: String, modifier: Modifier = Modifier) {
  Row(modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("·", style = AppType.footnote, color = AppTheme.colors.labelTertiary)
    Text(text, style = AppType.caption, color = AppTheme.colors.labelSecondary)
  }
}

@Composable
fun AnimatedNumber(
  text: String,
  style: TextStyle,
  color: Color,
  modifier: Modifier = Modifier
) {
  AnimatedContent(
    targetState = text,
    modifier = modifier,
    transitionSpec = {
      (fadeIn(tween(220)) + slideInVertically(animationSpec = tween(240)) { it / 4 }) togetherWith
        fadeOut(tween(120))
    },
    label = "number"
  ) { value ->
    Text(value, style = style, color = color, maxLines = 1)
  }
}



/** Item scope for [AppScrollPage]; mirrors the LazyListScope calls these pages already use. */
class PageScope {
  @Composable
  fun item(key: Any? = null, content: @Composable () -> Unit) {
    content()
  }

  @Composable
  fun items(count: Int, key: ((Int) -> Any)? = null, itemContent: @Composable (Int) -> Unit) {
    for (index in 0 until count) itemContent(index)
  }

  @Composable
  fun <T> items(values: List<T>, key: ((T) -> Any)? = null, itemContent: @Composable (T) -> Unit) {
    values.forEach { itemContent(it) }
  }
}

/**
 * A settings-style page: every row is composed, so the whole page is reachable by
 * accessibility scroll actions and the header can collapse against a plain scroll state.
 */
@Composable
fun AppScrollPage(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  hazeState: HazeState = remember { HazeState() },
  bottomPadding: Dp = 28.dp,
  content: @Composable PageScope.() -> Unit
) {
  val p = AppTheme.colors
  val scroll = rememberScrollState()
  val collapsed by remember(scroll) { derivedStateOf { scroll.value > 24 } }
  val scrollFraction by remember(scroll) { derivedStateOf { (scroll.value / 12f).coerceIn(0f, 1f) } }
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  Box(Modifier.fillMaxSize().background(p.canvas)) {
    Column(
      Modifier.fillMaxSize().hazeSource(hazeState).imePadding().verticalScroll(scroll)
        .padding(
          start = AppMetric.gutter,
          end = AppMetric.gutter,
          top = headerContentTop(subtitle != null),
          bottom = bottomPadding + navBottom
        ),
      verticalArrangement = Arrangement.spacedBy(AppMetric.itemGap)
    ) {
      PageScope().content()
    }
    PageHeader(
      title = title,
      subtitle = subtitle,
      onBack = onBack,
      actions = actions,
      collapsed = collapsed,
      hazeState = hazeState,
      scrollFraction = scrollFraction
    )
  }
}