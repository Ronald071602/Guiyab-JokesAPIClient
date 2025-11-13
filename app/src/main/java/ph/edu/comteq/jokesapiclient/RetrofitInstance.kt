package ph.edu.comteq.jokesapiclient

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitInstance {
    // base URL
    private const val Base_URL = "https://programmingwizards.tech/"

    // logging interceptor - helps use see what is happening
    private val loggingInterceptor = HttpLoggingInterceptor().apply{
        level = HttpLoggingInterceptor.Level.BODY
    }
    // OkHttp Client
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Retrofit Instance
    private val retrofit = Retrofit.Builder()
        .baseUrl(Base_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // API Service
    val jokeAPI: JokesAPIService = retrofit.create(JokesAPIService::class.java)

}
