package com.example.stresssense.core.di

import com.example.stresssense.data.repository.AdviceRepositoryImpl
import com.example.stresssense.data.repository.ChatRepositoryImpl
import com.example.stresssense.data.repository.PhenotypingRepositoryImpl
import com.example.stresssense.data.repository.StressRepositoryImpl
import com.example.stresssense.domain.repository.AdviceRepository
import com.example.stresssense.domain.repository.ChatRepository
import com.example.stresssense.domain.repository.PhenotypingRepository
import com.example.stresssense.domain.repository.StressRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPhenotypingRepository(
        impl: PhenotypingRepositoryImpl
    ): PhenotypingRepository

    @Binds
    @Singleton
    abstract fun bindStressRepository(
        impl: StressRepositoryImpl
    ): StressRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindAdviceRepository(
        impl: AdviceRepositoryImpl
    ): AdviceRepository
}
