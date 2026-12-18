package io.github.falseavarice.listenn.core.remoteconfig.noop

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import io.github.falseavarice.listenn.core.remoteconfig.api.FmcTokenProvider

@ContributesBinding(AppScope::class)
class NoopFmcTokenProvider : FmcTokenProvider {

  override suspend fun token(): String? {
    return null
  }
}
