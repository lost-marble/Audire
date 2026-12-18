package io.github.falseavarice.audire.core.remoteconfig.firebase

import com.google.firebase.installations.FirebaseInstallations
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import io.github.falseavarice.audire.core.logging.api.Logger
import io.github.falseavarice.audire.core.remoteconfig.api.FmcTokenProvider
import kotlinx.coroutines.tasks.await

@ContributesBinding(AppScope::class)
class FcmTokenProviderImpl : FmcTokenProvider {

  override suspend fun token(): String? {
    val tokenResult = try {
      FirebaseInstallations.getInstance().getToken(true)
        .await()
    } catch (e: Exception) {
      Logger.w(e)
      return null
    }
    return tokenResult.token
  }
}
