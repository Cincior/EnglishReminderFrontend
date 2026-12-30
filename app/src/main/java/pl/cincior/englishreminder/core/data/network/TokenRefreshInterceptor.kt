package pl.cincior.englishreminder.core.data.network

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import pl.cincior.englishreminder.core.di.qualifier.IdentityApolloClient
import pl.cincior.englishreminder.core.domain.repository.TokenStorage
import pl.cincior.englishreminder.identity.graphql.RefreshMutation
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRefreshInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage,
    @param:IdentityApolloClient private val identityApolloClient: ApolloClient
) : Interceptor {

    private val lock = Any()

    private sealed interface RefreshResult {
        data class Success(val accessToken: String, val refreshToken: String) : RefreshResult
        data object InvalidToken : RefreshResult
        data object NetworkOrServerError : RefreshResult
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val response = chain.proceed(originalRequest)

        if (response.code == 401) {
            synchronized(lock) {
                val currentToken = runBlocking { tokenStorage.getAuthToken().firstOrNull() }
                val requestToken = originalRequest.header("Authorization")?.removePrefix("Bearer ")

                if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                    response.close()
                    val newRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                    return chain.proceed(newRequest)
                }

                val refreshToken = runBlocking { tokenStorage.getRefreshToken().firstOrNull() }
                if (refreshToken.isNullOrBlank()) {
                    runBlocking {
                        tokenStorage.clearAuthToken()
                        tokenStorage.clearRefreshToken()
                        tokenStorage.clearRememberMe()
                    }
                    return response
                }

                when (val result = performTokenRefresh(refreshToken)) {
                    is RefreshResult.Success -> {
                        runBlocking {
                            tokenStorage.saveAuthToken(result.accessToken)
                            tokenStorage.saveRefreshToken(result.refreshToken)
                        }

                        response.close()
                        val newRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer ${result.accessToken}")
                            .build()
                        return chain.proceed(newRequest)
                    }

                    is RefreshResult.InvalidToken -> {
                        runBlocking {
                            tokenStorage.clearAuthToken()
                            tokenStorage.clearRefreshToken()
                            tokenStorage.clearRememberMe()
                        }
                    }

                    is RefreshResult.NetworkOrServerError -> {
                        // we do not clear tokens
                    }
                }
            }
        }

        return response
    }

    private fun performTokenRefresh(refreshToken: String): RefreshResult {
        return try {
            val response = runBlocking {
                identityApolloClient.mutation(RefreshMutation(refreshToken = refreshToken)).execute()
            }

            response.exception?.let { exception ->
                return when (exception) {
                    is ApolloNetworkException -> RefreshResult.NetworkOrServerError
                    is ApolloHttpException -> {
                        if (exception.statusCode >= 500) {
                            RefreshResult.NetworkOrServerError
                        } else {
                            RefreshResult.InvalidToken
                        }
                    }
                    else -> RefreshResult.NetworkOrServerError
                }
            }

            if (response.hasErrors()) {
                val errorCode = response.errorCode()
                return if (errorCode == "INTERNAL_SERVER_ERROR") {
                    RefreshResult.NetworkOrServerError
                } else {
                    RefreshResult.InvalidToken
                }
            }

            val refreshData = response.data?.refresh
            if (refreshData != null && refreshData.token.isNotBlank() && refreshData.refreshToken.isNotBlank()) {
                RefreshResult.Success(refreshData.token, refreshData.refreshToken)
            } else {
                RefreshResult.InvalidToken
            }
        } catch (_: ApolloNetworkException) {
            RefreshResult.NetworkOrServerError
        } catch (_: IOException) {
            RefreshResult.NetworkOrServerError
        } catch (e: ApolloHttpException) {
            if (e.statusCode >= 500) {
                RefreshResult.NetworkOrServerError
            } else {
                RefreshResult.InvalidToken
            }
        } catch (_: Exception) {
            RefreshResult.NetworkOrServerError
        }
    }
}

