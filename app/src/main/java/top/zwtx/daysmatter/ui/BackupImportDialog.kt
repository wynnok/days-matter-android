package top.zwtx.daysmatter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.zwtx.daysmatter.MainViewModel
import top.zwtx.daysmatter.data.ImportOutcome

@Composable
fun BackupImportDialog(vm: MainViewModel) {
  val p = AppTheme.colors
  if (vm.showingImportOutcome && (vm.importOutcome == ImportOutcome.UNKNOWN || vm.importOutcome == ImportOutcome.REFRESH_FAILED)) {
    val unknown = vm.importOutcome == ImportOutcome.UNKNOWN
    AppDialog(
      title = if (unknown) "核实导入结果" else "刷新账号数据",
      message = if (unknown) "导入结果未知，可能已追加，请先刷新并核实数据，避免重复导入"
      else "导入请求已完成，但刷新失败，请仅刷新账号数据",
      confirmLabel = "仅刷新账号数据",
      confirmEnabled = !vm.busy,
      dismissLabel = "查看账号数据",
      onConfirm = { vm.refreshImportData() },
      onDismiss = { vm.viewImportedData() }
    )
  }
  vm.importPreview?.let { preview ->
    AppDialog(
      title = "确认追加导入",
      confirmLabel = if (vm.busy) "导入中…" else "确认追加",
      confirmEnabled = !vm.busy,
      onConfirm = { vm.confirmImport() },
      onDismiss = { vm.cancelImport() },
      content = {
        Column(
          Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("备份文件中的数据", style = AppType.footnote, color = p.labelSecondary)
          BackupCounts(preview.data.getJSONObject("data"))
          Text("追加，不覆盖现有数据", style = AppType.footnoteStrong, color = p.label)
          SettingsNote("以上是文件数量，并非实际导入数。重复导入可能产生重复数据；不恢复本地提醒、外观或小组件实例。")
        }
      }
    )
  }
}
