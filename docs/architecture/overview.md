# Architecture overview

NOMIA is a modular monolith: one application, one encrypted database, several modules with separate ownership.
Business rules are plain Kotlin and run in tests without a device.

```mermaid
flowchart TD
    androidApp["androidApp — Android shell"] --> app["shared/app — Compose interface"]
    androidApp --> data
    app --> workspace
    subgraph features["shared/features — domain rules and interfaces"]
        workspace
        food
        finance
        documents
    end
    subgraph core["shared/core"]
        common
        security
        backup
    end
    inventory["shared/engines/inventory"]
    data["shared/data — database, files, backup service"]

    data --> features
    data --> backup --> security
    food --> inventory --> common
    features --> common
```

An arrow means "depends on". The interface knows only the features' interfaces; the shell opens the encrypted store and
passes them in. The iOS shell does not exist yet.

| Module | Responsibility |
|---|---|
| `core:common` | Money, currency and identifiers |
| `core:security` | Keys, authenticated encryption, encrypted files, platform key storage |
| `core:backup` | Recovery code and encrypted backup container; knows nothing about the content |
| `engines:inventory` | Quantities and batches, shared by Food and later by Health |
| `features:*` | Domain rules, plus the repository interfaces each module needs |
| `app` | Shared Compose interface: theme, icons, screens and their state |
| `data` | SQLDelight schema and queries, implementations of the interfaces, export and restore |
| `androidApp` | Opens the key and the database, owns the single `NomiaStore`, hosts the shared interface |

New Gradle modules are added when they have a responsibility, not to mirror a diagram.

## Ownership and isolation

A module writes only its own data. When it needs another module's data, it declares the smallest read-only interface
that answers its question, and `data` implements it. Example: Finance declares `GrocerySpendingReader`, which returns
the receipt totals of a month and nothing else.

Two mechanisms enforce this:

- The build fails when a feature depends on another feature or on `data`, or when `app` depends on `data`
  (`nomia.multiplatform` convention plugin).
- `NomiaStore` exposes one interface per module; the application shell passes each module only its own.

This is a logical control inside one process. It prevents mistakes, not a compromised process. See
[ADR 0004](../decisions/0004-cross-module-reads.md).

## Data rules

- The local database is the only source of truth. Values derived from another module are computed on read, never
  copied, so they cannot be counted twice or become stale.
- Writes are serialized and run in transactions, off the UI thread.
- Rules are checked in domain constructors. The database repeats critical ones (foreign keys, nonnegative stock, ten
  module positions, one built-in module per kind).
- Attachments are separate encrypted files. A file is written completely before a record refers to it, and
  unreferenced files are removed afterwards and at start.

## Restoring a backup

```mermaid
sequenceDiagram
    participant B as Backup file
    participant S as BackupService
    participant F as Files
    participant D as Database
    S->>B: authenticate header and content record
    S->>S: validate everything with domain rules
    loop each attachment
        S->>B: authenticate
        S->>F: write new file with a new key
    end
    S->>B: authenticate the final record
    S->>D: replace all rows in one transaction
    S->>F: remove files no row refers to
```

Any failure before the transaction commits leaves the old rows and files in place.
