package top.zwtx.daysmatter.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** A titled group of rows, Apple-settings style. */
@Composable
internal fun SettingsSection(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(title, style = AppType.footnote, color = AppTheme.colors.labelSecondary, modifier = Modifier.weight(1f))
      subtitle?.let { Text(it, style = AppType.caption, color = AppTheme.colors.labelTertiary) }
    }
    InsetCard { Column { content() } }
  }
}

@Composable
internal fun SettingsStatus(label: String, value: String, ready: Boolean) {
  val p = AppTheme.colors
  Row(
    Modifier.fillMaxWidth().heightIn(min = 52.dp).semantics(mergeDescendants = true) {}
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(label, Modifier.weight(1f), style = AppType.body, color = p.label)
    Box(
      Modifier.clip(RoundedCornerShape(9.dp))
        .background(if (ready) p.accent.copy(alpha = 0.10f) else p.danger.copy(alpha = 0.10f))
        .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
      Text(
        value,
        style = AppType.captionStrong,
        color = if (ready) p.accent else p.danger
      )
    }
  }
}

@Composable
internal fun SettingsNote(text: String) {
  NoteRow(text, Modifier.padding(horizontal = 4.dp))
}

@Composable
internal fun SettingsEmpty(icon: ImageVector, title: String, description: String) {
  val p = AppTheme.colors
  Row(
    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    IconTile(tint = p.labelTertiary.copy(alpha = 0.16f), icon = icon, glyphTint = p.labelSecondary, size = 34.dp)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(title, style = AppType.headline, color = p.label)
      Text(description, style = AppType.footnote, color = p.labelSecondary)
    }
  }
}

@Composable
internal fun SettingsDisclosure(
  title: String,
  summary: String,
  initiallyExpanded: Boolean = false,
  content: @Composable () -> Unit
) {
  val p = AppTheme.colors
  var expanded by remember { mutableStateOf(initiallyExpanded) }
  InsetCard {
    Column {
      TapArea(
        onClick = { expanded = !expanded },
        role = androidx.compose.ui.semantics.Role.Button,
        highlight = p.label.copy(alpha = 0.04f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = AppType.body, color = p.label)
            Text(summary, style = AppType.footnote, color = p.labelSecondary)
          }
          Icon(
            if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
            if (expanded) "收起" + title else "展开" + title,
            tint = p.labelTertiary,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(tween(Motion.fade)) + expandVertically(tween(220)),
        exit = fadeOut(tween(Motion.quick)) + shrinkVertically(tween(180))
      ) {
        Column {
          GroupDivider(startInset = 16.dp)
          Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) { content() }
        }
      }
    }
  }
}

@Composable
internal fun BackupScope() {
  val p = AppTheme.colors
  InsetCard {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("包含账号数据", style = AppType.footnoteStrong, color = p.accent)
      Text("分类 · 提醒渠道 · 主事件 · 子事件", style = AppType.footnote, color = p.label)
      GroupDivider(startInset = 0.dp)
      Text("不包含", style = AppType.footnoteStrong, color = p.labelSecondary)
      Text("账号资料 · 本地提醒 · 外观 · 小组件实例", style = AppType.caption, color = p.labelSecondary)
    }
  }
}

@Composable
internal fun BackupCounts(data: org.json.JSONObject) {
  val p = AppTheme.colors
  val counts = listOf("分类" to "categories", "渠道" to "remind_channels", "主事件" to "events", "子事件" to "sub_events")
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    counts.chunked(2).forEach { pair ->
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { (label, key) ->
          Column(
            Modifier.weight(1f).clip(RoundedCornerShape(AppMetric.tileRadius)).background(p.fill)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Text(
              (data.optJSONArray(key)?.length() ?: 0).toString(),
              style = AppType.title3, color = p.label
            )
            Text(label, style = AppType.caption, color = p.labelSecondary)
          }
        }
      }
    }
  }
}
