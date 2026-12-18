plugins {
  id("io.github.falseavarice.audire.library")
  alias(libs.plugins.metro)
}

dependencies {
  implementation(projects.core.initializer)
  implementation(projects.core.common)
}
