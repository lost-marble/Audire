package io.github.falseavarice.audire.core.data

import kotlinx.serialization.Serializable

@Serializable
public enum class EndOfBookBehavior {
  DoNothing,
  BookOverview,
  ContinueQueue,
}
