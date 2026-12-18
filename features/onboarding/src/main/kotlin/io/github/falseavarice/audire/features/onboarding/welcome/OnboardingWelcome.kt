package io.github.falseavarice.audire.features.onboarding.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.SetupPage
import io.github.falseavarice.audire.core.ui.SetupStep
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR
import io.github.falseavarice.audire.core.ui.R as UiR

@Composable
fun OnboardingWelcome(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingWelcomeViewModel> {
    rootGraphAs<OnboardingWelcomeProvider>()
      .onboardingWelcomeViewModel
  }
  OnboardingWelcome(modifier = modifier, onNext = viewModel::next, onBack = viewModel::back)
}

@Composable
internal fun OnboardingDefinition(
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SetupPage(
    modifier = modifier,
    actions = {
      GlassActionButton(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(StringsR.string.onboarding_action_next))
      }
    },
  ) {
    Image(
      painter = painterResource(UiR.drawable.audire_logo),
      contentDescription = null,
      modifier = Modifier.size(120.dp).clip(RoundedCornerShape(26)),
    )
    Text(
      text = stringResource(StringsR.string.onboarding_definition_word),
      style = MaterialTheme.typography.displayLarge,
      fontFamily = FontFamily.Serif,
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(StringsR.string.onboarding_definition_origin),
      style = MaterialTheme.typography.titleMedium,
      fontStyle = FontStyle.Italic,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(StringsR.string.onboarding_definition_meaning),
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun OnboardingWelcome(
  onNext: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SetupPage(
    modifier = modifier,
    step = SetupStep.Welcome,
    onBack = onBack,
    actions = {
      GlassActionButton(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(StringsR.string.library_empty_add_audiobook))
      }
    },
  ) {
    SetupHeading(
      icon = AudireIcons.VolumeUp,
      title = stringResource(StringsR.string.onboarding_welcome_title),
      description = stringResource(StringsR.string.onboarding_welcome_subtitle),
    )
  }
}

@Composable
@Preview
private fun OnboardingDefinitionPreview() {
  AudireTheme {
    OnboardingDefinition(onNext = {})
  }
}

@Composable
@Preview
private fun OnboardingWelcomePreview() {
  AudireTheme {
    OnboardingWelcome(onNext = {}, onBack = {})
  }
}
