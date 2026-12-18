#!/usr/bin/env kotlin

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

val repoRoot = File(".").canonicalFile
val localeConfigFile = File(repoRoot, "app/src/main/res/xml/locales_config.xml")
val documentBuilderFactory = DocumentBuilderFactory.newInstance().apply {
  isNamespaceAware = true
}

fun configuredLocales(): Set<String> {
  val document = documentBuilderFactory.newDocumentBuilder().parse(localeConfigFile)
  val locales = document.getElementsByTagName("locale")
  val namespace = "http://schemas.android.com/apk/res/android"
  return buildSet {
    for (index in 0 until locales.length) {
      val locale = locales.item(index)
      val name = locale.attributes.getNamedItemNS(namespace, "name")?.nodeValue
      if (!name.isNullOrBlank()) {
        add(name)
      }
    }
  }
}

// The default English resources are the only supported UI language for this release.
val configured = configuredLocales()
check(configured == setOf("en-US")) { "Expected only en-US in $localeConfigFile. Found $configured" }
println("Listenn locale config matches the English-only release.")
