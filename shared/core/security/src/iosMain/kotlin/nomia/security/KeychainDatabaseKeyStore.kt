package nomia.security

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleWhenUnlockedThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.posix.memcpy

/**
 * Stores the database key in the Apple Keychain. The item is readable only while the device is unlocked, is never
 * synchronized to iCloud and does not migrate to another device.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class KeychainDatabaseKeyStore(private val service: String) : DatabaseKeyStore {
    override fun load(): SecretKey? =
        withItemQuery { query ->
            CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
            memScoped {
                val result = alloc<CFTypeRefVar>()
                when (val status = SecItemCopyMatching(query, result.ptr)) {
                    errSecSuccess -> SecretKey((CFBridgingRelease(result.value) as NSData).toByteArray())
                    errSecItemNotFound -> null
                    else -> throw DatabaseKeyUnavailableException("Keychain read failed with status $status")
                }
            }
        }

    override fun save(key: SecretKey) =
        withItemQuery { query ->
            CFDictionaryAddValue(query, kSecAttrAccessible, kSecAttrAccessibleWhenUnlockedThisDeviceOnly)
            query.addRetained(kSecValueData, key.toByteArray().toNSData())
            // Adding fails when an item exists, so a key in use can never be overwritten.
            val status = SecItemAdd(query, null)
            if (status != errSecSuccess) {
                throw DatabaseKeyUnavailableException("Keychain write failed with status $status")
            }
        }

    private inline fun <T> withItemQuery(block: (CFMutableDictionaryRef?) -> T): T {
        val query =
            CFDictionaryCreateMutable(null, 0, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr)
        try {
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            query.addRetained(kSecAttrService, service)
            query.addRetained(kSecAttrAccount, "database-key")
            return block(query)
        } finally {
            CFRelease(query)
        }
    }

    /** The dictionary retains the value itself, so the bridging reference is released immediately. */
    private fun CFMutableDictionaryRef?.addRetained(key: CFStringRef?, value: Any) {
        val reference: CFTypeRef? = CFBridgingRetain(value)
        CFDictionaryAddValue(this, key, reference)
        CFRelease(reference)
    }

    private fun ByteArray.toNSData(): NSData =
        usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }

    private fun NSData.toByteArray(): ByteArray {
        val bytes = ByteArray(length.toInt())
        if (bytes.isNotEmpty()) bytes.usePinned { memcpy(it.addressOf(0), this.bytes, length) }
        return bytes
    }
}
