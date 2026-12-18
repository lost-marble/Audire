package io.github.falseavarice.audire.features.onboarding.explanation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.SetupPage
import io.github.falseavarice.audire.core.ui.SetupStep
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
fun OnboardingExplanation(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingExplanationViewModel> {
    rootGraphAs<OnboardingExplanationProvider>()
      .onboardingExplanationViewModel
  }
  OnboardingExplanation(
    modifier = modifier,
    viewState = viewModel.viewState(),
    onClose = viewModel::onClose,
    onContinueWithAnalytics = viewModel::onContinueWithAnalytics,
    onContinueWithoutAnalytics = viewModel::onContinueWithoutAnalytics,
    onPrivacyPolicyClick = viewModel::onPrivacyPolicyClick,
  )
}

@Composable
fun OnboardingExplanation(
  viewState: OnboardingExplanationViewState,
  onClose: () -> Unit,
  onContinueWithAnalytics: () -> Unit,
  onContinueWithoutAnalytics: () -> Unit,
  onPrivacyPolicyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SetupPage(
    modifier = modifier,
    step = SetupStep.Library,
    onBack = onClose,
    actions = {
      if (viewState.askForAnalytics) {
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onContinueWithoutAnalytics) {
          Text(stringResource(StringsR.string.onboarding_analytics_consent_action_disable))
        }
        GlassActionButton(modifier = Modifier.fillMaxWidth(), onClick = onContinueWithAnalytics) {
          Text(stringResource(StringsR.string.onboarding_analytics_consent_action_enable))
        }
      } else {
        GlassActionButton(modifier = Modifier.fillMaxWidth(), onClick = onContinueWithoutAnalytics) {
          Text(stringResource(StringsR.string.onboarding_action_next))
        }
      }
    },
  ) {
    SetupHeading(
      icon = AudireIcons.LibraryBooks,
      title = stringResource(StringsR.string.onboarding_explanation_title),
      description = stringResource(StringsR.string.onboarding_explanation_subtitle),
    )
    if (viewState.askForAnalytics) {
      Text(
        text = stringResource(StringsR.string.onboarding_analytics_consent_title),
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = stringResource(StringsR.string.onboarding_analytics_consent_description),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
      )
      TextButton(onClick = onPrivacyPolicyClick) {
        Text(stringResource(StringsR.string.onboarding_analytics_consent_action_privacy_policy))
      }
    }
  }
}

private class OnboardingExplanationPreviewParameterProvider : PreviewParameterProvider<OnboardingExplanationViewState> {

  override val values: Sequence<OnboardingExplanationViewState>
    get() = sequenceOf(
      OnboardingExplanationViewState(askForAnalytics = true),
      OnboardingExplanationViewState(askForAnalytics = false),
    )
}

@Composable
@Preview
private fun OnboardingExplanationPreview(
  @PreviewParameter(OnboardingExplanationPreviewParameterProvider::class)
  viewState: OnboardingExplanationViewState,
) {
  AudireTheme {
    OnboardingExplanation(
      viewState = viewState,
      onClose = {},
      onContinueWithAnalytics = {},
      onContinueWithoutAnalytics = {},
      onPrivacyPolicyClick = {},
    )
  }
}
