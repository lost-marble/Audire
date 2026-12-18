package io.github.falseavarice.audire.features.bookOverview.details

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

@ContributesTo(AppScope::class)
interface OpenLibraryModule {

  @Provides
  @SingleIn(AppScope::class)
  fun openLibraryApi(): OpenLibraryApi {
    val client = OkHttpClient.Builder()
      .addInterceptor { chain ->
        chain.proceed(
          chain.request()
            .newBuilder()
            .header("User-Agent", "Audire (https://github.com/lost-marble/Audire)")
            .build(),
        )
      }
      .build()
    val json = Json {
      ignoreUnknownKeys = true
    }
    return Retrofit.Builder()
      .baseUrl("https://openlibrary.org/")
      .client(client)
      .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
      .build()
      .create()
  }
}
