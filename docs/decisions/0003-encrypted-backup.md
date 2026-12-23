# ADR 0003 — Generated recovery code and authenticated record container

**Context.** Device keys cannot leave the device, yet a user must be able to restore everything on another phone. A
backup file will be stored in places NOMIA does not control.

**Problem.** Choose the credential, the file format and the restore procedure.

**Credential alternatives**

| Option | For | Against |
|---|---|---|
| User-chosen password with key stretching | Can be remembered | People choose weak passwords; an attacker can guess offline without limit; equal-looking Unicode text can differ between keyboards |
| **Generated 130-bit code** | Guessing is infeasible; short ASCII form; a checksum catches typing mistakes | Must be written down |
| Device or cloud account key | Nothing to keep | Needs an online service; excluded by the local-first rule |

**Content alternatives.** Copying the database file is simple but binds backups to SQLCipher settings and the schema of
one version. A separate, versioned representation can be validated with the domain rules before use.

**Decision**

- Recovery code: 26 random Crockford Base32 characters plus two check characters, shown as seven groups of four.
- Key: HKDF-SHA-256 of the code with a random salt per backup. Key stretching is unnecessary at this entropy.
- Container: header, then records sealed with AES-256-GCM. Each record authenticates the header, its position and
  whether it is the last one.
- Cryptography comes from the platform (CryptoKit, JCA) through cryptography-kotlin 0.6.0.
- Content: versioned JSON validated by domain constructors, followed by the attachments.
- Restore: authenticate and validate everything, write attachments to new files, then replace all rows in one
  transaction.

**Security.** Modification, truncation, reordering, appending and mixing of backups are detected. Record sizes are
bounded, identifiers are parsed as UUIDs and never used as paths from the file. Attachment types are recognized from
content. The number of records and the file size remain visible to anyone who has the file.

**Trade-offs.** cryptography-kotlin is below 1.0, so its API may change; it only wraps platform implementations and is
used in two places. The error for a wrong code and a damaged file is the same, because they are indistinguishable.

**Consequences.** **A lost recovery code makes its backups permanently unreadable.** The interface must say this
before an export and ask the user to confirm that the code is stored. Attachments are held in memory one at a time,
limited to 25 MB each.

**Reconsider when** user tests show that people lose the code, or attachments need a larger limit.
