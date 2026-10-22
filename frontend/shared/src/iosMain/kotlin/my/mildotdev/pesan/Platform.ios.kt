package my.mildotdev.pesan

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.CValues
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.refTo
import kotlinx.cinterop.value
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.toByteString
import kotlinx.io.bytestring.toNSData
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFStringCreateWithCString
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFStringEncodingUTF8
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Foundation.getBytes
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleWhenUnlockedThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion

    // TODO: get from plist
    override val appVersion: String
        get() = "0.0.1"

    override val type: device.v1.Platform
        get() = device.v1.Platform.ios
}

class IOSStoreManager: StoreManager {
    private val serviceName = NSBundle.mainBundle.bundleIdentifier ?: error("Bundle identifier is missing")
    private val accountName = "access_token"

    @OptIn(ExperimentalForeignApi::class)
    override fun storeAccessToken(token: ByteString) {
        deleteAccessToken()

        memScoped {
            val valueData: NSData = token.toNSData()

            val query = CFDictionaryCreateMutable(null, 0, null, null)
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionaryAddValue(query, kSecAttrService, serviceName.toCFString())
            CFDictionaryAddValue(query, kSecAttrAccount, accountName.toCFString())
            CFDictionaryAddValue(query, kSecValueData, valueData as CValues<*>)
            CFDictionaryAddValue(query, kSecAttrAccessible, kSecAttrAccessibleWhenUnlockedThisDeviceOnly)

            val status = SecItemAdd(query, null)

            if (status != errSecSuccess) {
                println("Keychain store failed: $status")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun getAccessToken(): String? {
        memScoped {
            val query = CFDictionaryCreateMutable(null, 0, null, null)
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionaryAddValue(query, kSecAttrService, serviceName.toCFString())
            CFDictionaryAddValue(query, kSecAttrAccount, accountName.toCFString())
            CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
            CFDictionaryAddValue(query, kSecMatchLimit, kSecMatchLimitOne)

            val result = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query, result.ptr)

            if (status == errSecSuccess) {
                val data = result.value as? NSData
                return data?.toByteString()?.decodeToString()
            }

            if (status != errSecItemNotFound) {
                println("Keychain read failed: $status")
            }

            return null
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun deleteAccessToken() {
        memScoped {
            val query = CFDictionaryCreateMutable(null, 0, null, null)
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionaryAddValue(query, kSecAttrService, serviceName.toCFString())
            CFDictionaryAddValue(query, kSecAttrAccount, accountName.toCFString())

            SecItemDelete(query)
        }
    }
}

// NOTE: helpers
@OptIn(ExperimentalForeignApi::class)
private fun String.toCFString(): CFStringRef? =
    CFStringCreateWithCString(null, this, kCFStringEncodingUTF8)

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData =
    NSData.create(bytes = this.refTo(0) as COpaquePointer?, length = this.size.toULong())

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val length = this.length.toInt()
    val bytes = ByteArray(length)
    this.getBytes(buffer = bytes.refTo(0) as COpaquePointer?, length.toULong())
    return bytes
}

actual fun getPlatform(): Platform = IOSPlatform()