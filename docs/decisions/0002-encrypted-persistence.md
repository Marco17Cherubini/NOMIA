# ADR 0002 — SQLDelight with SQLCipher instead of Room

**Context.** All data must be encrypted at rest on both platforms, without a plaintext fallback. The initial proposal
was Room KMP with SQLCipher, subject to validation.

**Problem.** Find a maintained persistence layer whose encrypted configuration works on Android and iOS.

**Alternatives**

| Option | For | Against |
|---|---|---|
| Room KMP + SQLCipher | Official Android library, familiar API; SQLCipher for Android provides a driver for it | No maintained encrypted driver for iOS: the bundled and the system SQLite do not encrypt, so the most critical path on iOS would need a self-written driver |
| Room KMP + encrypted fields | No native build | Schema, indexes and metadata stay readable; queries and sorting break |
| **SQLDelight + SQLCipher** | The native driver has an encryption setting, the Android driver accepts SQLCipher's open helper; SQL is checked at compile time and migrations are verified in the build | Queries are written in SQL; the iOS application must link SQLCipher |

**Decision.** SQLDelight 2.4.1. The random 256-bit key is passed as a raw key, so no password derivation is involved.

- iOS: `NativeSqliteDriver` with SQLCipher linked into the application.
- Android: `AndroidSqliteDriver` with `net.zetetic:sqlcipher-android`.
- JVM tests: SQLite3 Multiple Ciphers in SQLCipher 4 mode.

**Security.** The system SQLite on iOS ignores `PRAGMA key` without an error, so a linking mistake would store
plaintext. The iOS driver therefore asks every new connection for `cipher_version` and refuses to continue without
an answer. The Android driver does the same. It also overrides the default reaction to a corrupt database, which is
to delete the file: a wrong key looks like corruption.

**Verified.** On the JVM: reopening, rejection of wrong and missing keys, and no readable content in the database,
write-ahead log and attachment files. On an Android 11 emulator: the same for the database with the real SQLCipher
library, and reopening with a key protected by Android Keystore. The minified release build keeps working.

**Not verified.** SQLCipher and Keychain on iOS, where the sources only compile; Keystore in secure hardware; Android
devices other than the emulator.

**Trade-offs and findings.** `STRICT` tables are not used: with SQLDelight 2.4.1 they made `NOT NULL` columns nullable
in generated code. Typed queries and `CHECK` constraints cover the need.

**Consequences.** Each release adds a schema file under `shared/data/src/commonMain/sqldelight/databases`, and the
build verifies migrations against all of them.

**Reconsider when** device tests show a defect in the encrypted drivers, or Room gains a maintained encrypted driver
for iOS.
