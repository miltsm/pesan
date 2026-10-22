package my.mildotdev.pesan

import kotlinx.io.bytestring.ByteString

interface Platform {
    val name: String
    val appVersion: String
    val type: device.v1.Platform
}

interface StoreManager {
    fun storeAccessToken(token: ByteString)
    fun getAccessToken(): String?
    fun deleteAccessToken()
}

expect fun getPlatform(): Platform