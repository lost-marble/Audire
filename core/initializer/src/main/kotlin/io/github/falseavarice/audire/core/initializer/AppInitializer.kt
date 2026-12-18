package io.github.falseavarice.audire.core.initializer

import android.app.Application

interface AppInitializer {

  fun onAppStart(application: Application)
}
