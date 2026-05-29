package com.example.data

import android.content.Context
import androidx.room.Room
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SakugaRepository(context: Context) {

    private val database = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "sakuga_database"
    ).build()

    private val postDao = database.postDao()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://www.sakugabooru.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api = retrofit.create(SakugaApi::class.java)

    val savedPosts: Flow<List<SakugaPost>> = postDao.getAllPosts()

    fun isPostSaved(id: Int): Flow<Boolean> = postDao.isPostSaved(id)

    suspend fun savePost(post: SakugaPost) {
        postDao.insertPost(post.copy(savedTimestamp = System.currentTimeMillis()))
    }

    suspend fun removePost(id: Int) {
        postDao.deletePostById(id)
    }

    suspend fun searchPosts(tags: String, page: Int = 1): List<SakugaPost> {
        return try {
            api.getPosts(tags = tags.ifEmpty { null }, page = page)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
