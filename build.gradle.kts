plugins {
  alias(libs.plugins.compose.compiler) apply false
  id("io.github.falseavarice.audire.ktlint")
}

tasks.wrapper {
  distributionType = Wrapper.DistributionType.ALL
}
