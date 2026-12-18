package io.github.falseavarice.listenn.navigation

sealed interface NavigationCommand {
  data object GoBack : NavigationCommand
  data class GoTo(val destination: Destination) : NavigationCommand
  data class Replace(val destination: Destination.Compose) : NavigationCommand
  data class SetRoot(val root: Destination.Compose) : NavigationCommand
  data object MinimizeApp : NavigationCommand
}
