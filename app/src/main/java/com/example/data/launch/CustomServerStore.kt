package com.example.data.launch

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class CustomServerStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadServers(): List<RealCloudServer> {
        val raw = prefs.getString(KEY_SERVERS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val url = obj.optString("webUrl")
                    val server = RealCloudServerCatalog.createCustomServer(
                        name = obj.optString("name"),
                        region = obj.optString("region"),
                        rawUrl = url,
                        id = id
                    ) ?: continue
                    add(server)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveServers(servers: List<RealCloudServer>) {
        val array = JSONArray()
        servers.filter { it.isCustom }.forEach { server ->
            array.put(
                JSONObject()
                    .put("id", server.id)
                    .put("name", server.name)
                    .put("region", server.region)
                    .put("webUrl", server.webUrl)
            )
        }
        prefs.edit().putString(KEY_SERVERS, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "playverse_custom_servers"
        const val KEY_SERVERS = "custom_servers_json"
    }
}
