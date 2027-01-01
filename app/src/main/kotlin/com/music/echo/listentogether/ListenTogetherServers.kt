package echo.music.iad1tya.listentogether

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
data class ListenTogetherServer(
  val name: String,
  val url: String,
  val location: String,
  val operator: String,
)

object ListenTogetherServers {
  private const val SERVER_JSON_URL =
    "https://raw.githubusercontent.com/EchoMusicApp/Echo-Music/refs/heads/main/app/server.json"

  val FALLBACK_SERVERS =
    listOf(
      ListenTogetherServer(
        name = "Metrolist Server",
        url = "wss://metroserverx.meowery.eu/ws",
        location = "Poland",
        operator = "Metrolist",
      ),
    )

  private val serverStore =
    ListenTogetherServerStore {
      withContext(Dispatchers.IO) {
        fetchServer(client = OkHttpClient(), url = SERVER_JSON_URL)
      }
    }

  val serversFlow: StateFlow<List<ListenTogetherServer>> = serverStore.serversFlow

  val servers: List<ListenTogetherServer>
    get() = serverStore.servers

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  init {
    scope.launch { serverStore.refresh() }
  }

  val defaultServerUrl: String
    get() = serverStore.defaultServerUrl

  fun findByUrl(url: String): ListenTogetherServer? = serverStore.findByUrl(url)

  fun parseServer(json: String): ListenTogetherServer? {
    if (json.isBlank()) return null

    return try {
      val jsonObject = Json.parseToJsonElement(json).jsonObject
      fun read(key: String, fallback: String): String =
        runCatching { jsonObject[key]?.takeUnless { it == JsonNull }?.jsonPrimitive?.content?.trim() }
          .getOrNull()
          ?.takeIf { it.isNotEmpty() }
          ?: fallback

      ListenTogetherServer(
        name = read("name", "Hugging Face Sync"),
        url = read("serverUrl", "wss://devilmi-vivi-music-listen-together.hf.space"),
        location = read("region", "Global - VIVIDH"),
        operator = read("operator", ""),
      )
    } catch (_: Exception) {
      null
    }
  }

  fun fetchServer(client: OkHttpClient, url: String): ListenTogetherServer? {
    return try {
      val request = Request.Builder().url(url).build()
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return null
        parseServer(response.body?.string().orEmpty())
      }
    } catch (_: IOException) {
      null
    } catch (_: IllegalArgumentException) {
      null
    }
  }
}

class ListenTogetherServerStore(
  private val fetcher: suspend () -> ListenTogetherServer?,
) {
  private val _servers = MutableStateFlow(ListenTogetherServers.FALLBACK_SERVERS)

  val serversFlow: StateFlow<List<ListenTogetherServer>> = _servers

  val servers: List<ListenTogetherServer>
    get() = _servers.value

  val defaultServerUrl: String
    get() = servers.first().url

  fun findByUrl(url: String): ListenTogetherServer? = servers.firstOrNull { it.url == url }

  suspend fun refresh() {
    try {
      fetcher()?.let { server -> _servers.value = listOf(server) }
    } catch (cancelled: CancellationException) {
      throw cancelled
    } catch (_: Exception) {
      // Keep the known-good fallback when the remote server list is unavailable.
    }
  }
}
