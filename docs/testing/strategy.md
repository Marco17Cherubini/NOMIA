# Testing strategy

| Level | What it proves | Where | Runs on |
|---|---|---|---|
| Domain | Rules, calculations, validation | `commonTest` of each module | JVM; iOS simulator (macOS) |
| Integration | Real encrypted database, real files, restarts, backup and restore | `shared/data/src/jvmTest` | JVM |
| Migration | Every released schema migrates to the current one | SQLDelight verification task | JVM |
| Process tooling | Prompt archive and hook | `scripts/tests` | Python |
| Interface | Behaviour of the shared screens, including failures and large text | `shared/app/src/jvmTest` | JVM |
| Device | Real SQLCipher and Android Keystore | `androidApp/src/androidTest` | Android emulator or device |
| iOS device | Keychain and SQLCipher on iOS | Planned with the iOS application | Simulator, devices |

## Rules

- Synthetic data, explicit dates and currencies, a new temporary installation per test.
- The behaviour under test is never replaced by a fake. Integration tests open a real encrypted database; "restart"
  means opening it again from disk.
- A corrected defect gets a regression test. Failing tests are not removed or weakened.
- For security and consistency rules, break the implementation once and check that a test fails.

The JVM tests use SQLite3 Multiple Ciphers in SQLCipher 4 mode and the JDK's cryptography. They do not prove that
SQLCipher, Keystore or Keychain are integrated correctly; only the device tests do. CryptoKit is exercised by the
shared tests on the iOS simulator.
