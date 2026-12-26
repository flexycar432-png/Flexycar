package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OwnedGamesEnvelope(
    @Json(name = "response") val response: OwnedGamesResponse? = null
)

@JsonClass(generateAdapter = true)
data class OwnedGamesResponse(
    @Json(name = "game_count") val gameCount: Int? = 0,
    @Json(name = "games") val games: List<SteamOwnedGame>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class SteamOwnedGame(
    @Json(name = "appid") val appId: Int,
    @Json(name = "name") val name: String? = null,
    @Json(name = "playtime_forever") val playtimeForever: Int? = 0,
    @Json(name = "img_icon_url") val imgIconUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class PlayerSummariesEnvelope(
    @Json(name = "response") val response: PlayerSummariesResponse? = null
)

@JsonClass(generateAdapter = true)
data class PlayerSummariesResponse(
    @Json(name = "players") val players: List<SteamPlayerSummary>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class SteamPlayerSummary(
    @Json(name = "steamid") val steamId: String,
    @Json(name = "personaname") val personaName: String? = null,
    @Json(name = "avatarfull") val avatarFull: String? = null
)

interface SteamWebApiService {
    @GET("IPlayerService/GetOwnedGames/v0001/")
    suspend fun getOwnedGames(
        @Query("key") apiKey: String,
        @Query("steamid") steamId: String,
        @Query("include_appinfo") includeAppInfo: Int = 1,
        @Query("include_played_free_games") includeFreeGames: Int = 1,
        @Query("format") format: String = "json"
    ): OwnedGamesEnvelope

    @GET("ISteamUser/GetPlayerSummaries/v0002/")
    suspend fun getPlayerSummaries(
        @Query("key") apiKey: String,
        @Query("steamids") steamIds: String,
        @Query("format") format: String = "json"
    ): PlayerSummariesEnvelope
}

object SteamWebApiClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: SteamWebApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.steampowered.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SteamWebApiService::class.java)
    }
}
