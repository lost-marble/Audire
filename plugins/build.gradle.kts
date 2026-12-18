plugins {
  `kotlin-dsl`
}

dependencies {
  implementation(libs.androidPluginForGradle)
  implementation(libs.kotlin.pluginForGradle)
  implementation(libs.kotlin.powerAssert)
  implementation(libs.compose.compiler.gradle.plugin)
  implementation(libs.ktlint.gradlePlugin)
}

gradlePlugin {
  plugins {
    create("library") {
      id = "io.github.falseavarice.audire.library"
      implementationClass = "LibraryPlugin"
    }
    create("app") {
      id = "io.github.falseavarice.audire.app"
      implementationClass = "AppPlugin"
    }
    create("compose") {
      id = "io.github.falseavarice.audire.compose"
      implementationClass = "ComposePlugin"
    }
    create("ktlint") {
      id = "io.github.falseavarice.audire.ktlint"
      implementationClass = "KtlintPlugin"
    }
  }
}

kotlin {
  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of(libs.versions.jvm.toolchain.get().toInt()))
  }
}
