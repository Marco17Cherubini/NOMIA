# NOMIA

NOMIA is a personal management system for Android and iOS. It keeps food, finances, documents, schedule and household
medicines in one place, so that information entered once is useful everywhere it matters.

It is **local-first**: data stays encrypted on the device, core functions need no network, and there are no accounts,
servers, analytics or AI services in the product.

> **Status: early development.** There is no release. The foundation and an Android prototype exist; most modules do
> not. What works, how it was verified and what is missing is recorded in [docs/progress.md](docs/progress.md).

## Vision

A management application often costs more effort than it saves. NOMIA only adds a feature when it removes work from the
user's day: a grocery receipt updates the stock and appears in the month's spending without being entered twice. The
full intent is in [intent.md](intent.md).

## Functionality

| Area | Today | Planned |
|---|---|---|
| Workspace | Module grid; rename, delete and restore modules | Navigation into modules |
| Food & Groceries | Purchases, batches and consumption, without screens | Shopping list, recipes, meal plan, statistics |
| Personal Finance | Monthly grocery spending, without screens | Income, expenses, savings, investments |
| Documents & Administration | Encrypted attachments, without screens | Archive, expiry dates, fiscal years |
| Schedule Management | — | Calendar, travel times, planning suggestions |
| Health & Medicines | Module card | Medicine inventory; never medical advice |
| Backup | Encrypted export and restore, without screens | Backup screens |

Requirements have stable identifiers in the [specification](docs/requirements/spec.md).

## Platforms

- **Android 8.0 (API 26) or newer.** The application builds and starts.
- **iOS.** Shared rules, file encryption and the backup format are tested on the iOS simulator. The application project
  does not exist yet; the database and the Keychain have not run on iOS.

## Architecture

A modular monolith in Kotlin Multiplatform. Domain modules are plain Kotlin, know neither the database nor each other,
and the build fails when they try. Data crosses modules only through narrow read-only interfaces.

```mermaid
flowchart LR
    shell["Android shell"] --> ui["Shared interface"] --> domain["Domain modules"]
    shell --> data["Encrypted data"] --> domain
```

Details: [architecture overview](docs/architecture/overview.md) · [decisions](docs/decisions/README.md)

**Technology:** Kotlin, Compose Multiplatform, SQLDelight, SQLCipher, cryptography-kotlin (platform cryptography), Okio.
Versions are pinned in [libs.versions.toml](gradle/libs.versions.toml).

## Security and privacy

- The database is encrypted with SQLCipher and a random key held by the platform's key storage. If encryption is not
  available, the database does not open.
- Every attachment has its own key. Backups use a separate generated recovery code.
- The Android application does not request network access, and Android's own backup of its data is disabled.

The [threat model](docs/security/threat-model.md) states which protections are verified and which are only planned.
NOMIA has not been independently audited. Report vulnerabilities as described in [SECURITY.md](SECURITY.md).

## Build and test

Requirements: JDK 21, the Android SDK (platform 37, build tools 36) with `ANDROID_HOME` set. iOS binaries need macOS.

```bash
./gradlew :androidApp:assembleDebug     # Android application
./gradlew jvmTest                       # shared rules, encrypted storage, backup, interface
./gradlew ktlintCheck :androidApp:lintDebug
./gradlew :androidApp:connectedDebugAndroidTest   # SQLCipher and Keystore; needs a device or emulator
./gradlew compileKotlinIosArm64         # iOS type check, works on Linux
```

What each level proves is described in the [testing strategy](docs/testing/strategy.md).

## Development Methodology

NOMIA is developed with an AI coding agent under the direction of the project owner. The process is documented so that
each result can be traced to a request and to evidence:

1. **Structured prompts** define objectives, constraints and acceptance criteria. They are archived literally in
   [Prompts/](Prompts/) with an [index](Prompts/README.md).
2. **Requirements** receive identifiers and are assigned to phases ordered by technical risk.
3. **Architectural decisions** are recorded with alternatives and the conditions for revisiting them.
4. **Automated tests** cover rules, encrypted storage, recovery and the interface. For critical rules, the
   implementation is broken deliberately to confirm that a test notices.
5. **Verification** separates *implemented* from *verified*. A check that failed or was not run is reported as such.

[CLAUDE.md](CLAUDE.md) contains the rules the agent follows.

## Roadmap and limitations

The [roadmap](docs/roadmap/roadmap.md) lists ten phases; phase 2, technical feasibility, is in progress. The main
limitations are the missing iOS application, missing module screens and the missing application lock. Do not use NOMIA
for real data yet.

## Contributing and license

See [CONTRIBUTING.md](CONTRIBUTING.md). No license has been chosen, so all rights are reserved for now.
