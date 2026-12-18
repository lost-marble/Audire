package io.github.falseavarice.listenn.app.misc

import android.app.PendingIntent
import android.content.Context
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.app.MainActivity
import io.github.falseavarice.listenn.core.playback.notification.MainActivityIntentProvider

@Inject
class MainActivityIntentProviderImpl(private val context: Context) : MainActivityIntentProvider {

  override fun toCurrentBook(): PendingIntent {
    val intent = MainActivity.goToBookIntent(context)
    return PendingIntent.getActivity(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
