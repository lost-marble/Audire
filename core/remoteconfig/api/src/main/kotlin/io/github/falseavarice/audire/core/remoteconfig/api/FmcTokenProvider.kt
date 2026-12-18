package io.github.falseavarice.audire.core.remoteconfig.api

interface FmcTokenProvider {

  suspend fun token(): String?
}
