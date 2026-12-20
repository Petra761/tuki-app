package bo.tuki.app.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Esquema ProblemDetails (RFC 9457) que devuelve el backend ante cualquier error.
// La app traduce `code` a sus propios mensajes; nunca muestra `title` ni `detail`.
@Serializable
data class ProblemDetailsDto(
    val status: Int? = null,
    val code: String? = null,
    val errors: Map<String, List<String>> = emptyMap(),
)

// Lee el cuerpo de error de forma tolerante: si viene vacío o no es JSON válido,
// devuelve null para que quien llama use el respaldo según el código HTTP.
fun parseProblemDetails(json: Json, rawBody: String?): ProblemDetailsDto? {
    if (rawBody.isNullOrBlank()) return null
    return runCatching { json.decodeFromString<ProblemDetailsDto>(rawBody) }.getOrNull()
}
