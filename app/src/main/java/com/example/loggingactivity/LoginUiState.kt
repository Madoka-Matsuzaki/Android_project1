package com.example.loggingactivity

data class LoginUiState(
    val userName: String = "",
    val password: String = "",
    val isError: Boolean = false,
    val isLoggedIn: Boolean = false
)
