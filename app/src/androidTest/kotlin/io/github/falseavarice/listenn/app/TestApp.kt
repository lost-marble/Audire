package io.github.falseavarice.listenn.app

import dev.zacsweers.metro.createGraphFactory
import io.github.falseavarice.listenn.app.di.App
import io.github.falseavarice.listenn.app.di.AppGraph

class TestApp : App() {

  override fun createGraph(): AppGraph {
    return createGraphFactory<TestGraph.Factory>()
      .create(this)
  }
}
