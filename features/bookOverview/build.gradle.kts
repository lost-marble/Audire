plugins {
  id("io.github.falseavarice.listenn.library")
  id("io.github.falseavarice.listenn.compose")
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.metro)
}

dependencies {
  implementation(projects.navigation)
  implementation(projects.core.common)
  implementation(projects.core.search)
  implementation(projects.core.ui)
  implementation(projects.core.strings)
  implementation(projects.core.playback)
  implementation(projects.core.data.api)
  implementation(projects.core.scanner)
  implementation(projects.core.featureflag)

  implementation(libs.lifecycle)
  implementation(libs.documentFile)
  implementation(libs.bundles.retrofit)
  implementation(libs.okhttp)
  implementation(libs.serialization.json)
  implementation(libs.navigation3.ui)

  testImplementation(libs.bundles.testing.jvm)
  testImplementation(libs.molecule)
}
