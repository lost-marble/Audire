plugins {
  id("io.github.falseavarice.audire.library")
  alias(libs.plugins.metro)
}

dependencies {
  api(projects.features.support.api)

  implementation(projects.navigation)

  testImplementation(libs.turbine)
}
