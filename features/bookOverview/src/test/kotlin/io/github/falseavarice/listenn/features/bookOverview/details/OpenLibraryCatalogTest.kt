package io.github.falseavarice.listenn.features.bookOverview.details

import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals

internal class OpenLibraryCatalogTest {

  @Test
  fun lookupReturnsSynopsisAndTheFollowingSeriesWork() {
    val api = FakeOpenLibraryApi(
      searchResponse = OpenLibrarySearchResponse(
        docs = listOf(
          OpenLibrarySearchWork(
            key = "/works/OL-WRONG",
            title = "The Fellowship of the Ring",
            authors = listOf("Different Author"),
          ),
          OpenLibrarySearchWork(
            key = "/works/OL27513W",
            title = "The Fellowship of the Ring",
            authors = listOf("J.R.R. Tolkien"),
          ),
        ),
      ),
      workResponse = OpenLibraryWork(
        description = Json.parseToJsonElement("""{"value":"An epic journey."}"""),
        series = listOf(
          OpenLibraryWorkSeries(
            series = OpenLibrarySeriesReference("/series/OL330052L"),
          ),
        ),
      ),
      seriesResponse = OpenLibrarySeriesSeeds(
        entries = listOf(
          OpenLibrarySeriesEntry("/works/OL27513W", "The Fellowship of the Ring"),
          OpenLibrarySeriesEntry("/works/OL27479W", "The Two Towers"),
        ),
      ),
    )

    val result = kotlinx.coroutines.runBlocking {
      OpenLibraryCatalog(api).lookup("The Fellowship of the Ring", "J. R. R. Tolkien")
    }

    assertEquals("An epic journey.", result.synopsis)
    assertEquals("The Two Towers", result.nextSeriesTitle)
    assertEquals("/works/OL27513W", result.workKey)
    assertEquals("/series/OL330052L", result.seriesKey)
  }

  @Test
  fun lookupIgnoresSeriesNumberPrefixInLocalTitle() {
    val api = FakeOpenLibraryApi(
      searchResponse = OpenLibrarySearchResponse(
        docs = listOf(OpenLibrarySearchWork("/works/OL-TEST", "Descent of Angels", listOf("Mitchel Scanlon"))),
      ),
      workResponse = OpenLibraryWork(description = Json.parseToJsonElement(""""A journey to Caliban."""")),
    )

    val result = kotlinx.coroutines.runBlocking {
      OpenLibraryCatalog(api).lookup("06. Descent of Angels", "Mitchel Scanlon")
    }

    assertEquals("Descent of Angels", api.searchedTitle)
    assertEquals("A journey to Caliban.", result.synopsis)
  }

  @Test
  fun lookupDoesNotSelectAWorkWhenTheTitleDoesNotMatchExactly() {
    val api = FakeOpenLibraryApi(
      searchResponse = OpenLibrarySearchResponse(
        docs = listOf(
          OpenLibrarySearchWork(
            key = "/works/OL-WRONG",
            title = "A Different Book",
            authors = listOf("Author"),
          ),
        ),
      ),
    )

    val result = kotlinx.coroutines.runBlocking {
      OpenLibraryCatalog(api).lookup("Requested Book", "Author")
    }

    assertEquals(CatalogDetails(), result)
  }

  @Test
  fun lookupDoesNotTreatTheFirstSeriesEntryAsNextWhenCurrentWorkIsMissing() {
    val api = FakeOpenLibraryApi(
      searchResponse = OpenLibrarySearchResponse(
        docs = listOf(OpenLibrarySearchWork("/works/OL27513W", "The Fellowship of the Ring")),
      ),
      workResponse = OpenLibraryWork(
        series = listOf(
          OpenLibraryWorkSeries(
            series = OpenLibrarySeriesReference("/series/OL330052L"),
          ),
        ),
      ),
      seriesResponse = OpenLibrarySeriesSeeds(
        entries = listOf(OpenLibrarySeriesEntry("/works/OL27479W", "The Two Towers")),
      ),
    )

    val result = kotlinx.coroutines.runBlocking {
      OpenLibraryCatalog(api).lookup("The Fellowship of the Ring", null)
    }

    assertEquals(null, result.nextSeriesTitle)
  }

  private class FakeOpenLibraryApi(
    private val searchResponse: OpenLibrarySearchResponse,
    private val workResponse: OpenLibraryWork = OpenLibraryWork(),
    private val seriesResponse: OpenLibrarySeriesSeeds = OpenLibrarySeriesSeeds(),
  ) : OpenLibraryApi {

    var searchedTitle: String? = null
      private set

    override suspend fun search(
      title: String,
      author: String?,
      fields: String,
      limit: Int,
    ): OpenLibrarySearchResponse {
      searchedTitle = title
      return searchResponse
    }

    override suspend fun work(workId: String): OpenLibraryWork = workResponse

    override suspend fun seriesSeeds(seriesId: String): OpenLibrarySeriesSeeds = seriesResponse
  }
}
