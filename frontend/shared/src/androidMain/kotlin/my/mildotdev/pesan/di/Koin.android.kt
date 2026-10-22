package my.mildotdev.pesan.di

import my.mildotdev.pesan.AndroidStoreManager
import my.mildotdev.pesan.StoreManager
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

actual fun platformModule() : Module = module {
    single<AndroidStoreManager>() bind StoreManager::class
}