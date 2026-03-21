package org.delcom

import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module()
        }
        client.get("/").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

    @Test
    fun testRegisterAndLogin() = testApplication {
        application {
            module()
        }

        val registerResponse = client.post("/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "name": "Test User",
                  "email": "testuser@auction.dev",
                  "password": "password123"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, registerResponse.status)
        assertTrue(registerResponse.bodyAsText().contains("token"))

        val loginResponse = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "email": "testuser@auction.dev",
                  "password": "password123"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.OK, loginResponse.status)
        assertTrue(loginResponse.bodyAsText().contains("token"))
    }

    @Test
    fun testAuctionListPaginationAndSearch() = testApplication {
        application {
            module()
        }

        val sellerToken = registerAndGetToken(
            client = client,
            name = "Search Seller",
            email = "search-seller@auction.dev",
            password = "password123"
        )

        val endAt = System.currentTimeMillis() + 86_400_000
        val createResponse = client.post("/api/auctions") {
            header(HttpHeaders.Authorization, "Bearer $sellerToken")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "iPhone Test Listing",
                  "description": "Data untuk test search",
                  "category": "Electronics",
                  "condition": "LIKE_NEW",
                  "startPrice": 5000000,
                  "buyNowPrice": 7000000,
                  "endAt": $endAt,
                  "imageUrl": "https://example.com/iphone-test.jpg"
                }
                """.trimIndent()
            )
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)

        val response = client.get("/api/auctions?page=1&limit=3&search=iphone&category=electronics")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("items"))
        assertTrue(body.contains("iPhone"))
        assertTrue(body.contains("\"pageSize\":3"), body)
    }

    @Test
    fun testAuctionDetailIncludesBids() = testApplication {
        application {
            module()
        }

        val sellerToken = registerAndGetToken(
            client = client,
            name = "Seller User",
            email = "seller@auction.dev",
            password = "password123"
        )
        val bidderToken = registerAndGetToken(
            client = client,
            name = "Bidder User",
            email = "bidder@auction.dev",
            password = "password123"
        )

        val endAt = System.currentTimeMillis() + 86_400_000
        val createResponse = client.post("/api/auctions") {
            header(HttpHeaders.Authorization, "Bearer $sellerToken")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Auction Detail Bid Test",
                  "description": "Detail harus menyertakan bids",
                  "category": "Electronics",
                  "condition": "LIKE_NEW",
                  "startPrice": 1000000,
                  "buyNowPrice": 2000000,
                  "endAt": $endAt,
                  "imageUrl": "https://example.com/image.jpg"
                }
                """.trimIndent()
            )
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)

        val auctionId = extractJsonString(createResponse.bodyAsText(), "id")

        val placeBidResponse = client.post("/api/auctions/$auctionId/bids") {
            header(HttpHeaders.Authorization, "Bearer $bidderToken")
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "amount": 1200000
                }
                """.trimIndent()
            )
        }
        assertEquals(HttpStatusCode.Created, placeBidResponse.status)

        val detailResponse = client.get("/api/auctions/$auctionId")
        assertEquals(HttpStatusCode.OK, detailResponse.status)

        val detailBody = detailResponse.bodyAsText()
        assertTrue(detailBody.contains("\"bids\""), detailBody)
        assertTrue(detailBody.contains("bidder@auction.dev"), detailBody)
    }

    private suspend fun registerAndGetToken(
        client: HttpClient,
        name: String,
        email: String,
        password: String
    ): String {
        val registerResponse = client.post("/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "name": "$name",
                  "email": "$email",
                  "password": "$password"
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, registerResponse.status)
        return extractJsonString(registerResponse.bodyAsText(), "token")
    }

    private fun extractJsonString(body: String, key: String): String {
        val regex = """"$key"\s*:\s*"([^"]+)"""".toRegex()
        return regex.find(body)?.groupValues?.get(1)
            ?: error("Key '$key' not found in response body: $body")
    }
}
