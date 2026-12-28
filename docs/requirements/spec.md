# Requirements specification

Source of all requirements below: [prompt 0001](../../Prompts/0001-project-foundation.md). The prompt holds the full
field lists; this document gives requirements stable identifiers. Current status and evidence are kept only in
[progress.md](../progress.md), so the two cannot contradict each other.

Identifiers are never reused. A changed requirement refers to the prompt that changed it.

## Functional requirements

| ID | Requirement | Phase |
|---|---|---|
| **W01** | **Workspace and modules** | |
| W01.1 | The application opens in the Workspace, a grid of square module cards | 2, 4 |
| W01.2 | A new installation has exactly five modules: four protected ones and Health & Medicines | 2 |
| W01.3 | Protected modules cannot be deleted; protection does not depend on the displayed name | 2 |
| W01.4 | Health & Medicines can be deleted and created again from the plus button | 2, 4 |
| W01.5 | At most ten modules, enforced in UI, domain, transactions and restore, also under concurrency | 2, 4 |
| W01.6 | Card menu with edit, rename and permitted deletion; deletion with data needs an explained confirmation | 4 |
| **X01** | **Cross-module communication** | |
| X01.1 | A module never changes another module's data | 2 |
| X01.2 | Other modules' data is read through narrow, purpose-specific interfaces | 2 |
| X01.3 | A grocery purchase counts exactly once in finance through correction, consumption and deletion | 2 |
| **F01** | **Food & Groceries** | |
| F01.1 | Inventory with purchase data, storage conditions, thresholds, corrections and history | 5 |
| F01.2 | Independent batches per product, first expired first out, no negative stock | 2, 5 |
| F01.3 | Shopping list with low-stock suggestions, price estimates and transfer to inventory | 5 |
| F01.4 | Optional weekly meal plan from the user's own data; no dietary prescriptions | 5 |
| F01.5 | Personal recipes compared with inventory, without invalid unit conversions | 5 |
| F01.6 | Statistics that separate observed from estimated values and admit missing data | 5 |
| **H01** | **Health & Medicines** | |
| H01.1 | Medicine inventory on the shared inventory engine, with expiry and low-stock reminders | 5 |
| H01.2 | No diagnosis, dosage, prescription or treatment functions | 5 |
| **P01** | **Personal Finance** | |
| P01.1 | First access: net income and an allocation plan (Balanced, Growth, Accelerated, Custom totalling 100%) | 6 |
| P01.2 | Monthly dashboard with accessible chart; valid for zero income, refunds and deficits | 6 |
| P01.3 | Income from several sources, gross and net kept apart | 6 |
| P01.4 | Fixed expenses with recurrence without duplicates, paid and pending kept apart | 6 |
| P01.5 | Variable expenses with user-defined categories and grocery totals from X01 | 6 |
| P01.6 | Savings kept apart from investments; own transfers are neither expense nor return | 6 |
| P01.7 | Holdings with manual valuations; contributions never count as gains | 6 |
| P01.8 | Available budget without double-counted commitments | 6 |
| P01.9 | Exact minor units with currency; no silent aggregation of different currencies | 2, 6 |
| **D01** | **Documents & Administration** | |
| D01.1 | ID Card is the only permanent category; its attachment is optional | 8 |
| D01.2 | Searchable archive of photographs and PDF files with references to paper copies | 2, 8 |
| D01.3 | Lifecycle with valid, expiring, expired, lost, replaced and archived states | 8 |
| D01.4 | A lost document leads to one proposed activity that the user confirms | 8 |
| D01.5 | Financial documents linked to fiscal years; upload does not imply deductibility | 8 |
| **T01** | **Danish tax organization** | |
| T01.1 | Annual gross income projection in three scenarios without double counting | 9 |
| T01.2 | Versioned fiscal rules with official source, validity, examples and tests | 9 |
| T01.3 | Missing information and assumptions are shown; no fabricated settlement | 9 |
| **S01** | **Schedule Management** | |
| S01.1 | Calendar with day, week and month views, recurrence and correct local times | 7 |
| S01.2 | Activities, locations and travel times; missing travel time is never zero | 7 |
| S01.3 | Deterministic scheduling with hard and soft constraints and explained suggestions | 7 |
| S01.4 | No change to activities without the user's confirmation | 7 |
| S01.5 | Shopping suggestions that respect refrigeration | 7 |
| S01.6 | Wardrobe profiles and laundry forecast | 7 |
| S01.7 | Configurable local notifications without sensitive previews or repetition | 7 |

## Non-functional requirements

| ID | Requirement | Phase |
|---|---|---|
| N01 | Core functions work offline | 2, 10 |
| N02 | Database encrypted at rest; wrong keys rejected; no plaintext fallback | 2, 3 |
| N03 | Keys in Android Keystore or Apple Keychain, bound to the device | 3 |
| N04 | Attachments encrypted, including temporary files; safe removal | 2, 3 |
| N05 | Encrypted backup with independent credentials, restorable on another device | 2, 3 |
| N06 | A failed or interrupted restore leaves existing data unchanged | 2, 3 |
| N07 | Application lock with device authentication and inactivity timeout | 3 |
| N08 | No sensitive data in logs, previews, notifications or CI artifacts | 3, 10 |
| N09 | Accessible UI: touch targets, labels, text scaling, reduced motion, contrast | 4, 10 |
| N10 | Light and dark themes from one design system | 4 |
| N11 | Performance targets, measured on release builds (below) | 10 |
| N12 | Android and iOS applications from shared code, without a web view interface | 2 |

| Operation (N11) | Target |
|---|---:|
| Cold launch | < 2 s |
| Opening a loaded module | < 150 ms |
| Registering an expense, inventory search | < 100 ms |
| Finance dashboard calculation | < 300 ms |
| Weekly schedule recalculation | < 500 ms |
| Animations | ≥ 60 fps where supported |

## Development process requirements

| ID | Requirement |
|---|---|
| E01 | Marked prompts are archived once, safely and with a valid index |
| E02 | A hook detects the activation phrase in the user's own text only |
| E03 | CI verifies code, formatting, migrations, secrets and the prompt archive with least privilege |

## Acceptance scenarios

| Scenario | Expected result | Requirements |
|---|---|---|
| A01 Module lifecycle | Five modules; protected ones stay; Health stays deleted after restart and can return | W01.2–W01.4 |
| A02 Module limit | Two concurrent creations at nine modules never exceed ten | W01.5 |
| A03 Grocery consistency | 350 DKK, stable after restart and consumption; 300 after correction; 0 after deletion | X01.3 |
| A04 Batches | Changing one batch leaves the other unchanged; no negative quantity | F01.2 |
| A05 Dashboard | 20,000 income, 8,000 / 3,000 / 4,000 → 40 / 15 / 20 / 25% and 5,000 left | P01.2 |
| A06 Overspending | 20,000 income, 21,000 spent → deficit of 1,000 and a valid chart | P01.2 |
| A07 Investment | 5,000 + 1,000 contribution → 6,000 value means zero gain | P01.7 |
| A08 Refrigerated groceries | No shopping before the gym without cold storage; later slot preferred | S01.5 |
| A09 Geography | 45 min gap, 35 + 30 min travel → laundry at home rejected | S01.3 |
| A10 Clothing | Two shirts, three workdays → shortage and feasible laundry; cancellation updates it | S01.6 |
| A11 Lost ID card | Marked lost twice → one proposal, unchanged calendar, category kept | D01.1, D01.4 |
| A12 Salary | 150,000 + 6 × (20,000 + 2,000) = 282,000 DKK; no settlement shown | T01.1, T01.3 |
| A13 Recovery | Full restore with other device keys; bad backups change nothing | N05, N06 |
| A14 Prompt archive | One entry, correct ID, content kept, working link, nothing for unmarked prompts | E01, E02 |
| A15 Offline | Core functions work without a network | N01 |
