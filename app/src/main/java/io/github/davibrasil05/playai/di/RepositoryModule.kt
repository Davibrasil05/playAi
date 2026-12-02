package io.github.davibrasil05.playai.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.davibrasil05.playai.data.repository.DefaultGameRepository
import io.github.davibrasil05.playai.data.repository.DefaultLibraryRepository
import io.github.davibrasil05.playai.data.repository.GameRepository
import io.github.davibrasil05.playai.data.repository.LibraryRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: DefaultGameRepository): GameRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(impl: DefaultLibraryRepository): LibraryRepository
}
