package top.zwtx.daysmatter.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.zwtx.daysmatter.data.AppearanceMode
import top.zwtx.daysmatter.data.Snapshot
import top.zwtx.daysmatter.ui.AppMetric
import top.zwtx.daysmatter.ui.AppTheme
import top.zwtx.daysmatter.ui.AppType
import top.zwtx.daysmatter.ui.DaysMatterTheme
import top.zwtx.daysmatter.ui.FieldValueRow
import top.zwtx.daysmatter.ui.GroupDivider
import top.zwtx.daysmatter.ui.InsetCard
import top.zwtx.daysmatter.ui.NoteRow
import top.zwtx.daysmatter.ui.PrimaryButton
import top.zwtx.daysmatter.ui.SectionLabel
import top.zwtx.daysmatter.ui.SegmentedControl
import top.zwtx.daysmatter.ui.TapArea
import top.zwtx.daysmatter.ui.TextAction

/** Presentation shared by initial setup and reconfiguration; saving remains in the activity. */
@Composable
internal fun WidgetConfigurationScreen(
  upcoming: Boolean,
  signedIn: Boolean,
  snapshot: Snapshot?,
  selected: Int,
  onSelectEvent: (Int) -> Unit,
  window: Int,
  onSelectWindow: (Int) -> Unit,
  categoryId: Int,
  onSelectCategory: (Int) -> Unit,
  appearance: AppearanceMode,
  onSelectAppearance: (AppearanceMode) -> Unit,
  error: String?,
  canSave: Boolean,
  onSave: () -> Unit,
  onCancel: () -> Unit,
  onOpenApp: () -> Unit,
  preview: @Composable () -> Unit
) {
  DaysMatterTheme(isSystemInDarkTheme()) {
    val p = AppTheme.colors
    Box(Modifier.fillMaxSize().background(p.canvas)) {
      Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
          Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextAction("取消", onCancel)
          Spacer(Modifier.weight(1f))
          Text("小组件设置", style = AppType.headline, color = p.label)
          Spacer(Modifier.weight(1f))
          Spacer(Modifier.width(44.dp))
        }
        Column(
          Modifier.weight(1f).imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = AppMetric.gutter),
          verticalArrangement = Arrangement.spacedBy(AppMetric.groupGap)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (upcoming) "近期日程" else "重要日子", style = AppType.largeTitle, color = p.label)
            Text(
              if (upcoming) "把接下来的期待，放在桌面。" else "为一个值得记住的日子，留一个位置。",
              style = AppType.footnote, color = p.labelSecondary
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
              Text("桌面预览", style = AppType.footnote, color = p.labelSecondary, modifier = Modifier.weight(1f))
              Text("随选择实时更新", style = AppType.caption, color = p.labelTertiary)
            }
            InsetCard {
              Box(Modifier.fillMaxWidth().padding(12.dp)) {
                Box(
                  Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.fill).padding(12.dp)
                ) { preview() }
              }
            }
          }
          SectionLabel("显示内容")
          InsetCard {
            Column(Modifier.fillMaxWidth()) {
              when {
                !signedIn -> SetupMessage("请先登录，再回来配置", "打开应用登录或同步", onOpenApp)
                snapshot == null -> SetupMessage("尚未同步，请先在应用中获取事件", "打开应用登录或同步", onOpenApp)
                upcoming -> {
                  Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("时间范围", style = AppType.caption, color = p.labelSecondary)
                    SegmentedControl(
                      options = listOf("近期 7 天", "近期 30 天"),
                      selectedIndex = if (window == 7) 0 else 1,
                      onSelect = { onSelectWindow(if (it == 0) 7 else 30) }
                    )
                  }
                  GroupDivider(startInset = 16.dp)
                  CategorySelector(snapshot, categoryId, onSelectCategory)
                  if (categoryId != 0 && snapshot.categories.none { it.id == categoryId }) {
                    GroupDivider(startInset = 16.dp)
                    Text("分类已删除，请重新选择", style = AppType.caption, color = p.danger,
                      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                  }
                  if (snapshot.events.isEmpty()) {
                    GroupDivider(startInset = 16.dp)
                    SetupMessage("暂无事件，请在应用中创建", "打开应用创建事件", onOpenApp)
                  }
                }
                snapshot.events.isEmpty() -> SetupMessage("添加一个重要日子", "打开应用创建事件", onOpenApp)
                else -> {
                  Text("选择事件", style = AppType.caption, color = p.labelSecondary,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp))
                  snapshot.events.forEachIndexed { index, event ->
                    val isSelected = selected == event.id
                    TapArea(
                      onClick = { onSelectEvent(event.id) },
                      role = Role.RadioButton,
                      modifier = Modifier.fillMaxWidth().semantics { this.selected = isSelected }
                    ) {
                      Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                          .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                      ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                          Text(event.name, style = AppType.body, color = p.label, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                          val detail = listOf(event.categoryName, event.nextOccurrence ?: "日期待同步")
                            .filter { it.isNotBlank() }.joinToString(" · ")
                          Text(detail, style = AppType.footnote, color = p.labelSecondary, maxLines = 1)
                        }
                        if (isSelected) Icon(Icons.Outlined.Check, "已选", tint = p.accent, modifier = Modifier.size(18.dp))
                      }
                    }
                    if (index < snapshot.events.lastIndex) GroupDivider(startInset = 16.dp)
                  }
                }
              }
            }
          }
          SectionLabel("外观")
          InsetCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("小组件配色", style = AppType.caption, color = p.labelSecondary)
              SegmentedControl(
                options = listOf("跟随系统", "浅色", "深色"),
                selectedIndex = when (appearance) {
                  AppearanceMode.SYSTEM -> 0
                  AppearanceMode.LIGHT -> 1
                  AppearanceMode.DARK -> 2
                },
                onSelect = {
                  onSelectAppearance(
                    when (it) {
                      1 -> AppearanceMode.LIGHT
                      2 -> AppearanceMode.DARK
                      else -> AppearanceMode.SYSTEM
                    }
                  )
                }
              )
              Text("仅应用于当前小组件", style = AppType.caption, color = p.labelTertiary)
            }
          }
          NoteRow(
            if (upcoming) "所选范围仅影响桌面列表；轻点“全部”可查看分类下的所有事件。事件名称和日期会在桌面可见。"
            else "事件名称和日期会在桌面可见。轻点小组件可查看事件详情。"
          )
          Spacer(Modifier.height(8.dp))
        }
        Column(
          Modifier.fillMaxWidth().background(p.canvas)
            .padding(horizontal = AppMetric.gutter).padding(top = 10.dp, bottom = 14.dp)
            .navigationBarsPadding(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          error?.let { Text(it, color = p.danger, style = AppType.caption) }
          PrimaryButton("保存到桌面", onSave, enabled = canSave)
        }
      }
    }
  }
}

@Composable
private fun CategorySelector(snapshot: Snapshot, selected: Int, onSelect: (Int) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  val name = if (selected == 0) "全部分类" else snapshot.categories.find { it.id == selected }?.name ?: "重新选择分类"
  Box {
    FieldValueRow(
      label = "分类",
      value = name,
      onClick = { expanded = true },
      contentDescription = "选择分类，当前为" + name
    )
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.widthIn(min = 240.dp, max = 320.dp)
    ) {
      (listOf(0 to "全部分类") + snapshot.categories.map { it.id to it.name }).forEach { (id, label) ->
        DropdownMenuItem(
          text = { Text(label) },
          onClick = { onSelect(id); expanded = false },
          trailingIcon = { if (selected == id) Icon(Icons.Outlined.Check, "已选", tint = AppTheme.colors.accent) }
        )
      }
    }
  }
}

@Composable
private fun SetupMessage(message: String, action: String, onOpenApp: () -> Unit) {
  Column(
    Modifier.fillMaxWidth().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Text(message, style = AppType.footnote, color = AppTheme.colors.labelSecondary)
    TextAction(action, onOpenApp)
  }
}
