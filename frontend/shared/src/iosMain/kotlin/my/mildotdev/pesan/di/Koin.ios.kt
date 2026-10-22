package my.mildotdev.pesan.di

import my.mildotdev.pesan.IOSStoreManager
import my.mildotdev.pesan.StoreManager
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

actual fun platformModule(): Module = module {
    single<IOSStoreManager>() bind StoreManager::class
}