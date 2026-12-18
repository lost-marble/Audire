package io.github.falseavarice.listenn.features.cover.api

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

internal class CoverApiTest {

  @Test
  fun `uses the search token and decodes matching cover results`() = runTest {
    val client = OkHttpClient.Builder().addInterceptor { chain ->
      val request = chain.request()
      assertEquals("unicorns", request.url.queryParameter("q"))
      val body = when (request.url.encodedPath) {
        "/" -> "vqd=123-456&"
        "/i.js" -> {
          assertEquals("123-456", request.url.queryParameter("vqd"))
          """{"next":null,"results":[{"width":300,"height":300,"image":"https://example.com/cover.png","thumbnail":"https://example.com/thumb.png"}]}"""
        }
        else -> error("Unexpected request to ${request.url}")
      }
      Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(200)
        .message("OK")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()
    }.build()
    val module = object : CoverModule {}
    val api = CoverApi(module.internalApi(client))

    val token = assertNotNull(api.token("unicorns"))
    assertEquals("123-456", token)
    assertEquals("https://example.com/cover.png", api.search("unicorns", token).results.single().image)
  }
}
