package io.github.falseavarice.audire.core.analytics.api

interface Analytics {
  fun screenView(screenName: String)

  fun event(
    name: String,
    params: Map<String, String> = emptyMap(),
  )
}
