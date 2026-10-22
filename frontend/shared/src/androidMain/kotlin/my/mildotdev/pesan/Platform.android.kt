package my.mildotdev.pesan

import android.os.Build
import kotlinx.io.bytestring.ByteString

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"

    // TODO: get from BuildConfig
    override val appVersion: String
        get() = "0.0.1"

    override val type: device.v1.Platform
        get() = device.v1.Platform.android
}

class AndroidStoreManager: StoreManager {
    override fun storeAccessToken(token: ByteString) {
        TODO("Not yet implemented")
    }

    override fun getAccessToken(): String? {
        TODO("Not yet implemented")
    }

    override fun deleteAccessToken() {
        TODO("Not yet implemented")
    }
}

actual fun getPlatform(): Platform = AndroidPlatform()