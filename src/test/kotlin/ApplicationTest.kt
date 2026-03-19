package org.delcom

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

        val response = client.get("/api/auctions?page=1&pageSize=3&search=iphone")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("items"))
        assertTrue(body.contains("iPhone"))
    }
}
