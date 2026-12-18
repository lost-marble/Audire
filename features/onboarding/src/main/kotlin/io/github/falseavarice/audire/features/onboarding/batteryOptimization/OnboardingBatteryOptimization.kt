package io.github.falseavarice.audire.features.onboarding.batteryOptimization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.GlassCard
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.SetupPage
import io.github.falseavarice.audire.core.ui.SetupStep
import io.github.falseavarice.audire.features.onboarding.R
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
fun OnboardingBatteryOptimization(modifier: Modifier = Modifier) {
  val viewModel = retain<OnboardingBatteryOptimizationViewModel> {
    rootGraphAs<OnboardingBatteryOptimizationProvider>()
      .onboardingBatteryOptimizationViewModel
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner, viewModel) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val isIgnoringBatteryOptimizations by viewModel.isIgnoringBatteryOptimizationsState.collectAsState()
  val onlineCoverEnabled by viewModel.onlineCoverEnabledState.collectAsState()

  OnboardingBatteryOptimization(
    isIgnoringBatteryOptimizations = isIgnoringBatteryOptimizations,
    onlineCoverEnabled = onlineCoverEnabled,
    onRequestPermission = viewModel::requestIgnoreBatteryOptimization,
    onOnlineCoverEnabledChange = viewModel::setOnlineCoverEnabled,
    onNext = viewModel::next,
    onBack = viewModel::back,
    modifier = modifier,
  )
}

@Composable
internal fun OnboardingBatteryOptimization(
  isIgnoringBatteryOptimizations: Boolean,
  onlineCoverEnabled: Boolean,
  onRequestPermission: () -> Unit,
  onOnlineCoverEnabledChange: (Boolean) -> Unit,
  onNext: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SetupPage(
    modifier = modifier,
    step = SetupStep.Playback,
    onBack = onBack,
    actions = {
      GlassActionButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = if (isIgnoringBatteryOptimizations) onNext else onRequestPermission,
      ) {
        val label = if (isIgnoringBatteryOptimizations) {
          StringsR.string.onboarding_action_next
        } else {
          StringsR.string.onboarding_battery_optimization_action_grant
        }
        Text(stringResource(label), textAlign = TextAlign.Center)
      }
      if (!isIgnoringBatteryOptimizations) {
        TextButton(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
          Text(stringResource(StringsR.string.onboarding_battery_optimization_action_skip))
        }
      }
    },
  ) {
    SetupHeading(
      icon = ImageVector.vectorResource(R.drawable.ic_background_playback),
      title = stringResource(StringsR.string.onboarding_battery_optimization_title),
      description = stringResource(
        if (isIgnoringBatteryOptimizations) {
          StringsR.string.onboarding_battery_optimization_status_already_unrestricted
        } else {
          StringsR.string.onboarding_battery_optimization_subtitle
        },
      ),
    )
    GlassCard(modifier = Modifier.padding(top = 8.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .toggleable(value = onlineCoverEnabled, role = Role.Switch, onValueChange = onOnlineCoverEnabledChange)
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(StringsR.string.onboarding_online_cover_title),
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = stringResource(StringsR.string.onboarding_online_cover_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(checked = onlineCoverEnabled, onCheckedChange = null)
      }
    }
  }
}

@Composable
@Preview
private fun OnboardingBatteryOptimizationPreview() {
  AudireTheme {
    OnboardingBatteryOptimization(
      isIgnoringBatteryOptimizations = false,
      onlineCoverEnabled = false,
      onRequestPermission = {},
      onOnlineCoverEnabledChange = {},
      onNext = {},
      onBack = {},
    )
  }
}
