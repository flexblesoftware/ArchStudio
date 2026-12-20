package com.archstudio.free.di

import android.content.Context
import androidx.room.Room
import com.archstudio.free.data.local.ArchStudioDatabase
import com.archstudio.free.data.local.dao.ProjectDao
import com.archstudio.free.data.repository.ProjectRepositoryImpl
import com.archstudio.free.domain.repository.ProjectRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ArchStudioDatabase =
        Room.databaseBuilder(
            context,
            ArchStudioDatabase::class.java,
            "archstudio.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    @Singleton
    fun provideProjectDao(database: ArchStudioDatabase): ProjectDao =
        database.projectDao()

    @Provides
    @Singleton
    fun provideProjectRepository(impl: ProjectRepositoryImpl): ProjectRepository = impl
}
