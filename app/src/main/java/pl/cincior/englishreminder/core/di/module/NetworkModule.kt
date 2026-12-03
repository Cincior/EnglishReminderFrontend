package pl.cincior.englishreminder.core.di.module

import com.apollographql.apollo.ApolloClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.cincior.englishreminder.core.data.network.ApolloClientFactory
import pl.cincior.englishreminder.core.di.qualifier.IdentityApolloClient
import pl.cincior.englishreminder.core.di.qualifier.IdentityAuthorizedApolloClient
import pl.cincior.englishreminder.core.di.qualifier.WordApolloClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    const val IP_ADDRESS_EMULATOR = "10.0.2.2";
    const val IP_ADDRESS_EXTERNAL_DEVICE = "192.168.24.102";

    @IdentityApolloClient
    @Provides
    @Singleton
    fun provideApolloIdentityClient(
        apolloClientFactory: ApolloClientFactory
    ) : ApolloClient {
        return apolloClientFactory.createPublicApolloClient("http://${IP_ADDRESS_EXTERNAL_DEVICE}:8080/graphql/IdentityService")
    }

    @IdentityAuthorizedApolloClient
    @Provides
    @Singleton
    fun provideAuthorizedApolloIdentityClient(
        apolloClientFactory: ApolloClientFactory
    ) : ApolloClient {
        return apolloClientFactory.createAuthorizedApolloClient("http://${IP_ADDRESS_EXTERNAL_DEVICE}:8080/graphql/IdentityService")
    }

    @WordApolloClient
    @Provides
    @Singleton
    fun provideApolloWordClient(
        apolloClientFactory: ApolloClientFactory
    ): ApolloClient {
        return apolloClientFactory.createAuthorizedApolloClient("http://${IP_ADDRESS_EXTERNAL_DEVICE}:8080/graphql/wordService")
    }
}