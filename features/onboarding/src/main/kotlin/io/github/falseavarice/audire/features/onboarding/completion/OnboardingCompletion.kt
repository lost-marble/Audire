package io.github.falseavarice.audire.features.onboarding.completion

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.SetupPage
import io.github.falseavarice.audire.core.ui.SetupStep
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.NavEntryProvider
import io.github.falseavarice.audire.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface OnboardingCompletionGraph {
  val onboardingCompletionViewModel: OnboardingCompletionViewModel
}

@ContributesTo(AppScope::class)
interface OnboardingCompletionProvider {

  @Provides
  @IntoSet
  fun onboardingCompletionNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.OnboardingCompletion> { key ->
    NavEntry(key) {
      OnboardingCompletion()
    }
  }
}

@Composable
fun OnboardingCompletion(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingCompletionViewModel> {
    rootGraphAs<OnboardingCompletionGraph>().onboardingCompletionViewModel
  }
  OnboardingCompletion(
    modifier = modifier,
    onNext = viewModel::next,
    onBack = viewModel::back,
  )
}

@Composable
private fun OnboardingCompletion(
  onNext: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SetupPage(
    modifier = modifier,
    step = SetupStep.Complete,
    onBack = onBack,
    actions = {
      GlassActionButton(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(StringsR.string.onboarding_completion_action_start_listening))
      }
    },
  ) {
    SetupHeading(
      icon = AudireIcons.Check,
      title = stringResource(StringsR.string.onboarding_completion_title),
      description = stringResource(StringsR.string.onboarding_completion_subtitle),
    )
  }
}

@Composable
@Preview
private fun OnboardingCompletionPreview() {
  AudireTheme {
    OnboardingCompletion({}, {})
  }
}
