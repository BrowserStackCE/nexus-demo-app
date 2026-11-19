package com.demobank.app.data.api

import com.demobank.app.data.model.LoginRequest
import com.demobank.app.data.model.LoginResponse
import com.demobank.app.data.model.PostDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.net.ProxySelector
import java.util.concurrent.TimeUnit

/**
 * Auth API — POST https://reqres.in/api/login
 * Fired on Login/Register to generate BrowserStack Network Log traffic.
 */
interface AuthApi {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/users/2")
    suspend fun getUser(): ResponseBody
}

/**
 * Dashboard API — GET https://jsonplaceholder.typicode.com/posts
 * Fired on Dashboard; first 5 titles map to mock transaction names.
 */
interface DashboardApi {
    @GET("posts")
    suspend fun getPosts(@retrofit2.http.Query("_limit") limit: Int = 5): List<PostDto>

    @GET("users")
    suspend fun getUsers(@retrofit2.http.Query("_limit") limit: Int = 3): ResponseBody

    @GET("todos/1")
    suspend fun getTodo(): ResponseBody

    @POST("posts")
    suspend fun createPost(@Body body: Map<String, String>): ResponseBody
}

/**
 * Dual Retrofit clients sharing one proxy-aware OkHttp client so Auth,
 * Dashboard, and extra demo calls appear in BrowserStack Network Logs.
 */
object NetworkModule {

    // BASIC is enough for logcat; BrowserStack Network Logs intercept TLS at the proxy.
    // BODY logging of large JSON was a major source of UI jank.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .proxySelector(ProxySelector.getDefault())
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor(loggingInterceptor)
        .build()

    val authApi: AuthApi = Retrofit.Builder()
        .baseUrl("https://reqres.in/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthApi::class.java)

    val dashboardApi: DashboardApi = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DashboardApi::class.java)
}
