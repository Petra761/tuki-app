package bo.tuki.app.feature.auth.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubOAuthClientTest {
    @Test
    fun `buildAuthorizeUrl incluye parametros requeridos y sin secreto`() {
        val client = GitHubOAuthClient(
            clientId = "Ov23liTestClientId",
            stateGenerator = { "estado-seguro-123" },
        )

        val url = client.buildAuthorizeUrl(GitHubOAuthOrigin.WELCOME)

        assertNotNull(url)
        assertTrue(url!!.startsWith("${GitHubOAuthClient.AUTHORIZE_BASE_URL}?"))
        assertTrue(url.contains("client_id=Ov23liTestClientId"))
        assertTrue(url.contains("scope=user%3Aemail"))
        assertTrue(url.contains("redirect_uri=tuki%3A%2F%2Foauth%2Fgithub"))
        assertTrue(url.contains("state=estado-seguro-123"))
        assertFalse(url.contains("client_secret"))
        assertTrue(client.isPendingFor(GitHubOAuthOrigin.WELCOME))
        assertFalse(client.isPendingFor(GitHubOAuthOrigin.LOGIN))
    }

    @Test
    fun `buildAuthorizeUrl devuelve null si falta clientId`() {
        val client = GitHubOAuthClient(clientId = "   ")

        assertNull(client.buildAuthorizeUrl(GitHubOAuthOrigin.LOGIN))
    }

    @Test
    fun `parseCallback valido devuelve Success y limpia estado pendiente`() {
        val client = GitHubOAuthClient(
            clientId = "Ov23liTestClientId",
            stateGenerator = { "estado-1" },
        )
        client.buildAuthorizeUrl(GitHubOAuthOrigin.LOGIN)

        val first = client.parseCallback("tuki://oauth/github?code=abc123&state=estado-1")
        val second = client.parseCallback("tuki://oauth/github?code=abc123&state=estado-1")

        assertEquals(
            GitHubAuthResult.Success(code = "abc123", redirectUri = GitHubOAuthClient.REDIRECT_URI),
            first,
        )
        assertEquals(GitHubAuthResult.InvalidCode, second)
        assertFalse(client.isPendingFor(GitHubOAuthOrigin.LOGIN))
    }

    @Test
    fun `parseCallback con access_denied devuelve Cancelled`() {
        val client = GitHubOAuthClient(
            clientId = "Ov23liTestClientId",
            stateGenerator = { "estado-1" },
        )
        client.buildAuthorizeUrl(GitHubOAuthOrigin.WELCOME)

        val result = client.parseCallback("tuki://oauth/github?error=access_denied&state=estado-1")

        assertEquals(GitHubAuthResult.Cancelled, result)
    }

    @Test
    fun `parseCallback rechaza state distinto, code vacio o URI ajena`() {
        val client = GitHubOAuthClient(
            clientId = "Ov23liTestClientId",
            stateGenerator = { "estado-esperado" },
        )

        client.buildAuthorizeUrl(GitHubOAuthOrigin.WELCOME)
        assertEquals(
            GitHubAuthResult.InvalidCode,
            client.parseCallback("tuki://oauth/github?code=abc&state=otro"),
        )

        client.buildAuthorizeUrl(GitHubOAuthOrigin.WELCOME)
        assertEquals(
            GitHubAuthResult.InvalidCode,
            client.parseCallback("tuki://oauth/github?code=&state=estado-esperado"),
        )

        client.buildAuthorizeUrl(GitHubOAuthOrigin.WELCOME)
        assertEquals(
            GitHubAuthResult.InvalidCode,
            client.parseCallback("https://evil.example/github?code=abc&state=estado-esperado"),
        )
    }
}
