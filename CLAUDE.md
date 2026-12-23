# NOMIA — development guide

Personal management system for Android and iOS. Kotlin Multiplatform, local-first, encrypted, no AI in the product.

## Golden Rule

> Sempre implementazione migliore per il caso che abbiamo di fronte cioè che risolve meglio il nostro problema rispetto ad un implementazione frettolosa, fatta solo per poter concludere la fase.

Always implement the solution that best solves the actual problem. No shortcuts to close a phase, and no complexity
the problem does not need. Never call work complete when a required check failed or was not run; say what is missing.

## Product principles

- Every feature must save the user more effort than it costs.
- Core functions work offline. No servers, accounts, paid APIs, analytics or AI services.
- Production screens show the user's data or an empty state, never sample data.

## Working agreements

- Talk to the project owner in Italian. Write code, tests, documentation and commits in English.
- **Do not commit, push or publish unless the owner asks for it.** Never discard work you did not create.
- Explore, plan, implement in small increments, verify, review, document. Test critical logic first.
- Start a session with [docs/progress.md](docs/progress.md), then check the repository itself. Update that file at
  every milestone. Use only the statuses defined there.
- Record consequential decisions in [docs/decisions/](docs/decisions/README.md).

## Prompt archive

When the owner's prompt contains the exact phrase `Inserire prompt in cartella prompt`, archive it once with the
`prompt-archive` skill. A hook signals this; if it does not, archive manually. The repository is public: a prompt
with possibly sensitive content is not archived until the owner approves a redacted version.

## Architecture boundaries

- `shared/features/*` hold domain rules and interfaces. They depend only on `core:common` and `engines:*`. The build
  fails otherwise.
- `shared/app` is the Compose interface; it knows feature interfaces, never `shared/data`. Texts are string resources.
- `shared/data` implements those interfaces and is the only code that knows the database.
- Each module writes only its own data. Another module's data is read through a narrow, read-only interface
  declared by the module that needs it.

See [docs/architecture/overview.md](docs/architecture/overview.md).

## Security rules

- Never store plaintext: opening the database must fail when encryption is unavailable.
- Never log or print keys, recovery codes or user data. No secrets or real personal data in the repository or tests.
- Validate imported data completely before changing existing data.
- Use platform cryptography through `core:security`; do not design algorithms.

See [docs/security/threat-model.md](docs/security/threat-model.md).

## Conventions

- Money is integer minor units plus currency; never floating point, never mixed currencies.
- Quantities are integer thousandths plus unit; units are never converted implicitly.
- Identifiers are `Id`; dates are `kotlinx-datetime` types.
- Changing a released table needs a SQLDelight migration and a new schema file; changing the backup content needs a
  new snapshot version that still reads the old ones.
- Do not use SQLite `STRICT` tables: SQLDelight 2.4.1 then generates nullable types for `NOT NULL` columns.

## Commands

```bash
./gradlew jvmTest                                   # all shared tests
./gradlew ktlintCheck                               # formatting (ktlintFormat fixes)
./gradlew :shared:data:verifyCommonMainNomiaDatabaseMigration
./gradlew :androidApp:assembleDebug :androidApp:lintDebug   # needs ANDROID_HOME
./gradlew :androidApp:connectedDebugAndroidTest     # SQLCipher and Keystore; needs a device or emulator
./gradlew compileKotlinIosArm64                     # iOS type check, works on Linux
./gradlew iosSimulatorArm64Test                     # needs macOS; not run yet
python3 -m unittest discover -s scripts/tests       # prompt archive and hook
python3 scripts/prompt_archive.py check
```

Requirements: [docs/requirements/spec.md](docs/requirements/spec.md) · Product intent: [intent.md](intent.md) ·
Tests: [docs/testing/strategy.md](docs/testing/strategy.md) · Roadmap: [docs/roadmap/roadmap.md](docs/roadmap/roadmap.md)
