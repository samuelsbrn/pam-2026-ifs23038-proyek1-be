package org.delcom.helpers

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import org.delcom.data.ErrorResponse

suspend fun ApplicationCall.respondError(statusCode: HttpStatusCode, message: String) {
    respond(statusCode, ErrorResponse(message))
}
