plugins {
  id("io.github.falseavarice.audire.library")
  id("io.github.falseavarice.audire.compose")
}

dependencies {
  implementation(projects.core.strings)
  implementation(projects.core.ui)

  testImplementation(libs.junit)
  testImplementation(libs.androidX.test.core)
  testImplementation(libs.androidX.test.junit)
  testImplementation(libs.androidX.test.runner)
  testImplementation(libs.robolectric)
}
