# Threat model

Reference: OWASP MASVS control groups (STORAGE, CRYPTO, AUTH, NETWORK, PLATFORM, CODE, PRIVACY). This is an internal
design document, not a certification or an independent assessment.

## Assets

Financial records, documents and photographs, health-related inventory, schedule and locations, the device database
key, file keys, recovery codes and backup files.

## Trust boundaries

1. Application process ↔ device storage
2. Application ↔ platform key storage
3. Application ↔ files chosen by the user (attachments, backups)
4. Application ↔ operating system surfaces (notifications, app switcher, logs)
5. Repository ↔ third-party dependencies and CI

## Threats

Status: **V** verified by tests on the JVM or where stated, **C** implemented but not tested, **P** planned.

| Threat | Mitigation | Status | Residual risk |
|---|---|---|---|
| Lost or stolen device, storage read directly | Encrypted database and files | V (JVM, Android emulator) | A device seized while unlocked |
| | Database key protected by Android Keystore, or in Keychain only while unlocked and on this device only | V (Android emulator), C (iOS) | Compromised operating system |
| Encryption silently missing | Both drivers refuse to open without SQLCipher | C | None known once verified |
| Database key lost | Never replaced while a database exists; restore from backup | V | Data since the last backup |
| Unauthorized person using an unlocked device | Application lock, biometrics, timeout | P | — |
| Backup file exposed | 130-bit recovery code, AES-256-GCM | V | Code stored next to the file; size and record count visible |
| Modified or malicious backup | Authentication, bounded sizes, full validation, one transaction | V | — |
| Malformed attachment | Type recognized from content, size limit | V | Parser flaws in the platform's viewer |
| Manipulated or swapped files | Authenticated encryption bound to the file name | V | — |
| Sensitive data in logs | Keys and codes print as "redacted"; no logging of data | V for keys and codes | Platform crash reports: to be reviewed |
| Sensitive notifications | Hidden previews by default | P | — |
| Screenshots and app switcher | Protected previews | P | Photographs of the screen |
| Database corruption | Transactions, write-ahead log, backup | V | Hardware failure without a backup |
| Unauthorized communication | No network code; the Android release package requests no network permission | V (Android package) | — |
| Supply chain | Pinned versions, wrapper checksum, pinned CI actions, few dependencies | Partly | No dependency verification file or vulnerability scan yet |
| Data copied by platform backups | Android backup and device transfer disabled; key and attachments also in the excluded directory | C | Vendor tools that ignore the setting |
| Secrets in the public repository | Ignore rules, secret scan in CI, prompt scan | V (prompts and history) | New secret formats |

## Deleted data

Removing an attachment deletes its file and the only copy of its key. Flash storage may keep old blocks, but they are
unreadable without the key. Older backups still contain the data until the user deletes them.
