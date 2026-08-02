package com.example.baseproject2025.core.session


import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton


// SessionManager.kt — no external scope module needed
@Singleton
class SessionManager @Inject constructor(tokenStorage: TokenStorage) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val authState: StateFlow<AuthState> = tokenStorage.observeAccessToken()
        .map { if (it != null) AuthState.Authenticated else AuthState.Unauthenticated }
        .stateIn(scope, SharingStarted.Eagerly, AuthState.Unknown)
}