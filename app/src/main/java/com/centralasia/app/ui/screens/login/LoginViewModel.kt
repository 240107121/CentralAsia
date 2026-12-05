package com.centralasia.app.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val nickname: String = "",
    val agreed: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

/**
 * Phase-1 login: the user picks a nickname, which is stored in DataStore.
 * WeChat / phone login will replace this once a backend exists.
 */
class LoginViewModel(private val preferencesRepository: UserPreferencesRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onNicknameChange(value: String) = _state.update { it.copy(nickname = value.take(MAX_LENGTH), error = null) }

    fun onAgreeChange(value: Boolean) = _state.update { it.copy(agreed = value, error = null) }

    fun login() {
        val s = _state.value
        val error = when {
            s.nickname.isBlank() -> "Please enter a nickname"
            !s.agreed -> "Please read and accept the Terms of Service and Privacy Policy"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            preferencesRepository.login(s.nickname)
            _state.update { it.copy(loggedIn = true) }
        }
    }

    companion object {
        const val MAX_LENGTH = 20
    }
}
