package com.finpulse.core.data.repository

import com.finpulse.core.datastore.SecureTokenStore
import com.finpulse.core.datastore.SettingsStore
import com.finpulse.core.network.SyncApiService
import com.finpulse.core.network.dto.AuthResponse
import com.finpulse.core.network.dto.LoginRequest
import com.finpulse.core.network.dto.RegisterRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: SyncApiService,
    private val tokenStore: SecureTokenStore,
    private val settingsStore: SettingsStore,
) : AuthRepository {

    override val userEmail: Flow<String?> = settingsStore.settings.map { it.userEmail }

    override suspend fun login(email: String, password: String): AuthResult =
        authenticate { api.login(LoginRequest(email.trim(), password)) }

    override suspend fun register(email: String, password: String): AuthResult =
        authenticate { api.register(RegisterRequest(email.trim(), password)) }

    private suspend fun authenticate(call: suspend () -> AuthResponse): AuthResult {
        return try {
            val response = call()
            tokenStore.saveToken(response.token)
            settingsStore.setUserEmail(response.email)
            AuthResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val message = when (e.code()) {
                401, 403 -> "Неверный email или пароль"
                409 -> "Пользователь с таким email уже зарегистрирован"
                else -> "Сервер вернул ошибку ${e.code()}"
            }
            AuthResult.Error(message)
        } catch (_: Exception) {
            AuthResult.Error("Нет связи с сервером. Проверьте подключение к интернету")
        }
    }

    override suspend fun logout() {
        tokenStore.clear()
        settingsStore.setUserEmail(null)
    }

    override suspend fun isLoggedIn(): Boolean = tokenStore.getToken() != null
}
