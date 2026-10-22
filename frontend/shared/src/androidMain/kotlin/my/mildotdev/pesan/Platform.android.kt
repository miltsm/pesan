package my.mildotdev.pesan

import android.os.Build
import kotlinx.io.bytestring.ByteString

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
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