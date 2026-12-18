package io.github.falseavarice.listenn.features.support

sealed interface SupportBackendState {
  data object Free : SupportBackendState

  data object PlayUnavailable : SupportBackendState
}
