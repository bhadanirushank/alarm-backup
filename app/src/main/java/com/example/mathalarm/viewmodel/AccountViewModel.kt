package com.example.mathalarm.viewmodel

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

data class UserProfile(
    val id: String,
    val displayName: String?,
    val profilePictureUri: String?
)

class AccountViewModel : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun signInWithGoogle(context: Context, webClientId: String = "442651399999-d0mp62js4794rfp76m8sskrgcj2d3pb2.apps.googleusercontent.com") {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val credentialManager = CredentialManager.create(context)
                
                // Generate a nonce
                val rawNonce = UUID.randomUUID().toString()
                val bytes = rawNonce.toByteArray()
                val md = MessageDigest.getInstance("SHA-256")
                val digest = md.digest(bytes)
                val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setNonce(hashedNonce)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )

                val credential = result.credential
                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    
                    _userProfile.value = UserProfile(
                        id = googleIdTokenCredential.id,
                        displayName = googleIdTokenCredential.displayName,
                        profilePictureUri = googleIdTokenCredential.profilePictureUri?.toString()
                    )
                } else {
                    _error.value = "Unexpected credential type."
                }
            } catch (e: GetCredentialException) {
                _error.value = e.message ?: "Sign in failed"
                Log.e("AccountViewModel", "Sign in failed", e)
            } catch (e: Exception) {
                _error.value = e.message ?: "An unexpected error occurred"
                Log.e("AccountViewModel", "Sign in failed", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signOut() {
        _userProfile.value = null
    }
}
