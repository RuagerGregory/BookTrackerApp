package com.code.book.data.network.api

import com.code.book.data.network.model.GoogleBooksResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleBooksApi {
    
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 20,
        @Query("startIndex") startIndex: Int = 0,
        @Query("langRestrict") langRestrict: String = "zh"
    ): Response<GoogleBooksResponse>
    
    @GET("volumes")
    suspend fun searchBooksByIsbn(
        @Query("q") isbn: String
    ): Response<GoogleBooksResponse>
    
    @GET("volumes")
    suspend fun searchBooksByTitle(
        @Query("q") title: String,
        @Query("maxResults") maxResults: Int = 10
    ): Response<GoogleBooksResponse>
    
    @GET("volumes")
    suspend fun searchBooksByAuthor(
        @Query("q") author: String,
        @Query("maxResults") maxResults: Int = 10
    ): Response<GoogleBooksResponse>
    
    companion object {
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
    }
}
