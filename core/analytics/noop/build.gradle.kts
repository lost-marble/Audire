plugins {
  id("io.github.falseavarice.audire.library")
  alias(libs.plugins.metro)
}

dependencies {
  api(projects.core.analytics.api)
}
