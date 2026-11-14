package top.zwtx.daysmatter

import android.os.Bundle
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.zwtx.daysmatter.data.AppearanceMode
import top.zwtx.daysmatter.data.forDisplay
import top.zwtx.daysmatter.ui.AppMetric
import top.zwtx.daysmatter.ui.AppTheme
import top.zwtx.daysmatter.ui.AuthScreen
import top.zwtx.daysmatter.ui.CategoryEditorScreen
import top.zwtx.daysmatter.ui.CategoryListScreen
import top.zwtx.daysmatter.ui.ChannelEditorScreen
import top.zwtx.daysmatter.ui.ChannelListScreen
import top.zwtx.daysmatter.ui.ConfirmDeleteDialog
import top.zwtx.daysmatter.ui.DaysMatterTheme
import top.zwtx.daysmatter.ui.EventDetailScreen
import top.zwtx.daysmatter.ui.EventEditorScreen
import top.zwtx.daysmatter.ui.FloatingTabBar
import top.zwtx.daysmatter.ui.FloatingTabBottomGap
import top.zwtx.daysmatter.ui.HelpScreen
import top.zwtx.daysmatter.ui.HomeScreen
import top.zwtx.daysmatter.ui.LocalReminderScreen
import top.zwtx.daysmatter.ui.ProfileScreen
import top.zwtx.daysmatter.ui.SubEventEditorScreen
import top.zwtx.daysmatter.ui.WidgetManagementScreen
import top.zwtx.daysmatter.ui.floatingTabContentClearance
import java.time.Instant

class MainActivity : ComponentActivity() {
  private val appViewModel: MainViewModel by viewModels()
  private val networkCallback = object : ConnectivityManager.NetworkCallback() {
    override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
      val available = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
      runOnUiThread { appViewModel.networkChanged(available) }
    }
    override fun onLost(network: Network) {
      runOnUiThread {
        val connectivity = getSystemService(ConnectivityManager::class.java)
        val available = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
          ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        appViewModel.networkChanged(available)
      }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    appViewModel.openEvent(intent)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val vm = appViewModel
    if (savedInstanceState == null) vm.openEvent(intent)
    setContent {
      LaunchedEffect(vm) {
        val connectivity = getSystemService(ConnectivityManager::class.java)
        vm.networkChanged(connectivity.getNetworkCapabilities(connectivity.activeNetwork)
          ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)
      }
      val systemDark = isSystemInDarkTheme()
      val dark = when (vm.appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> systemDark
      }
      DaysMatterTheme(dark) {
        val view = LocalView.current
        SideEffect {
          window.statusBarColor = android.graphics.Color.TRANSPARENT
          window.navigationBarColor = android.graphics.Color.TRANSPARENT
          WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
          WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !dark
        }
        DaysMatterApp(vm)
      }
    }
  }

  override fun onStart() {
    super.onStart()
    val connectivity = getSystemService(ConnectivityManager::class.java)
    connectivity.registerDefaultNetworkCallback(networkCallback)
    appViewModel.networkChanged(
      connectivity.getNetworkCapabilities(connectivity.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    )
  }

  override fun onResume() {
    super.onResume()
    appViewModel.refreshIfNeeded()
  }

  override fun onStop() {
    getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(networkCallback)
    super.onStop()
  }
}

private fun pageDepth(page: String): Int = when (page) {
  "event_detail", "categories", "channels", "widgets", "local_reminders", "help" -> 1
  "event_form", "sub_form", "category_form", "channel_form" -> 2
  else -> 0
}

@Composable
internal fun DaysMatterApp(vm: MainViewModel) {
  val lifecycle = LocalLifecycleOwner.current.lifecycle
  val displayInstant by produceState(Instant.now(), lifecycle) {
    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
      vm.refreshIfNeeded()
      while (true) {
        value = Instant.now()
        delay(30_000)
      }
    }
  }
  val displaySnapshot = remember(displayInstant, vm.snapshot) {
    vm.snapshot?.let { snapshot -> snapshot.copy(events = snapshot.events.map { it.forDisplay(displayInstant) }) }
  }
  var page by rememberSaveable { mutableStateOf("home") }
  var eventId by rememberSaveable { mutableIntStateOf(0) }
  var channelId by rememberSaveable { mutableIntStateOf(0) }
  var subEventId by rememberSaveable { mutableIntStateOf(0) }
  var confirmDeleteEvent by remember { mutableStateOf(false) }
  var editingCategoryId by rememberSaveable { mutableIntStateOf(0) }
  var categoryFilter by rememberSaveable { mutableIntStateOf(0) }
  val homeStateHolder = key(vm.session?.userId) { rememberSaveableStateHolder() }
  val snackbar = remember { SnackbarHostState() }
  val hazeState = remember { HazeState() }
  val scope = rememberCoroutineScope()
  val context = androidx.compose.ui.platform.LocalContext.current

  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    vm.completeExportSelection(uri)
  }
  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    vm.completeImportSelection(uri)
  }

  top.zwtx.daysmatter.ui.BackupImportDialog(vm)

  LaunchedEffect(vm.session?.userId, vm.eventEntryRequest) {
    page = "home"
    categoryFilter = 0
  }
  LaunchedEffect(vm.homeCategoryNavigation) {
    vm.homeCategoryNavigation?.let {
      categoryFilter = it
      page = "home"
      vm.consumeHomeNavigation()
    }
  }
  LaunchedEffect(vm.session?.userId, vm.eventNavigation) {
    val target = vm.eventNavigation
    if (target != null && target.userId == vm.session?.userId) {
      eventId = target.eventId
      page = "event_detail"
      vm.consumeEventNavigation()
    }
  }
  LaunchedEffect(vm.eventCreationNavigation) {
    if (vm.eventCreationNavigation && vm.session != null) {
      eventId = 0
      page = "event_form"
      vm.consumeEventCreation()
    }
  }
  LaunchedEffect(vm.message) {
    vm.message?.let {
      snackbar.showSnackbar(it)
      vm.clearMessage()
    }
  }

  if (vm.session == null) {
    Box(Modifier.fillMaxSize().background(AppTheme.colors.canvas)) {
      AuthScreen(vm, Modifier.fillMaxSize())
      SnackbarHost(
        hostState = snackbar,
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
          .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
      ) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = AppTheme.colors.label,
          contentColor = AppTheme.colors.canvas,
          shape = androidx.compose.foundation.shape.RoundedCornerShape(AppMetric.controlRadius)
        )
      }
    }
    return
  }

  LaunchedEffect(vm.snapshot?.categories, categoryFilter) {
    if (categoryFilter != 0 && vm.snapshot != null &&
      vm.snapshot?.categories?.none { it.id == categoryFilter } == true) categoryFilter = 0
  }

  val back: () -> Unit = {
    page = when (page) {
      "event_form" -> if (eventId == 0) "home" else "event_detail"
      "sub_form" -> "event_detail"
      "category_form" -> "categories"
      "channel_form" -> "channels"
      "event_detail" -> "home"
      "categories" -> "home"
      "channels", "help", "local_reminders", "widgets" -> "profile"
      else -> "home"
    }
  }
  BackHandler(page != "home" && page != "profile") { back() }

  val chromeVisible = page == "home" || page == "profile"

  Box(Modifier.fillMaxSize().background(AppTheme.colors.canvas)) {
    AnimatedContent(
      targetState = page,
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopStart,
      transitionSpec = {
        val forward = pageDepth(targetState) >= pageDepth(initialState)
        val enter = slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { if (forward) it / 6 else -it / 8 } +
          fadeIn(tween(240))
        val exit = slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { if (forward) -it / 10 else it / 4 } +
          fadeOut(tween(180))
        enter togetherWith exit
      },
      label = "pages"
    ) { destination ->
      when (destination) {
        "home" -> homeStateHolder.SaveableStateProvider(categoryFilter) {
          HomeScreen(
            snapshot = displaySnapshot,
            grid = vm.gridMode,
            offline = vm.offline,
            syncFailed = vm.syncFailed,
            refreshing = vm.refreshing,
            categoryFilter = categoryFilter,
            onRefresh = vm::refresh,
            onEventClick = { eventId = it; page = "event_detail" },
            onCategorySelect = { categoryFilter = it },
            onManageCategories = { page = "categories" },
            onGridChange = { vm.updateGridMode(!vm.gridMode) },
            hazeState = hazeState,
            modifier = Modifier.fillMaxSize()
          )
        }
        "profile" -> ProfileScreen(
          vm = vm,
          onChannels = { page = "channels" },
          onExport = {
            vm.exportData {
              exportLauncher.launch("days-matter-backup.json")
            }
          },
          onImport = { if (vm.beginImportSelection()) importLauncher.launch(arrayOf("application/json", "text/plain")) },
          onHelp = { page = "help" },
          onLocalReminders = { page = "local_reminders" },
          onWidgets = { page = "widgets" },
          displaySnapshot = displaySnapshot,
          hazeState = hazeState
        )
        "event_detail" -> EventDetailScreen(
          vm, eventId,
          onAddSub = { subEventId = 0; page = "sub_form" },
          onEditSub = { subEventId = it; page = "sub_form" },
          snapshot = displaySnapshot,
          onBack = back,
          onEdit = { page = "event_form" },
          onDelete = { confirmDeleteEvent = true }
        )
        "event_form" -> EventEditorScreen(
          vm, eventId.takeIf { it != 0 },
          onSaved = { id ->
            if (eventId != 0) vm.showMessage("已更新")
            eventId = id
            page = "event_detail"
          },
          onBack = back
        )
        "sub_form" -> SubEventEditorScreen(
          vm, eventId, subEventId.takeIf { it != 0 },
          onSaved = { page = "event_detail" },
          onBack = back
        )
        "widgets" -> WidgetManagementScreen(
          vm,
          onConfigure = { context.startActivity(top.zwtx.daysmatter.widget.ImportantDayWidgetProvider.configurationIntent(context, it)) },
          onBack = back
        )
        "categories" -> CategoryListScreen(
          vm,
          onAdd = { editingCategoryId = 0; page = "category_form" },
          onEdit = { editingCategoryId = it; page = "category_form" },
          onBack = back
        )
        "category_form" -> CategoryEditorScreen(
          vm, editingCategoryId.takeIf { it != 0 },
          onSaved = { page = "categories" },
          onBack = back
        )
        "local_reminders" -> LocalReminderScreen(
          vm,
          onConfigure = { eventId = it; page = "event_form" },
          displayInstant = displayInstant,
          onBack = back
        )
        "help" -> HelpScreen(onBack = back)
        "channels" -> ChannelListScreen(
          vm, onAdd = { channelId = 0; page = "channel_form" },
          onEdit = { channelId = it; page = "channel_form" },
          onBack = back
        )
        "channel_form" -> ChannelEditorScreen(
          vm, channelId.takeIf { it != 0 }, onSaved = { page = "channels" },
          onBack = back
        )
      }
    }

    if (vm.busy) {
      LinearProgressIndicator(
        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(2.dp).statusBarsPadding(),
        color = AppTheme.colors.accent,
        trackColor = Color.Transparent
      )
    }

    if (chromeVisible) {
      FloatingTabBar(
        selectedPage = page,
        hazeState = hazeState,
        onHome = { page = "home" },
        onAdd = { eventId = 0; page = "event_form" },
        onProfile = { page = "profile" },
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = FloatingTabBottomGap)
      )
    }

    SnackbarHost(
      hostState = snackbar,
      modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        .padding(bottom = if (chromeVisible) floatingTabContentClearance() else 20.dp, start = 20.dp, end = 20.dp)
    ) { data ->
      Snackbar(
        snackbarData = data,
        containerColor = AppTheme.colors.label,
        contentColor = AppTheme.colors.canvas,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(AppMetric.controlRadius)
      )
    }
  }

  if (confirmDeleteEvent && page == "event_detail") {
    ConfirmDeleteDialog("删除倒数日", "此事件及其子事件将被删除。",
      onDismiss = { confirmDeleteEvent = false }) {
      confirmDeleteEvent = false
      vm.write("DELETE", "/events/$eventId", onWritten = { page = "home" })
    }
  }
}