package com.snacks.di

import com.snacks.data.local.LocalStorage
import com.snacks.data.repository.ExerciseRepositoryImpl
import com.snacks.data.repository.SnackRepositoryImpl
import com.snacks.domain.repository.ExerciseRepository
import com.snacks.domain.repository.SnackRepository
import com.snacks.domain.usecase.*
import com.snacks.presentation.viewmodel.ExerciseViewModel
import com.snacks.presentation.viewmodel.SnackViewModel
import com.snacks.util.SystemNotifier
import com.snacks.util.TrayManager
import org.koin.dsl.module

val appModule = module {
    single { LocalStorage() }
    single<SnackRepository> { SnackRepositoryImpl(get()) }
    single<ExerciseRepository> { ExerciseRepositoryImpl(get()) }
    single { SystemNotifier() }
    single { TrayManager() }

    factory { GetNextPlannedSnackUseCase() }
    factory { GetNextRandomSnackUseCase() }
    factory { TrackConsumptionUseCase(get()) }

    factory { GetNextPlannedExerciseUseCase() }
    factory { GetNextRandomExerciseUseCase() }
    factory { TrackExerciseUseCase(get()) }

    single { SnackViewModel(get(), get(), get(), get()) }
    single { ExerciseViewModel(get(), get(), get(), get()) }
}
