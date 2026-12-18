package io.github.falseavarice.listenn.core.data

import kotlinx.serialization.Serializable

@Serializable
public enum class EndOfBookBehavior {
  DoNothing,
  BookOverview,
  ContinueQueue,
}
