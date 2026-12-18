package io.github.falseavarice.audire.navigation

import android.content.Intent
import android.net.Uri
import androidx.navigation3.runtime.NavKey
import io.github.falseavarice.audire.core.common.serialization.UriSerializer
import io.github.falseavarice.audire.core.data.BookId
import io.github.falseavarice.audire.core.data.folders.FolderType
import kotlinx.serialization.Serializable

sealed interface Destination {

  @Serializable
  data class Playback(val bookId: BookId) : Compose {
    override val trackingName: String get() = "Playback"
  }

  @Serializable
  data class Bookmarks(val bookId: BookId) : Compose {
    override val trackingName: String get() = "Bookmarks"
  }

  @Serializable
  data class BookDetails(val bookId: BookId) : Compose {
    override val trackingName: String get() = "BookDetails"
  }

  @Serializable
  data class CoverFromInternet(val bookId: BookId) : Compose {
    override val trackingName: String get() = "CoverFromInternet"
  }

  data class Website(val url: String) : Destination

  @Serializable
  data class EditCover(
    val bookId: BookId,
    val cover:
    @Serializable(with = UriSerializer::class)
    Uri,
  ) : Compose {
    override val trackingName: String get() = "EditCover"
  }

  data class Activity(val intent: Intent) : Destination

  @Serializable
  sealed interface Compose :
    Destination,
    NavKey {
    val trackingName: String
  }

  @Serializable
  data object Settings : Compose {
    override val trackingName: String get() = "Settings"
  }

  @Serializable
  data object PlayerControlsSettings : Compose {
    override val trackingName: String get() = "PlayerControlsSettings"
  }

  @Serializable
  data object Statistics : Compose {
    override val trackingName: String get() = "Statistics"
  }

  @Serializable
  data object SupportAudire : Compose {
    override val trackingName: String get() = "SupportAudire"
  }

  @Serializable
  data object DeveloperSettings : Compose {
    override val trackingName: String get() = "DeveloperSettings"
  }

  @Serializable
  data object BookOverview : Compose {
    override val trackingName: String get() = "BookOverview"
  }

  @Serializable
  data object FolderPicker : Compose {
    override val trackingName: String get() = "FolderPicker"
  }

  @Serializable
  data class SelectFolderType(
    val uri:
    @Serializable(with = UriSerializer::class)
    Uri,
    val origin: Origin,
  ) : Compose {
    override val trackingName: String = "SelectFolderType"
  }

  @Serializable
  data class ImportAudiobooks(
    val uri:
    @Serializable(with = UriSerializer::class)
    Uri,
    val type: FolderType,
    val origin: Origin,
  ) : Compose {
    override val trackingName: String = "ImportAudiobooks"
  }

  @Serializable
  data object OnboardingDefinition : Compose {
    override val trackingName: String get() = "OnboardingDefinition"
  }

  @Serializable
  data object OnboardingWelcome : Compose {
    override val trackingName: String get() = "OnboardingWelcome"
  }

  @Serializable
  data object OnboardingCompletion : Compose {
    override val trackingName: String get() = "OnboardingCompletion"
  }

  @Serializable
  data object OnboardingBatteryOptimization : Compose {
    override val trackingName: String get() = "OnboardingBatteryOptimization"
  }

  @Serializable
  data object OnboardingExplanation : Compose {
    override val trackingName: String get() = "OnboardingExplanation"
  }

  data object BatteryOptimization : Destination

  @Serializable
  data class AddContent(val origin: Origin) : Compose {
    override val trackingName: String = "AddContent"
  }
}
