package io.github.falseavarice.listenn.core.analytics.api

interface Analytics {
  fun screenView(screenName: String)

  fun event(
    name: String,
    params: Map<String, String> = emptyMap(),
  )
}
