package io.github.falseavarice.listenn.core.featureflag

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface FeatureFlagOverride {
  @Serializable
  @SerialName("BooleanValue")
  data class BooleanValue(val value: Boolean) : FeatureFlagOverride

  @Serializable
  @SerialName("StringValue")
  data class StringValue(val value: String) : FeatureFlagOverride
}
