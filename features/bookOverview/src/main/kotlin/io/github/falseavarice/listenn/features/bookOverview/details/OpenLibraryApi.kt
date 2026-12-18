package io.github.falseavarice.listenn.features.bookOverview.details

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

  @GET("search.json")
  suspend fun search(
    @Query("title") title: String,
    @Query("author") author: String?,
    @Query("fields") fields: String = "key,title,author_name",
    @Query("limit") limit: Int = 10,
  ): OpenLibrarySearchResponse

  @GET("works/{workId}.json")
  suspend fun work(@Path("workId") workId: String): OpenLibraryWork

  @GET("series/{seriesId}/seeds.json")
  suspend fun seriesSeeds(@Path("seriesId") seriesId: String): OpenLibrarySeriesSeeds
}

@Serializable
data class OpenLibrarySearchResponse(val docs: List<OpenLibrarySearchWork> = emptyList())

@Serializable
data class OpenLibrarySearchWork(
  val key: String,
  val title: String,
  @SerialName("author_name")
  val authors: List<String> = emptyList(),
)

@Serializable
data class OpenLibraryWork(
  val description: JsonElement? = null,
  val series: List<OpenLibraryWorkSeries> = emptyList(),
)

@Serializable
data class OpenLibraryWorkSeries(val series: OpenLibrarySeriesReference)

@Serializable
data class OpenLibrarySeriesReference(val key: String)

@Serializable
data class OpenLibrarySeriesSeeds(val entries: List<OpenLibrarySeriesEntry> = emptyList())

@Serializable
data class OpenLibrarySeriesEntry(
  val url: String,
  val title: String,
)
