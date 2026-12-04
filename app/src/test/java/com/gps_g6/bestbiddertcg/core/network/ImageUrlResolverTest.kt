
package com.gps_g6.bestbiddertcg.core.network

import org.junit.Assert.*
import org.junit.Test

class ImageUrlResolverTest {

    @Test
    fun `valid upload path resolves to backend URL`() {
        val result = NetworkModule.resolveImageUrl(
            "/uploads/piplup.jpg"
        )

        assertEquals(
            "${NetworkModule.BASE_URL}uploads/piplup.jpg",
            result
        )
    }

    @Test
    fun `absolute backend upload URL is accepted`() {
        val url = "${NetworkModule.BASE_URL}uploads/piplup.jpg"

        assertEquals(url, NetworkModule.resolveImageUrl(url))
    }

    @Test
    fun `valid Cloudinary URL is accepted`() {
        val url =
            "https://res.cloudinary.com/ee6azugw/image/upload/bestbidder/card-1.jpg"

        assertEquals(url, NetworkModule.resolveImageUrl(url))
    }

    @Test
    fun `Cloudinary URL with another account is rejected`() {
        val url =
            "https://res.cloudinary.com/another-cloud/image/upload/bestbidder/card-1.jpg"

        assertNull(NetworkModule.resolveImageUrl(url))
    }

    @Test
    fun `null and empty image references return null`() {
        assertNull(NetworkModule.resolveImageUrl(null))
        assertNull(NetworkModule.resolveImageUrl(""))
        assertNull(NetworkModule.resolveImageUrl("   "))
    }

    @Test
    fun `filename without uploads path is rejected`() {
        assertNull(
            NetworkModule.resolveImageUrl("piplup.jpg")
        )
    }

    @Test
    fun `external URLs are rejected`() {
        assertNull(
            NetworkModule.resolveImageUrl(
                "https://example.com/image.jpg"
            )
        )
    }

    @Test
    fun `path traversal is rejected`() {
        assertNull(
            NetworkModule.resolveImageUrl(
                "/uploads/../private/file.jpg"
            )
        )

        assertNull(
            NetworkModule.resolveImageUrl(
                "/uploads/..%2Fprivate/file.jpg"
            )
        )
    }

    @Test
    fun `query strings fragments and backslashes are rejected`() {
        assertNull(
            NetworkModule.resolveImageUrl(
                "/uploads/card.jpg?token=123"
            )
        )

        assertNull(
            NetworkModule.resolveImageUrl(
                "/uploads/card.jpg#fragment"
            )
        )

        assertNull(
            NetworkModule.resolveImageUrl(
                "/uploads\\card.jpg"
            )
        )
    }
}