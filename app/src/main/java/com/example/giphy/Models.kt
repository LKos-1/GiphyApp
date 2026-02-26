package com.example.giphy

import com.google.gson.annotations.SerializedName

data class GiphyResponse(
    val data: List<GifDto>
)

data class GifDto(
    val id: String,
    val title: String,
    val images: ImagesDto
)

data class ImagesDto(
    @SerializedName("fixed_width")
    val fixedWidth: FixedWidthDto,
    val original: OriginalDto
)

data class FixedWidthDto(
    val url: String
)

data class OriginalDto(
    val url: String
)