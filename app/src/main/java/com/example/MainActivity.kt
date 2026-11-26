package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CampScreen
import com.example.ui.ForestRunViewModel
import com.example.ui.GameScreen
import com.example.ui.HubTab
import com.example.ui.PlayHubScreen
import com.example.ui.RecordsScreen
import com.example.ui.theme.BrightMint
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepMoss
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestRunTheme
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PineElevated

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      ForestRunTheme {
        ForestRunApp()
      }
    }
  }
}

@Composable
fun ForestRunApp(
  viewModel: ForestRunViewModel = viewModel(),
) {
  val progress by viewModel.playerProgress.collectAsStateWithLifecycle()
  val topRuns by viewModel.topRuns.collectAsStateWithLifecycle()
  val recentRuns by viewModel.recentRuns.collectAsStateWithLifecycle()
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()

  if (isPlaying) {
    GameScreen(
      controller = viewModel.gameController,
      hapticEvents = viewModel.hapticEvents,
      onRestart = viewModel::restartRun,
      onExitToHub = viewModel::exitToHub,
    )
    return
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(DeepMoss),
  ) {
    val useNavRail = maxWidth >= 600.dp

    if (useNavRail) {
      Scaffold(
        containerColor = DeepMoss,
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          NavigationRail(
            containerColor = ForestSurface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            HubTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = DeepMoss,
                  selectedTextColor = BrightMint,
                  indicatorColor = EmeraldPrimary,
                  unselectedIconColor = MistSecondary,
                  unselectedTextColor = MistSecondary,
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }

          HubTabContent(
            currentTab = currentTab,
            progress = progress,
            topRuns = topRuns,
            recentRuns = recentRuns,
            viewModel = viewModel,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      Scaffold(
        containerColor = DeepMoss,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          NavigationBar(
            containerColor = ForestSurface,
            contentColor = CreamText,
          ) {
            HubTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = DeepMoss,
                  selectedTextColor = BrightMint,
                  indicatorColor = EmeraldPrimary,
                  unselectedIconColor = MistSecondary,
                  unselectedTextColor = MistSecondary,
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        },
      ) { innerPadding ->
        HubTabContent(
          currentTab = currentTab,
          progress = progress,
          topRuns = topRuns,
          recentRuns = recentRuns,
          viewModel = viewModel,
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun HubTabContent(
  currentTab: HubTab,
  progress: com.example.data.PlayerProgress,
  topRuns: List<com.example.data.RunRecord>,
  recentRuns: List<com.example.data.RunRecord>,
  viewModel: ForestRunViewModel,
  modifier: Modifier = Modifier,
) {
  when (currentTab) {
    HubTab.PLAY -> PlayHubScreen(
      progress = progress,
      onStartRun = viewModel::startRun,
      onOpenCamp = { viewModel.selectTab(HubTab.CAMP) },
      modifier = modifier,
    )
    HubTab.CAMP -> CampScreen(
      progress = progress,
      onSelectOrUnlockCharacter = viewModel::selectOrUnlockCharacter,
      onSelectOrUnlockBiome = viewModel::selectOrUnlockBiome,
      onToggleSound = viewModel::setSoundEnabled,
      onToggleHaptics = viewModel::setHapticsEnabled,
      onNavigateBackToPlay = { viewModel.selectTab(HubTab.PLAY) },
      modifier = modifier,
    )
    HubTab.RECORDS -> RecordsScreen(
      progress = progress,
      topRuns = topRuns,
      recentRuns = recentRuns,
      onClearHistory = viewModel::clearHistory,
      onNavigateBackToPlay = { viewModel.selectTab(HubTab.PLAY) },
      modifier = modifier,
    )
  }
}

private fun tabIcon(tab: HubTab, selected: Boolean) = when (tab) {
  HubTab.PLAY -> if (selected) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow
  HubTab.CAMP -> if (selected) Icons.Filled.Forest else Icons.Outlined.Forest
  HubTab.RECORDS -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
}
