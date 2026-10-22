package my.mildotdev.pesan.di

import my.mildotdev.pesan.OnboardRepository
import my.mildotdev.pesan.sign_up.SignUpViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes
import org.koin.dsl.module
import org.koin.plugin.module.dsl.*
import org.koin.plugin.module.dsl.single

expect fun platformModule() : Module

val dataModule = module {
    single<OnboardRepository>()
    viewModel<SignUpViewModel>()
}

val appModule = module {
    includes(dataModule, platformModule())
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        includes(config)
        modules(appModule)
    }
}