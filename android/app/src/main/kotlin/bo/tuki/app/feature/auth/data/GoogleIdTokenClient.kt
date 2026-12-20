package bo.tuki.app.feature.auth.data

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import bo.tuki.app.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.CancellationException

sealed interface GoogleCredentialResult {
    data class Success(val idToken: String) : GoogleCredentialResult

    data object Cancelled : GoogleCredentialResult

    data object Unavailable : GoogleCredentialResult

    data object InvalidToken : GoogleCredentialResult
}

// Envuelve Credential Manager para pedir un ID token de Google usando el Client ID web.
class GoogleIdTokenClient(private val serverClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID) {
    suspend fun requestIdToken(activityContext: Context): GoogleCredentialResult {
        if (serverClientId.isBlank()) {
            Log.w(TAG, "GOOGLE_WEB_CLIENT_ID está vacío; falta tuki.googleClientId.")
            return GoogleCredentialResult.Unavailable
        }

        val credentialManager = CredentialManager.create(activityContext)
        // GetSignInWithGoogleOption es para el botón explícito y evita bloqueos por cooldown.
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val result = try {
            credentialManager.getCredential(context = activityContext, request = request)
        } catch (_: GetCredentialCancellationException) {
            return GoogleCredentialResult.Cancelled
        } catch (error: NoCredentialException) {
            Log.w(TAG, "No hay credenciales de Google disponibles: ${error.errorMessage}", error)
            return GoogleCredentialResult.Unavailable
        } catch (error: GetCredentialException) {
            Log.w(TAG, "Error de Credential Manager (${error.type}): ${error.errorMessage}", error)
            return GoogleCredentialResult.Unavailable
        } catch (cancelled: CancellationException) {
            throw cancelled
        }

        val credential = result.credential
        return if (
            credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleCredentialResult.Success(googleCredential.idToken)
            } catch (error: GoogleIdTokenParsingException) {
                Log.w(TAG, "No se pudo leer el ID token de Google.", error)
                GoogleCredentialResult.InvalidToken
            }
        } else {
            Log.w(TAG, "Tipo de credencial inesperado: ${credential.type}")
            GoogleCredentialResult.InvalidToken
        }
    }

    private companion object {
        const val TAG = "GoogleIdTokenClient"
    }
}
