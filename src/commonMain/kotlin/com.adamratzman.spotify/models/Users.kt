/* Spotify Web API, Kotlin Wrapper; MIT License, 2017-2022; Original author: Adam Ratzman */
package com.adamratzman.spotify.models

import com.adamratzman.spotify.SpotifyScope
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.encoding.decodeStructure
import kotlinx.serialization.encoding.encodeStructure

/**
 * Private information about a Spotify user. Each field may require a specific scope.
 *
 * @param displayName The name displayed on the user’s profile. null if not available.
 * @param href A link to the Web API endpoint for this user.
 * @param id The Spotify user ID for the user
 * @param images The user’s profile image.
 * @param type The object type: “user”
 */
@Serializable
public data class SpotifyUserInformation(
    @SerialName("external_urls") override val externalUrlsString: Map<String, String>,
    override val href: String,
    override val id: String,
    override val uri: UserUri,

    @SerialName("display_name") val displayName: String? = null,
    val images: List<SpotifyImage>? = null,
    val type: String
) : CoreObject() {
    override fun getMembersThatNeedApiInstantiation(): List<NeedsApi?> = listOf(this)
}

/**
 * Public information about a Spotify user
 *
 * @param displayName The name displayed on the user’s profile. null if not available.
 * @param followers Information about the followers of this user.
 * @param href A link to the Web API endpoint for this user.
 * @param id The Spotify user ID for this user.
 * @param images The user’s profile image.
 * @param type The object type: “user”
 */
@Serializable
public data class SpotifyPublicUser(
    @SerialName("external_urls") override val externalUrlsString: Map<String, String>,
    override val href: String,
    override val id: String,
    override val uri: UserUri,

    @SerialName("display_name") val displayName: String? = null,
    val followers: Followers = Followers(null, -1),
    val images: List<SpotifyImage> = listOf(),
    val type: String
) : CoreObject() {
    override fun getMembersThatNeedApiInstantiation(): List<NeedsApi?> = listOf(this)
}

/**
 * Information about a Spotify user's followers
 *
 * @param href Will always be null, per the Spotify documentation,
 * until the Web API is updated to support this.
 *
 * @param total Null or -1 if the user object does not contain followers, otherwise the amount of followers the user has
 */
@Serializable(with = FollowersSerializer::class)
public data class Followers(
    val href: String? = null,
    @SerialName("total") val total: Int? = null
)

// custom serializer to convert total (which now is a double from spotify's response) to int, because it should be an int
private object FollowersSerializer : KSerializer<Followers> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Followers") {
        element<String?>("href")
        element<Int?>("total")
    }

    override fun serialize(encoder: Encoder, value: Followers) {
        encoder.encodeStructure(descriptor) {
            encodeNullableSerializableElement(descriptor, 0, String.serializer(), value.href)
            encodeNullableSerializableElement(descriptor, 1, Int.serializer(), value.total)
        }
    }

    override fun deserialize(decoder: Decoder): Followers {
        return decoder.decodeStructure(descriptor) {
            var href: String? = null
            var total: Int? = null

            while (true) {
                when (val index = decodeElementIndex(descriptor)) {
                    0 -> href = decoder.decodeNullableSerializableValue(String.serializer())
                    1 -> total = decoder.decodeNullableSerializableValue(Double.serializer())?.toInt()
                    CompositeDecoder.DECODE_DONE -> break
                    else -> error("Unexpected index: $index")
                }
            }

            Followers(href, total)
        }
    }
}

@Serializable
public data class ExplicitContentSettings(
    @SerialName("filter_enabled") val filterEnabled: Boolean,
    @SerialName("filter_locked") val filterLocked: Boolean
)
