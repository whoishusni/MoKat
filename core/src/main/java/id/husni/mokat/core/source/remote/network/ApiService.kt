package id.husni.mokat.core.source.remote.network

import id.husni.mokat.core.source.remote.response.ActorDetailResponse
import id.husni.mokat.core.source.remote.response.GenreListResponse
import id.husni.mokat.core.source.remote.response.MovieDetailResponse
import id.husni.mokat.core.source.remote.response.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("3/discover/movie")
    suspend fun getAllMovies(
        @Query("api_key") api_key: String,
        @Query("language") language: String
    ): MovieResponse

    @GET("3/{media_type}/{category}")
    suspend fun getMediaByCategory(
        @Path("media_type") mediaType: String,
        @Path("category") category: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("page") page: Int
    ): MovieResponse

    @GET("3/search/{media_type}")
    suspend fun searchMedia(
        @Path("media_type") mediaType: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("query") query: String,
        @Query("page") page: Int
    ): MovieResponse

    @GET("3/trending/{media_type}/day")
    suspend fun getTrending(
        @Path("media_type") mediaType: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): MovieResponse

    @GET("3/genre/{media_type}/list")
    suspend fun getGenres(
        @Path("media_type") mediaType: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): GenreListResponse

    @GET("3/discover/{media_type}")
    suspend fun discoverMedia(
        @Path("media_type") mediaType: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String,
        @Query("with_genres") withGenres: String? = null,
        @Query("primary_release_year") movieYear: Int? = null,
        @Query("first_air_date_year") tvYear: Int? = null
    ): MovieResponse

    @GET("3/{media_type}/{id}")
    suspend fun getMediaDetail(
        @Path("media_type") mediaType: String,
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("append_to_response") appendToResponse: String = "credits,videos,similar"
    ): MovieDetailResponse

    @GET("3/person/{person_id}")
    suspend fun getActorDetail(
        @Path("person_id") personId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("append_to_response") appendToResponse: String = "combined_credits"
    ): ActorDetailResponse
}
