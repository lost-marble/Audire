package io.github.falseavarice.listenn.features.onboarding.batteryOptimization

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.ui.GlassActionButton
import io.github.falseavarice.listenn.core.ui.GlassScaffold
import io.github.falseavarice.listenn.core.ui.GlassTopBar
import io.github.falseavarice.listenn.core.ui.ListennTheme
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.onboarding.R
import io.github.falseavarice.listenn.core.strings.R as StringsR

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
  GlassScaffold(
    modifier = modifier,
    topBar = {
      GlassTopBar(
        title = { },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = ListennIcons.ArrowBack,
              contentDescription = stringResource(id = StringsR.string.common_action_close),
            )
          }
        },
      )
    },
    bottomBar = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = if (isIgnoringBatteryOptimizations) Alignment.CenterEnd else Alignment.Center,
      ) {
        if (isIgnoringBatteryOptimizations) {
          GlassActionButton(onClick = onNext) {
            Text(text = stringResource(StringsR.string.onboarding_action_next))
          }
        } else {
          Column(
            modifier = Modifier.sizeIn(maxWidth = 360.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            GlassActionButton(
              modifier = Modifier.fillMaxWidth(),
              onClick = onRequestPermission,
            ) {
              Text(text = stringResource(StringsR.string.onboarding_battery_optimization_action_grant))
            }

            OutlinedButton(
              modifier = Modifier.fillMaxWidth(),
              onClick = onNext,
            ) {
              Text(text = stringResource(StringsR.string.onboarding_battery_optimization_action_skip))
            }
          }
        }
      }
    },
    content = { contentPadding ->
      Column(
        modifier = Modifier
          .padding(contentPadding)
          .fillMaxSize()
          .verticalScroll(rememberScrollState()),
      ) {
        if (shouldShowImage()) {
          Image(
            modifier = Modifier
              .padding(top = 16.dp, bottom = 24.dp)
              .size(160.dp)
              .align(Alignment.CenterHorizontally)
              .clip(CircleShape),
            painter = painterResource(id = R.drawable.battery_optimization_artwork),
            contentDescription = null,
          )
        }

        Column(Modifier.padding(bottom = 16.dp)) {
          Spacer(modifier = Modifier.size(16.dp))
          Text(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = stringResource(StringsR.string.onboarding_battery_optimization_title),
            style = MaterialTheme.typography.displayMedium,
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = stringResource(StringsR.string.onboarding_battery_optimization_subtitle),
            style = MaterialTheme.typography.bodyLarge,
          )
          if (isIgnoringBatteryOptimizations) {
            Spacer(modifier = Modifier.size(16.dp))
            Row(
              modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = ListennIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = stringResource(StringsR.string.onboarding_battery_optimization_status_already_unrestricted),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Spacer(modifier = Modifier.size(24.dp))

          Row(
            modifier = Modifier
              .padding(horizontal = 24.dp)
              .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Icon(
              imageVector = ListennIcons.Language,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp),
            )
            Column(
              modifier = Modifier.weight(1F),
            ) {
              Text(
                text = stringResource(StringsR.string.onboarding_online_cover_title),
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.size(4.dp))
              Text(
                text = stringResource(StringsR.string.onboarding_online_cover_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = onlineCoverEnabled,
              onCheckedChange = onOnlineCoverEnabledChange,
            )
          }
        }
      }
    },
  )
}

@Composable
private fun shouldShowImage(): Boolean {
  val localWindowInfo = LocalWindowInfo.current
  val thresholdPx = with(LocalDensity.current) { 440.dp.toPx() }
  return localWindowInfo.containerSize.height > thresholdPx
}

@Composable
@Preview
private fun OnboardingBatteryOptimizationPreview() {
  ListennTheme {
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
