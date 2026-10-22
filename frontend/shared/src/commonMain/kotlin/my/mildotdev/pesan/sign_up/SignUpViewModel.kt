package my.mildotdev.pesan.sign_up

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.mildotdev.pesan.OnboardRepository

enum class OnboardState {
    idle, loading, success, failed, password_mismatched
}
data class OnboardPayload(val name: String = "", val username: String = "", val password: String = "")

class SignUpViewModel(
    private val repository: OnboardRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(OnboardState.idle)
    val uiState: StateFlow<OnboardState>
        get() = _uiState.asStateFlow()

    private val _onboardPayload = MutableStateFlow(OnboardPayload())
    val onboardPayload: StateFlow<OnboardPayload>
        get() = _onboardPayload.asStateFlow()

    fun updateName(name: String) = _onboardPayload.update { it.copy(name = name) }
    fun updateUsername(username: String) = _onboardPayload.update { it.copy(username = username) }

    fun updatePassword(password: String) = _onboardPayload.update { it.copy(password = password) }

    fun signUp(passwordDoubleTake: String) = viewModelScope.launch {
        if (_uiState.value != OnboardState.loading) {
            _uiState.value = OnboardState.loading

            if (passwordDoubleTake != _onboardPayload.value.password) {
                _uiState.value = OnboardState.password_mismatched
                return@launch
            }

            try {
                repository.createViaPassword(
                    _onboardPayload.value.username,
                    _onboardPayload.value.password
                )
                _uiState.value = OnboardState.success
            } catch (e: Exception) {
                // NOTE: failed, handle and show appropriate message
                _uiState.value = OnboardState.failed
            }
        }
    }
}