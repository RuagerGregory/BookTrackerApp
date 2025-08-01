package com.code.book.data.network.model

import com.google.gson.annotations.SerializedName

data class GoogleBooksResponse(
    @SerializedName("items")
    val items: List<GoogleBookItem>? = null,
    @SerializedName("totalItems")
    val totalItems: Int = 0
)

data class GoogleBookItem(
    @SerializedName("id")
    val id: String,
    @SerializedName("volumeInfo")
    val volumeInfo: VolumeInfo
)

data class VolumeInfo(
    @SerializedName("title")
    val title: String,
    @SerializedName("authors")
    val authors: List<String>? = null,
    @SerializedName("publisher")
    val publisher: String? = null,
    @SerializedName("publishedDate")
    val publishedDate: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("industryIdentifiers")
    val industryIdentifiers: List<IndustryIdentifier>? = null,
    @SerializedName("categories")
    val categories: List<String>? = null,
    @SerializedName("imageLinks")
    val imageLinks: ImageLinks? = null
)

data class IndustryIdentifier(
    @SerializedName("type")
    val type: String,
    @SerializedName("identifier")
    val identifier: String
)

data class ImageLinks(
    @SerializedName("thumbnail")
    val thumbnail: String? = null,
    @SerializedName("smallThumbnail")
    val smallThumbnail: String? = null
)
