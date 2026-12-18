package io.github.falseavarice.audire.app.di

import io.github.falseavarice.audire.app.features.widget.BaseWidgetProvider
import io.github.falseavarice.audire.features.widget.WidgetGraph

interface AppGraph : WidgetGraph {

  fun inject(target: App)
  override fun inject(target: BaseWidgetProvider)
}
