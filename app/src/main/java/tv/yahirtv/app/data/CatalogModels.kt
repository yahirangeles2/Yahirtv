package tv.yahirtv.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatalogResponse(
    val section: String,
    val page: Int,
    val items: List<CatalogItem>
)

@Serializable
data class CatalogItem(
    val id: Int,
    val title: String,
    val overview: String,
    @SerialName("posterUrl") val posterUrl: String? = null,
    @SerialName("backdropUrl") val backdropUrl: String? = null,
    val rating: Double,
    @SerialName("releaseDate") val releaseDate: String,
    val mediaType: String = "movie",
    val playbackUrl: String? = null,
    val playbackType: String? = null
)

@Serializable
data class DetailResponse(
    val item: CatalogItem,
    val playbackUrl: String? = null,
    val playbackType: String? = null
)
