package io.github.falseavarice.listenn.core.remoteconfig.api

interface FmcTokenProvider {

  suspend fun token(): String?
}
