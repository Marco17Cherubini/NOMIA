# Progress

The only place that records status and evidence. Last updated: 2026-12-23.

**Phase 2, technical feasibility, is in progress.** Phases 0 and 1 are complete except for CI, which has never run.

Statuses: **PLANNED** · **IN PROGRESS** · **IMPLEMENTED — UNVERIFIED** (code exists, evidence missing) · **BLOCKED** ·
**VERIFIED** (the stated check was run and passed on the stated platform) · **DEFERRED**.

## Evidence matrix

Requirements not listed are PLANNED. "JVM" uses SQLCipher-compatible encryption, not SQLCipher itself.

| Requirement | Expected behavior | Verification method | Platform | Result | Status |
|---|---|---|---|---|---|
| W01.1 | Workspace opens with a grid of module cards | `WorkspaceScreenTest`; application started | JVM, Android emulator | Passed | IN PROGRESS: cards do not open modules yet |
| W01.2, W01.3 | Five modules; protected ones cannot be deleted | `WorkspaceTest`, `WorkspacePersistenceTest`, `WorkspaceScreenTest` | JVM | Passed | VERIFIED |
| W01.4 | Health is deleted, stays deleted after restart, returns with the plus button | Same suites; on the emulator, a script deleted the module in the release build and force-stopped the application | JVM; Android emulator without the re-creation step | Passed | VERIFIED |
| W01.5 | Never more than ten modules, also concurrently and on restore | `WorkspacePersistenceTest`, `BackupRestoreTest` | JVM | Passed | VERIFIED |
| W01.6 | Menu with rename and confirmed deletion | `WorkspaceScreenTest` | JVM | Passed | IN PROGRESS: "edit" and deletion of module data are missing |
| X01.1, X01.2 | A module cannot reach another module's data | Forbidden dependency added: build failed | Build | Passed | VERIFIED |
| X01.3 | A purchase counts once through correction, consumption and deletion | `GrocerySpendingTest` | JVM | Passed | VERIFIED (domain and storage) |
| F01.2 | Independent batches, no negative stock | `BatchTest`, `GrocerySpendingTest` | JVM | Passed | VERIFIED (domain and storage) |
| D01.2 | Attachments kept as encrypted files | `DocumentStorageTest` | JVM | Passed | IN PROGRESS: no archive screens or search |
| P01.9 | Exact money, no mixed currencies | `MoneyTest`, `GrocerySpendingTest` | JVM | Passed | VERIFIED (domain and storage) |
| N02 | Encrypted database, wrong key rejected, nothing readable | `EncryptedDatabaseTest` | JVM | Passed | VERIFIED |
| N02 | The same with the real SQLCipher library | `EncryptedStorageTest` | Android 11 emulator | 3 of 3 passed | VERIFIED |
| N02, N03 | The same with SQLCipher and Keychain | — | iOS | Not run | IMPLEMENTED — UNVERIFIED |
| N03 | Database key protected by Android Keystore | `EncryptedStorageTest` | Android 11 emulator (software Keystore) | Passed | IN PROGRESS: not tested with secure hardware |
| N04 | Files encrypted; deletion removes file and key | `EncryptedFileStoreTest`, `DocumentStorageTest` | JVM | Passed | VERIFIED |
| N05, N06 | Restore with other device keys; damaged backups change nothing | `BackupContainerTest`, `BackupRestoreTest` | JVM | Passed | VERIFIED |
| N08 | No network permission in the application | Release package inspected | Android | Passed | IN PROGRESS: other surfaces planned |
| N09, N10 | Labels, touch targets, large text, light and dark themes | `WorkspaceScreenTest`; rendered screens reviewed | JVM | Passed | IN PROGRESS: no screen reader test |
| N12 | Android application from shared code | Debug and release built; release started | Android emulator | Passed | VERIFIED |
| N12 | iOS application from shared code | All shared modules compiled for iOS | Linux | Compiles; not linked, not run | BLOCKED: needs macOS |
| E01, E02 | Marked prompts detected and archived once | `scripts/tests`; marked and unmarked prompt in new sessions | Python, Claude Code | Passed | VERIFIED |
| E03 | CI with least privilege | — | GitHub Actions | Never executed | IMPLEMENTED — UNVERIFIED |

### Acceptance scenarios

A01–A04, A13 and A14 pass at the levels above. A15 is supported by the missing network permission but was not run as a
scenario. A05–A12 are PLANNED.

### Other checks

- Seven deliberate defects (for example plaintext files, missing final-record check, no module limit, missing write
  lock) were each detected by a test or by the build.
- Formatting, Android lint, database migration verification and a secret scan with gitleaks pass.

## Known limitations

- There is no iOS application project. SQLCipher must be linked there; the driver refuses to start without it.
- The Android emulator ran Android 11 without hardware acceleration. No physical device was used, and performance (N11)
  was not measured.
- Modules have no screens; documents, purchases and backups work only through code.
- An open dialog and its text are lost when Android recreates the screen, for example on rotation.
- The Keystore key does not require an unlocked device, and there is no application lock (N07) yet.
- Interface texts exist only in English.
- No dependency verification file and no vulnerability scan of dependencies.

## Blockers

| Blocker | Consequence | Needed |
|---|---|---|
| No macOS machine in the development environment | iOS linking, Keychain and simulator tests | A Mac, or CI on macOS after the first push |

## Next action

1. Run CI once. Its macOS job is the first chance to execute the shared tests on an iOS simulator.
2. Create the iOS application with SQLCipher linked, and repeat the encrypted storage tests there. This closes phase 2.
3. Continue with phase 3: application lock, backup flow with files, and Keystore hardening.
