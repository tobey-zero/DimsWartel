package com.example.network

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

class AuthInterceptor(private val token: String) : okhttp3.Interceptor {
    override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}

// Global variable for simple token storage
var currentToken: String? = null
var currentRole: String? = null

val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
    .addInterceptor { chain ->
        var request = chain.request()
        currentToken?.let { token ->
            request = request.newBuilder().addHeader("Authorization", "Bearer $token").build()
        }
        chain.proceed(request)
    }
    .build()

val retrofit = Retrofit.Builder()
    // 10.0.2.2 is the special alias to your host loopback interface in Android emulator
    .baseUrl("http://192.168.1.12:3000")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create())
    .build()

val apiService: ApiService = retrofit.create(ApiService::class.java)

interface ApiService {
    @POST("/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("/admin/users")
    suspend fun getUsers(): List<User>

    @POST("/admin/users")
    suspend fun createUser(@Body user: UserRequest): User

    @PUT("/admin/users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: UserRequest): DefaultResponse

    @DELETE("/admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): DefaultResponse
}

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val token: String, val role: String, val message: String)
data class User(val id: Int, val username: String, val role: String)
data class UserRequest(val username: String, val password: String, val role: String)
data class DefaultResponse(val message: String)
