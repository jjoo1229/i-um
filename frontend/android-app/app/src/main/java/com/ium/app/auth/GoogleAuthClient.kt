package com.ium.app.auth

import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ium.app.R

class GoogleAuthClient(private val activity: ComponentActivity) {
    private val credentialManager = CredentialManager.create(activity)

    suspend fun signIn(): GoogleAuthCredential {
        val oauthClientId = activity.getString(R.string.google_oauth_client_id)
        require(oauthClientId.isNotBlank() && !oauthClientId.startsWith("REPLACE_WITH_")) {
            "GOOGLE_OAUTH_CLIENT_ID must be set in frontend/android-app/local.properties."
        }

        val googleSignInOption = GetSignInWithGoogleOption.Builder(oauthClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleSignInOption)
            .build()

        val result = try {
            credentialManager.getCredential(activity, request)
        } catch (error: NoCredentialException) {
            throw IllegalStateException("기기에서 사용할 수 있는 Google 계정을 찾지 못했습니다. Google 계정을 추가한 뒤 다시 시도해 주세요.", error)
        }
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            return GoogleAuthCredential(
                idToken = googleCredential.idToken,
                email = googleCredential.id,
                displayName = googleCredential.displayName,
            )
        }

        throw IllegalStateException("Unsupported Google credential type: ${credential.type}")
    }
}

data class GoogleAuthCredential(
    val idToken: String,
    val email: String,
    val displayName: String?,
)


