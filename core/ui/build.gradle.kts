plugins {
  id("io.github.falseavarice.audire.library")
  id("io.github.falseavarice.audire.compose")
  alias(libs.plugins.metro)
}

android {
  androidResources.enable = true
}

dependencies {
  api(libs.datastore)
  implementation(libs.appCompat)
  api(projects.core.data.api)
  implementation(projects.core.initializer)
  implementation(projects.core.strings)
  implementation(libs.lifecycle.compose)
  implementation(libs.materialKolor)
  implementation(libs.navigation3.ui)
  implementation(libs.palette)
}
