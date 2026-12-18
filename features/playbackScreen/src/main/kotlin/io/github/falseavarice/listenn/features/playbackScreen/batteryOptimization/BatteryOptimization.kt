package io.github.falseavarice.listenn.features.playbackScreen.batteryOptimization

import android.os.Build
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.common.IsIgnoringBatteryOptimizations
import io.github.falseavarice.listenn.core.data.store.AmountOfBatteryOptimizationRequestedStore
import kotlinx.coroutines.flow.first

@Inject
class BatteryOptimization(
  private val isIgnoringBatteryOptimizations: IsIgnoringBatteryOptimizations,
  @AmountOfBatteryOptimizationRequestedStore
  private val amountOfBatteryOptimizationsRequested: DataStore<Int>,
) {

  suspend fun shouldRequest(): Boolean = when {
    isIgnoringBatteryOptimizations() -> false
    Build.MANUFACTURER.equals("Google", ignoreCase = true) -> false
    else -> amountOfBatteryOptimizationsRequested.data.first() <= 3
  }

  suspend fun onBatteryOptimizationsRequested() {
    amountOfBatteryOptimizationsRequested.updateData { it + 1 }
  }
}
