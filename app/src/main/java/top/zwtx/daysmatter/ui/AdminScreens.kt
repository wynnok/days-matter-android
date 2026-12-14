package top.zwtx.daysmatter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Webhook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import top.zwtx.daysmatter.MainViewModel

/* ---------------------------------------------------------------------------
 * Categories
 * ------------------------------------------------------------------------- */

@Composable
fun CategoryListScreen(
  vm: MainViewModel,
  onAdd: () -> Unit,
  onEdit: (Int) -> Unit,
  onBack: () -> Unit = {}
) {
  val p = AppTheme.colors
  val categories = vm.snapshot?.categories.orEmpty()
  val events = vm.snapshot?.events.orEmpty()
  val counts = remember(events) { events.groupingBy { it.categoryId }.eachCount() }

  AppListPage(
    title = "分类",
    subtitle = "整理你的日子",
    onBack = onBack,
    actions = { TextAction("添加分类", onAdd) },
    bottomPadding = 40.dp
  ) {
    if (categories.isEmpty()) {
      item {
        EmptyStateBlock(
          icon = Icons.Outlined.Category,
          title = "还没有分类",
          body = "分类让日子更有秩序。用右上角的「添加分类」建一个，再开始记录。"
        )
      }
    } else {
      item {
        InsetCard {
          Column {
            categories.forEachIndexed { index, category ->
              ListRow(
                title = category.name,
                subtitle = (counts[category.id] ?: 0).toString() + " 个日子",
                leading = { CategoryGlyph(category.icon, category.color, size = 34.dp, radius = 10.dp) },
                showChevron = true,
                contentDescription = "编辑分类",
                onClick = { onEdit(category.id) }
              )
              if (index != categories.lastIndex) GroupDivider(startInset = 62.dp)
            }
          }
        }
      }
      item { NoteRow("删除分类前，需要先移动或删除其中的事件。") }
    }
  }
}

@Composable
fun CategoryEditorScreen(
  vm: MainViewModel,
  categoryId: Int?,
  onSaved: () -> Unit,
  onBack: () -> Unit = {},
  onDeleted: () -> Unit = onSaved
) {
  val p = AppTheme.colors
  val existing = vm.snapshot?.categories?.find { it.id == categoryId }
  var name by remember(categoryId) { mutableStateOf(existing?.name.orEmpty()) }
  var icon by remember(categoryId) { mutableStateOf(existing?.icon ?: "heart") }
  var color by remember(categoryId) { mutableStateOf(existing?.color ?: "#FF6B35") }
  var search by remember { mutableStateOf("") }
  var showIconSheet by remember { mutableStateOf(false) }
  var confirmDelete by remember { mutableStateOf(false) }
  val swatches = listOf("#FF6B35", "#E03131", "#F08C00", "#2B8A3E", "#0C8599", "#6366F1", "#7C5CFF", "#D6336C")
  val icons = CategoryIconResources.ids.filter { id ->
    search.isBlank() || id.contains(search.trim(), ignoreCase = true) ||
      iconKeywords.any { (keyword, ids) -> search.trim().let { keyword.contains(it) || it.contains(keyword) } && id in ids }
  }

  AppColumnPage(
    title = if (categoryId == null) "添加分类" else "编辑分类",
    subtitle = "名称、颜色与图标",
    onBack = onBack,
    bottomPadding = 40.dp
  ) {
    InsetCard {
      Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        CategoryGlyph(icon, color, size = 46.dp, radius = 14.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(name.ifBlank { "你的新分类" }, style = AppType.title3, color = p.label,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("颜色与图标实时预览", style = AppType.footnote, color = p.labelSecondary)
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("基本信息")
      InsetCard {
        AppTextField(name, { name = it }, "分类名称", required = true, placeholder = "例如：工作、旅行")
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("颜色")
      InsetCard {
        Column(
          Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          swatches.chunked(4).forEach { group ->
            Row(Modifier.fillMaxWidth()) {
              group.forEach { option ->
                val selected = color.equals(option, ignoreCase = true)
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                  TapArea(onClick = { color = option }, role = Role.Button, scale = 0.9f,
                    modifier = Modifier.size(48.dp)) {
                    Box(
                      Modifier.size(34.dp).clip(CircleShape).background(categoryColor(option))
                        .then(
                          if (selected) Modifier.border(2.dp, p.surface, CircleShape)
                            .border(3.5.dp, categoryColor(option), CircleShape)
                          else Modifier.border(AppMetric.hairline, p.separator, CircleShape)
                        ),
                      contentAlignment = Alignment.Center
                    ) {
                      if (selected) Icon(Icons.Default.Check, "已选择", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("图标")
      InsetCard {
        ListRow(
          title = "分类图标",
          subtitle = "在图标库中搜索或挑选",
          leading = { CategoryGlyph(icon, color, size = 34.dp, radius = 10.dp) },
          showChevron = true,
          onClick = { showIconSheet = true }
        )
      }
    }
    PrimaryButton("保存分类", onClick = {
      if (name.isBlank()) {
        vm.showMessage("请填写分类名称")
      } else {
        val body = JSONObject()
          .put("category_name", name.trim())
          .put("color", color)
          .put("icon", icon)
          .put("sort_order", existing?.sortOrder ?: 0)
        vm.write(if (categoryId == null) "POST" else "PUT",
          if (categoryId == null) "/categories" else "/categories/" + categoryId, body, { onSaved() })
      }
    }, enabled = !vm.busy, loading = vm.busy)
    if (categoryId != null) {
      InsetCard {
        DestructiveRow("删除分类", onClick = { confirmDelete = true }, enabled = !vm.busy, contentDescription = "删除分类")
      }
    }
    NoteRow("图标基于 Lucide，分类颜色会用于列表中的图标底色。")
    Spacer(Modifier.height(12.dp))
  }
  if (showIconSheet) {
    IconPickerSheet(
      icons = icons,
      selected = icon,
      search = search,
      onSearch = { search = it },
      color = color,
      onSelect = { icon = it; showIconSheet = false },
      onDismiss = { showIconSheet = false }
    )
  }
  if (confirmDelete && categoryId != null) {
    ConfirmDeleteDialog("删除分类", "确认删除这个分类？", onDismiss = { confirmDelete = false }) {
      confirmDelete = false
      if (vm.snapshot?.events?.any { it.categoryId == categoryId } == true) {
        vm.showMessage("请先移动或删除该分类下的事件")
      } else {
        vm.write("DELETE", "/categories/" + categoryId, onWritten = { onDeleted() })
      }
    }
  }
}

private val iconKeywords = mapOf(
  "工作" to listOf("briefcase", "office", "laptop", "clipboard"),
  "纪念" to listOf("heart", "star", "rings", "gift"),
  "生日" to listOf("cake", "party", "balloon"),
  "旅行" to listOf("plane", "map", "compass", "camera"),
  "账单" to listOf("wallet", "creditCard", "receipt"),
  "生活" to listOf("coffee", "music", "home", "flower"),
  "宠物" to listOf("dog", "cat"),
  "时间" to listOf("clock", "hourglass", "alarmClock")
)

/* ---------------------------------------------------------------------------
 * Reminder channels
 * ------------------------------------------------------------------------- */

@Composable
fun ChannelListScreen(
  vm: MainViewModel,
  onAdd: () -> Unit,
  onEdit: (Int) -> Unit,
  onBack: () -> Unit = {}
) {
  val p = AppTheme.colors
  val channels = vm.snapshot?.channels.orEmpty()
  var deleteId by remember { mutableStateOf<Int?>(null) }

  AppScrollPage(
    title = "站外提醒",
    subtitle = "账号提醒",
    onBack = onBack,
    actions = { if (channels.isNotEmpty()) TextAction("添加渠道", onAdd, enabled = !vm.busy) },
    bottomPadding = 40.dp
  ) {
    if (channels.isEmpty()) {
      item {
        Text(
          "将重要日子的提醒，送到你常用的地方。",
          style = AppType.footnote, color = p.labelSecondary,
          modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
      }
    }
    if (channels.isEmpty()) {
      item {
        EmptyStateBlock(
          icon = Icons.Outlined.Webhook,
          title = "还没有 Webhook 渠道",
          body = "添加后，在事件编辑页启用站外提醒。",
          actionLabel = "添加渠道",
          onAction = onAdd
        )
      }
    } else {
      items(channels.size) { index ->
        val channel = channels[index]
        InsetCard {
          Column(Modifier.fillMaxWidth()) {
            Row(
              Modifier.fillMaxWidth().padding(start = AppMetric.tightGutter, end = 10.dp, top = 14.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              IconTile(p.tintGreen, icon = Icons.Outlined.Webhook)
              Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(channel.name, style = AppType.headline, color = p.label)
                Text(channel.format + " · " + (if (channel.active) "已启用" else "已停用"),
                  style = AppType.footnote, color = p.labelSecondary)
              }
              androidx.compose.material3.Switch(
                checked = channel.active,
                onCheckedChange = { vm.setChannelActive(channel.id, it) },
                enabled = !vm.busy,
                modifier = Modifier.semantics {
                  contentDescription = if (channel.active) "停用" + channel.name else "启用" + channel.name
                },
                colors = androidx.compose.material3.SwitchDefaults.colors(
                  checkedThumbColor = Color.White, checkedTrackColor = p.accent,
                  uncheckedThumbColor = Color.White, uncheckedTrackColor = p.fillStrong,
                  uncheckedBorderColor = Color.Transparent
                )
              )
            }
            Text(channel.account, style = AppType.caption, color = p.labelSecondary,
              maxLines = 1, overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = AppMetric.tightGutter))
            Text(
              if (vm.snapshot?.raw?.optJSONArray("events") == null) "引用数量待获取"
              else "被 " + vm.snapshot?.events.orEmpty().count { it.webhookEnabled && it.channelId == channel.id } + " 个事件引用",
              style = AppType.caption, color = p.accent,
              modifier = Modifier.padding(horizontal = AppMetric.tightGutter, vertical = 8.dp)
            )
            GroupDivider(startInset = AppMetric.tightGutter)
            Row(Modifier.fillMaxWidth().padding(start = AppMetric.tightGutter, end = 8.dp, top = 2.dp, bottom = 2.dp),
              verticalAlignment = Alignment.CenterVertically) {
              TextAction("编辑渠道", { onEdit(channel.id) }, horizontalPadding = 0.dp)
              Spacer(Modifier.weight(1f))
              NavIconButton(Icons.Outlined.DeleteOutline, "删除渠道", { deleteId = channel.id },
                tint = p.labelTertiary)
            }
          }
        }
      }
      item {
        NoteRow("渠道属于账号，停用会暂停站外发送。设备通知请在本地提醒中单独设置。")
      }
    }
  }

  deleteId?.let { id ->
    ConfirmDeleteDialog("删除渠道", "确认删除此 Webhook 渠道？", onDismiss = { deleteId = null }) {
      deleteId = null
      if (vm.snapshot?.events?.any { it.webhookEnabled && it.channelId == id } == true) {
        vm.showMessage("请先关闭使用此渠道的事件提醒")
      } else {
        vm.write("DELETE", "/remind-channels/" + id)
      }
    }
  }
}

@Composable
fun ChannelEditorScreen(
  vm: MainViewModel,
  channelId: Int?,
  onSaved: () -> Unit,
  onBack: () -> Unit = {}
) {
  val p = AppTheme.colors
  val existing = vm.snapshot?.channels?.find { it.id == channelId }
  var name by remember(channelId) { mutableStateOf(existing?.name.orEmpty()) }
  var account by remember(channelId) { mutableStateOf(existing?.account.orEmpty()) }
  var format by remember(channelId) { mutableStateOf(existing?.format ?: "generic") }
  var token by remember(channelId) { mutableStateOf("") }
  var template by remember(channelId) { mutableStateOf(existing?.template.orEmpty()) }
  var active by remember(channelId) { mutableStateOf(existing?.active ?: true) }
  val formats = listOf(
    "generic" to "通用 Webhook", "wecom" to "企业微信", "dingtalk" to "钉钉",
    "feishu" to "飞书", "custom" to "自定义 JSON"
  )

  fun channelPayload(): JSONObject? {
    if (!account.trim().startsWith("https://")) {
      vm.showMessage("请填写 HTTPS Webhook 地址")
      return null
    }
    if (format == "custom" && template.isBlank()) {
      vm.showMessage("请填写自定义 JSON 模板")
      return null
    }
    return JSONObject()
      .put("channel_type", "webhook")
      .put("account", account.trim())
      .put("channel_name", name.trim())
      .put("format_type", format)
      .also { body ->
        if (channelId != null) body.put("is_active", if (active) 1 else 0)
        if (token.isNotBlank()) body.put("auth_token", token.trim())
        if (format == "custom") body.put("body_template", template.trim())
      }
  }

  AppColumnPage(
    title = if (channelId == null) "添加渠道" else "编辑渠道",
    subtitle = "站外提醒",
    onBack = onBack,
    bottomPadding = 40.dp
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("渠道信息")
      InsetCard {
        Column {
          AppTextField(name, { name = it }, "渠道名称", required = true, placeholder = "例如：工作群通知")
          GroupDivider()
          AppTextField(account, { account = it }, "Webhook HTTPS 地址", required = true,
            placeholder = "https://")
          GroupDivider()
          SelectionField("消息格式", format, formats, { format = it })
        }
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel("消息与安全")
      InsetCard {
        Column {
          AppTextField(
            token, { token = it },
            if (existing?.hasAuthToken == true) "Token（留空保持原值）" else "Token（可选）",
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
          )
          if (format == "custom") {
            GroupDivider()
            AppTextField(template, { template = it }, "自定义 JSON 模板", singleLine = false, minLines = 5)
          }
        }
      }
      if (format == "custom") NoteRow("支持 {{title}} 和 {{content}}，字符串占位符需放在引号内。")
    }
    if (channelId != null) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel("发送状态")
        InsetCard {
          SwitchRow("启用渠道", active, { active = it })
        }
      }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      SecondaryButton(
        text = if (vm.testingChannel) "测试中…" else "测试渠道",
        onClick = {
          channelPayload()?.let { body ->
            if (channelId != null) body.put("channel_id", channelId)
            vm.testChannel(body)
          }
        },
        enabled = !vm.busy,
        modifier = Modifier.weight(1f)
      )
      Box(Modifier.weight(1f)) {
        PrimaryButton(
          text = "保存渠道",
          onClick = {
            if (name.isBlank()) {
              vm.showMessage("请填写渠道名称")
            } else {
              channelPayload()?.let { body ->
                vm.write(if (channelId == null) "POST" else "PUT",
                  if (channelId == null) "/remind-channels" else "/remind-channels/" + channelId, body, { onSaved() })
              }
            }
          },
          enabled = !vm.busy
        )
      }
    }
    NoteRow("测试会发送一条消息，不会保存当前修改。请求完成不代表接收端已送达，请检查接收端。")
    Spacer(Modifier.height(12.dp))
  }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun IconPickerSheet(
  icons: List<String>,
  selected: String,
  search: String,
  onSearch: (String) -> Unit,
  color: String,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val p = AppTheme.colors
  val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
  androidx.compose.material3.ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = p.canvas,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    dragHandle = {
      Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.width(36.dp).height(5.dp).clip(CircleShape).background(p.labelTertiary.copy(alpha = 0.4f)))
      }
    }
  ) {
    Column(
      Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppMetric.gutter)
        .padding(bottom = 20.dp)
    ) {
      Text("选择图标", style = AppType.title3, color = p.label, modifier = Modifier.padding(start = 4.dp))
      Spacer(Modifier.height(10.dp))
      InsetCard {
        AppTextField(search, onSearch, "搜索图标", placeholder = "生日、旅行、heart")
      }
      Spacer(Modifier.height(10.dp))
      LazyVerticalGrid(
        columns = GridCells.Adaptive(48.dp),
        modifier = Modifier.fillMaxWidth().height(400.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        gridItems(icons) { id ->
          val isSelected = selected == id
          TapArea(onClick = { onSelect(id) }, role = Role.Button, scale = 0.9f, modifier = Modifier.size(48.dp)) {
            Box(
              Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) p.accentSoft else Color.Transparent)
                .then(if (isSelected) Modifier.border(1.2.dp, p.accent, RoundedCornerShape(12.dp)) else Modifier),
              contentAlignment = Alignment.Center
            ) {
              Icon(painterResource(CategoryIconResources.drawable(id)), id,
                tint = if (isSelected) p.accent else categoryColor(color), modifier = Modifier.size(23.dp))
            }
          }
        }
      }
    }
  }
}
