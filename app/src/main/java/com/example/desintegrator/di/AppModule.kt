package com.example.desintegrator.di

import android.content.Context
import androidx.room.Room
import com.example.desintegrator.data.recognition.AndroidImageCompressor
import com.example.desintegrator.data.recognition.AndroidNetworkConnectivity
import com.example.desintegrator.data.recognition.AndroidReceiptImageReader
import com.example.desintegrator.data.recognition.KimiApiService
import com.example.desintegrator.BuildConfig
import com.example.desintegrator.data.recognition.ApiKeySource
import com.example.desintegrator.data.recognition.HttpClientFactory
import com.example.desintegrator.data.recognition.KimiReceiptRecognizer
import com.example.desintegrator.data.recognition.KimiRequestFactory
import com.example.desintegrator.data.recognition.LocalApiKeyProvider
import com.example.desintegrator.data.recognition.ReceiptResponseParser
import com.example.desintegrator.data.storage.AppDatabase
import com.example.desintegrator.data.storage.ListDao
import com.example.desintegrator.data.storage.RoomListRepository
import com.example.desintegrator.domain.port.EpochClock
import com.example.desintegrator.domain.port.ListRepository
import com.example.desintegrator.domain.port.ReceiptImageReader
import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.usecase.RecognizeReceipt
import com.example.desintegrator.domain.usecase.SaveList
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "desintegrator.db",
    ).build()

    @Provides
    fun provideListDao(database: AppDatabase): ListDao = database.listDao()

    @Provides
    @Singleton
    fun provideListRepository(dao: ListDao): ListRepository = RoomListRepository(dao)

    @Provides
    fun provideSaveList(repository: ListRepository): SaveList = SaveList(repository)

    @Provides
    fun provideEpochClock(): EpochClock = EpochClock(System::currentTimeMillis)

    @Provides
    fun provideReceiptImageReader(@ApplicationContext context: Context): ReceiptImageReader =
        AndroidReceiptImageReader(context)

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = HttpClientFactory().create()

    @Provides
    @Singleton
    fun provideKimiApiService(json: Json, client: OkHttpClient): KimiApiService = Retrofit.Builder()
        .baseUrl("https://api.kimi.com/coding/v1/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(KimiApiService::class.java)

    @Provides
    @Singleton
    fun provideReceiptRecognizer(
        @ApplicationContext context: Context,
        api: KimiApiService,
    ): ReceiptRecognizer = KimiReceiptRecognizer(
        api = api,
        requestFactory = KimiRequestFactory(model = "kimi-for-coding"),
        imageCompressor = AndroidImageCompressor(),
        parser = ReceiptResponseParser(),
        networkConnectivity = AndroidNetworkConnectivity(context),
        apiKey = ApiKeySource(
            buildConfigKey = BuildConfig.KIMI_API_KEY,
            fileKey = { LocalApiKeyProvider(context.filesDir).load() },
        ).resolve(),
    )

    @Provides
    fun provideRecognizeReceipt(recognizer: ReceiptRecognizer): RecognizeReceipt =
        RecognizeReceipt(recognizer)
}
