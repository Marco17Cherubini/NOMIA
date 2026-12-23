package nomia.security

import dev.whyoleg.cryptography.random.CryptographyRandom

/** A 256-bit symmetric key. Its text form never contains key material, so it cannot leak through logging. */
class SecretKey(bytes: ByteArray) {
    private val material = bytes.copyOf()

    init {
        require(bytes.size == SIZE_IN_BYTES) { "Key must be $SIZE_IN_BYTES bytes long" }
    }

    /** A copy of the key material, for storage or for handing the key to a cipher. */
    fun toByteArray(): ByteArray = material.copyOf()

    override fun toString(): String = "SecretKey(redacted)"

    companion object {
        const val SIZE_IN_BYTES = 32

        fun random(): SecretKey = SecretKey(CryptographyRandom.nextBytes(SIZE_IN_BYTES))
    }
}
