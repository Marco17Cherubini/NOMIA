# Architecture decisions

| ADR | Decision | Status |
|---|---|---|
| [0001](0001-kotlin-multiplatform-modules.md) | Kotlin Multiplatform with few, ownership-based modules | Accepted |
| [0002](0002-encrypted-persistence.md) | SQLDelight with SQLCipher instead of Room | Accepted; verified on an Android emulator, iOS pending |
| [0003](0003-encrypted-backup.md) | Generated recovery code and authenticated record container | Accepted |
| [0004](0004-cross-module-reads.md) | Read interfaces owned by the consumer, computed on read | Accepted |

A decision is recorded when changing it later would be expensive. Superseded records stay, with a link to their
replacement.
