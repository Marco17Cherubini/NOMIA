package nomia.security

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class DatabaseKeyStoreTest {
    private class FakeStore(var key: SecretKey? = null) : DatabaseKeyStore {
        override fun load() = key

        override fun save(key: SecretKey) {
            this.key = key
        }
    }

    @Test
    fun keyIsCreatedOnceForANewInstallation() {
        val store = FakeStore()
        val created = store.keyForDatabase(databaseExists = false)

        assertSame(created, store.keyForDatabase(databaseExists = true))
        assertSame(created, store.keyForDatabase(databaseExists = false))
    }

    @Test
    fun missingKeyOfAnExistingDatabaseIsNeverReplaced() {
        val store = FakeStore()

        assertFailsWith<DatabaseKeyUnavailableException> { store.keyForDatabase(databaseExists = true) }
        assertNull(store.key)
    }
}
