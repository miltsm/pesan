package my.mildotdev.pesan

import kotlinx.io.bytestring.ByteString

interface Platform {
    val name: String
}

interface StoreManager {
    fun storeAccessToken(token: ByteString)
    fun getAccessToken(): String?
    fun deleteAccessToken()
}

expect fun getPlatform(): Platform