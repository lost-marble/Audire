package io.github.falseavarice.audire.app

import dev.zacsweers.metro.createGraphFactory
import io.github.falseavarice.audire.app.di.App
import io.github.falseavarice.audire.app.di.AppGraph

class TestApp : App() {

  override fun createGraph(): AppGraph {
    return createGraphFactory<TestGraph.Factory>()
      .create(this)
  }
}
