package io.github.falseavarice.listenn.features.folderPicker.addcontent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.scanner.MediaScanTrigger
import io.github.falseavarice.listenn.core.scanner.MediaScanTrigger.ImportResult
import io.github.falseavarice.listenn.core.ui.GlassScaffold
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin
import io.github.falseavarice.listenn.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface ImportAudiobooksGraph {
  val mediaScanTrigger: MediaScanTrigger
  val navigator: Navigator
}

@ContributesTo(AppScope::class)
interface ImportAudiobooksProvider {
  @Provides
  @IntoSet
  fun importAudiobooksNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.ImportAudiobooks> { key ->
    NavEntry(key) { ImportAudiobooks(key) }
  }
}

@Composable
private fun ImportAudiobooks(destination: Destination.ImportAudiobooks) {
  val graph = rootGraphAs<ImportAudiobooksGraph>()
  var result by remember(destination) { mutableStateOf<ImportResult?>(null) }
  LaunchedEffect(destination) {
    result = graph.mediaScanTrigger.importSource(destination.uri, destination.type)
    if (result == ImportResult.Imported) {
      when (destination.origin) {
        Origin.Onboarding -> graph.navigator.replace(Destination.OnboardingBatteryOptimization)
        Origin.Default -> graph.navigator.setRoot(Destination.BookOverview)
      }
    }
  }

  val error = when (result) {
    ImportResult.NoPlayableAudio -> StringsR.string.folder_import_no_playable_audio
    ImportResult.AccessDenied -> StringsR.string.folder_import_access_denied
    ImportResult.Failed -> StringsR.string.folder_import_failed
    ImportResult.Imported, null -> null
  }
  BackHandler(enabled = error == null) {}
  GlassScaffold { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
      if (error == null) {
        CircularProgressIndicator()
        Text(stringResource(StringsR.string.folder_import_scanning), style = MaterialTheme.typography.titleMedium)
      } else {
        Text(stringResource(error), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = graph.navigator::goBack) {
          Text(stringResource(StringsR.string.folder_import_back_to_selection))
        }
      }
    }
  }
}
