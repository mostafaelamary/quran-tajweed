package com.mostafaelamary.qurantajweed.di

import android.content.Context
import androidx.room.Room
import com.mostafaelamary.qurantajweed.data.local.QuranDao
import com.mostafaelamary.qurantajweed.data.local.QuranDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QuranDatabase =
        Room.databaseBuilder(context, QuranDatabase::class.java, QuranDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideQuranDao(database: QuranDatabase): QuranDao = database.quranDao()
}
