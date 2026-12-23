# Data inventory

What the current code stores. It must be updated together with the schema. It supports a later privacy assessment and
does not claim GDPR compliance.

| Data | Purpose | Location | Removal |
|---|---|---|---|
| Module names and order | Workspace | Encrypted database | Deleted with the module |
| Receipts: date, products, prices | Inventory and spending | Encrypted database | Deleted with the receipt |
| Stock batches and expiry dates | Inventory | Encrypted database | Kept after the receipt is deleted; removal function planned |
| Document names | Archive | Encrypted database | Deleted with the document |
| Attachments (PDF, JPEG, PNG) | Archive | Encrypted files, one key each | File and key deleted immediately |
| Database key | Encryption | Platform key storage | Removed with the application's data (iOS: to be verified) |
| Backups | Recovery | Where the user saves them | By the user |

- **Recovery code:** shown to the user, never stored.
- **Retention:** until the user deletes the data. No automatic expiry.
- **Platform permissions:** none requested yet, including network access. Camera, notifications and biometrics will be requested when used.
- **External services, analytics, advertising and crash-reporting SDKs:** none.
