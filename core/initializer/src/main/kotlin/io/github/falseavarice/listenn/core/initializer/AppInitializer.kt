package io.github.falseavarice.listenn.core.initializer

import android.app.Application

interface AppInitializer {

  fun onAppStart(application: Application)
}
