package io.github.falseavarice.listenn.core.playback.session

import android.os.Bundle
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.ListenableFuture
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.playback.misc.Decibel
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal sealed interface CustomCommand {

  @Serializable
  data class PrepareBook(
    val bookId: BookId,
    val chapterId: ChapterId? = null,
    val positionMs: Long = 0,
    val play: Boolean = false,
    val fromQueue: Boolean = false,
  ) : CustomCommand

  @Serializable
  data object ForceSeekToNext : CustomCommand

  @Serializable
  data object ForceSeekToPrevious : CustomCommand

  @Serializable
  data class UnloadForProgressChange(val bookId: BookId) : CustomCommand

  @Serializable
  data class SetSkipSilence(val skipSilence: Boolean) : CustomCommand

  @Serializable
  data class SetGain(val gain: Decibel) : CustomCommand

  @Serializable
  data class SetEqualizer(val bands: List<Int>) : CustomCommand

  companion object {

    const val CUSTOM_COMMAND_ACTION = "io.github.falseavarice.listenn.command"
    internal const val CUSTOM_COMMAND_EXTRA = "io.github.falseavarice.listenn.commandExtra"
    internal fun parse(
      command: SessionCommand,
      args: Bundle,
    ): CustomCommand? {
      if (command.customAction != CUSTOM_COMMAND_ACTION) {
        return null
      }
      val json = args.getString(CUSTOM_COMMAND_EXTRA) ?: return null
      return Json.decodeFromString(serializer(), json)
    }
  }
}

@IgnorableReturnValue
internal fun MediaController.sendCustomCommand(command: CustomCommand): ListenableFuture<SessionResult> {
  val json = Json.encodeToString(CustomCommand.serializer(), command)
  return sendCustomCommand(
    SessionCommand(CustomCommand.CUSTOM_COMMAND_ACTION, Bundle.EMPTY),
    Bundle().apply {
      putString(CustomCommand.CUSTOM_COMMAND_EXTRA, json)
    },
  )
}
