package io.github.falseavarice.listenn.app.di

import io.github.falseavarice.listenn.app.features.widget.BaseWidgetProvider
import io.github.falseavarice.listenn.features.widget.WidgetGraph

interface AppGraph : WidgetGraph {

  fun inject(target: App)
  override fun inject(target: BaseWidgetProvider)
}
