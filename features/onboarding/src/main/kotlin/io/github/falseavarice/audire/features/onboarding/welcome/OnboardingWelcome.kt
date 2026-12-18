package io.github.falseavarice.audire.features.onboarding.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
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
import io.github.falseavarice.audire.core.ui.GlassFeatureIcon
import io.github.falseavarice.audire.core.ui.GlassScaffold
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR
import io.github.falseavarice.audire.core.ui.R as UiR

@Composable
fun OnboardingWelcome(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingWelcomeViewModel> {
    rootGraphAs<OnboardingWelcomeProvider>()
      .onboardingWelcomeViewModel
  }
  OnboardingWelcome(modifier = modifier, onNext = viewModel::next)
}

@Composable
internal fun OnboardingDefinition(
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  IntroPage(onNext, modifier) {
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
  modifier: Modifier = Modifier,
) {
  IntroPage(onNext, modifier) {
    val minHeightForIcon = with(LocalDensity.current) { 440.dp.toPx() }
    if (LocalWindowInfo.current.containerSize.height > minHeightForIcon) {
      GlassFeatureIcon(AudireIcons.VolumeUp)
    }
    Text(
      text = stringResource(StringsR.string.onboarding_welcome_title),
      style = MaterialTheme.typography.displayMedium,
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(StringsR.string.onboarding_welcome_subtitle),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun IntroPage(
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  GlassScaffold(
    modifier = modifier,
    bottomBar = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        GlassActionButton(onClick = onNext, modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()) {
          Text(text = stringResource(StringsR.string.onboarding_action_next))
        }
      }
    },
  ) { contentPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(contentPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        content()
      }
    }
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
    OnboardingWelcome(onNext = {})
  }
}
