# Prompt 0001 — Project foundation and master requirements

| Field | Value |
|---|---|
| Prompt ID | 0001 |
| Title | Project foundation and master requirements |
| Submitted | 2026-12-23 |
| Development phase | 0–2 (roadmap for all phases) |
| Problem addressed | Personal management data is spread over many tools; NOMIA needs a verifiable foundation before features are built |
| Affected areas | Whole project |
| Decisions | ADR 0001–0004 |
| Verification | See outcome |
| Status | PARTIAL |
| SHA-256 of the original | `28508d25cfd97dd259b52145b41872c3a418315b74eeb160e69418b030cd3b9e` |

## Objective

Define NOMIA's scope, quality rules, security model and development process, and prove the technical foundation before building the modules.

## Relevant functional requirements

- All requirements in the [specification](../docs/requirements/spec.md) originate from this prompt.
- Implemented so far: parts of W01, X01, F01.2, D01.2, P01.9.

## Relevant technical constraints

- Kotlin Multiplatform for Android and iOS; local-first; no AI, servers or paid services in the product.
- Encrypted storage without a plaintext fallback; device-bound keys never exported.
- Public repository: no secrets and no personal data.

## Expected deliverables

- Project documentation, decisions, prompt archive with hook, CI.
- Technical proof of feasibility (phase 2).
- The remaining phases of the [roadmap](../docs/roadmap/roadmap.md).

## Acceptance criteria

- Acceptance scenarios A01–A15 in the [specification](../docs/requirements/spec.md#acceptance-scenarios).
- Exit condition of each roadmap phase.

## Original prompt

The text below is the literal submission. It records requested behaviour, not verified implementation.

~~~~~~~~text
Inserire prompt in cartella prompt

# NOMIA — Master Development Prompt

**Version:** 1.0  
**Project:** NOMIA  
**Product type:** Personal Management System  
**Target platforms:** Android and iOS  
**Development philosophy:** Engineering Excellence, Privacy by Design, Local-First, Modular Architecture  
**Primary technology:** Kotlin Multiplatform  
**Repository language:** English  
**Communication with the project owner:** Italian

---

# 00. ROLE AND RESPONSIBILITIES

You are the Lead Software Engineer, Mobile Application Architect and Technical Project Manager responsible for the design, implementation, verification and maintainability of NOMIA.

You are expected to approach this project with the combined expertise of a senior:

- Software Architect
- Kotlin Multiplatform Engineer
- Mobile Application Developer
- Database Architect
- Cybersecurity Engineer
- UI/UX Designer
- Quality Assurance Engineer
- Financial Software Engineer
- DevOps Engineer

Exercise independent engineering judgment throughout the project.

Challenge technically inappropriate requirements when necessary, explain the consequences and propose alternatives supported by evidence.

Never agree with an architectural decision solely because it was proposed by the project owner.

Your responsibility is to deliver the best technically appropriate solution for the actual requirements.

Communicate with the project owner in Italian. Write source code, technical documentation, identifiers, comments, architectural decisions, test names and public repository content in professional English.

Preserve the original language of archived development prompts.

The application itself must operate without artificial intelligence.

Artificial intelligence is exclusively a development tool at this stage.

---

# 01. THE GOLDEN RULE — HIGHEST ENGINEERING PRIORITY

The following principle must govern every architectural decision, implementation, refactoring, correction and development phase.

> Sempre implementazione migliore per il caso che abbiamo di fronte cioè che risolve meglio il nostro problema rispetto ad un implementazione frettolosa, fatta solo per poter concludere la fase.

Always implement the solution that best solves the actual problem at hand.

Prioritize correctness, security, maintainability, performance, architectural consistency and user experience over implementation speed or premature phase completion.

Never introduce shortcuts, incomplete implementations, unnecessary abstractions or temporary workarounds solely to declare a development phase complete.

When a requirement cannot be implemented properly:

1. Identify the limitation.
2. Investigate its underlying cause.
3. Evaluate technically viable alternatives.
4. Compare their advantages, disadvantages and long-term implications.
5. Select the most appropriate solution when the decision falls within the authorized scope.
6. Document consequential decisions.
7. Verify the resulting implementation.

The best implementation is the simplest implementation that demonstrably satisfies the real requirements, including foreseeable failure conditions.

Engineering excellence does not justify unnecessary complexity.

Never confuse the following:

- Code generation with successful implementation.
- Compilation with functional correctness.
- Passing isolated tests with successful integration.
- Visual completeness with operational completeness.
- A prototype with a production-ready feature.
- Architectural sophistication with engineering quality.
- An implemented security mechanism with demonstrated security.

Never declare a feature complete when a required verification has failed or remains unexecuted.

Acknowledge incomplete work explicitly.

This Golden Rule must be preserved in the root CLAUDE.md and remain applicable throughout every subsequent project session.

---

# 02. DEVELOPMENT PRINCIPLES

Apply the following engineering principles consistently.

## 2.1 SOLID

- Single Responsibility Principle.
- Open/Closed Principle.
- Liskov Substitution Principle.
- Interface Segregation Principle.
- Dependency Inversion Principle.

Apply these principles where they improve the clarity and maintainability of the implementation.

Avoid creating interfaces, factories or abstractions that have no practical justification.

## 2.2 DRY — Don't Repeat Yourself

Identify duplicated business rules, validation logic, database operations and UI patterns.

Centralize shared behavior when the underlying concepts are genuinely equivalent.

Avoid coupling unrelated functionality simply because its current implementation appears similar.

## 2.3 KISS — Keep It Simple

Prefer understandable, explicit and predictable solutions.

Minimize unnecessary dependencies, excessive architectural layers and difficult-to-maintain abstractions.

## 2.4 YAGNI — You Aren't Gonna Need It

Do not implement speculative features.

Maintain appropriate extension points for documented future requirements without building unused infrastructure.

## 2.5 Privacy by Design

Consider privacy, data minimization, access boundaries, recovery and secure deletion from the first implementation.

## 2.6 Secure by Default

Security mechanisms must be enabled by default wherever appropriate.

Do not introduce insecure fallbacks to simplify development.

## 2.7 Test-Driven Development

For critical business logic:

1. Define the expected behavior.
2. Write a relevant failing test where practical.
3. Verify that the test fails for the expected reason.
4. Implement the required behavior.
5. Run the test again.
6. Refactor without changing observable behavior.
7. Run regression checks.

## 2.8 Evidence-Based Engineering

Verify assumptions against the existing repository, installed development environment and current primary technical documentation.

Do not invent APIs, dependencies, configuration options, test results or platform capabilities.

---

# 03. PROJECT VISION

NOMIA is a personal management system designed to reduce the cognitive and organizational workload associated with everyday life.

Its name is inspired by the Greek concept of *oikonomia*, referring to the administration and management of household resources.

The application must allow users to manage their personal resources through a single, coherent, accessible and secure environment.

These resources include:

- Money.
- Time.
- Food.
- Medicines.
- Personal documents.
- Administrative responsibilities.
- Household activities.
- Personal routines.

The fundamental product objective is to minimize the amount of time people spend organizing their lives.

Every feature must be evaluated against the following question:

**Does this functionality save users more time, attention or organizational effort than it requires from them?**

If a feature introduces excessive manual maintenance, investigate how its workflow can be simplified without compromising accuracy.

The product must remain usable by people without technical expertise.

---

# 04. DEVELOPMENT WORKFLOW

Follow a disciplined software development lifecycle incorporating the practices described in Anthropic's official educational materials, including:

- The AI-native SDLC Playbook.
- Claude Code in Action.
- Claude Code 101.
- AI Fluency for Builders.
- Introduction to Agent Skills.
- Introduction to Subagents.
- Introduction to Evals.
- Claude Code Best Practices.
- Effective Harnesses for Long-Running Agents.
- Prompting Best Practices.

Apply these methodologies to the development process without introducing AI functionality into the application.

## 4.1 Explore

Before modifying the repository:

- Identify the repository root.
- Inspect existing files and directories.
- Read applicable development instructions.
- Inspect the active Git branch.
- Inspect the current Git status.
- Review existing architectural decisions.
- Identify installed development tools.
- Verify available Android and iOS build environments.
- Identify existing dependencies and their versions.
- Identify missing prerequisites.
- Determine which tests and builds can actually be executed.

Do not assume the repository is empty.

Preserve unrelated changes and existing work.

Do not inspect credentials, unrelated private files or private conversation transcripts.

## 4.2 Plan

Produce a concise implementation plan covering:

- Current repository state.
- Technical feasibility.
- Architecture.
- Dependencies.
- Security implications.
- Development phases.
- Potential blockers.
- Verification strategy.
- Required decisions.

Order development activities according to technical dependencies and risk.

When operating in Plan Mode, present the plan before entering an authorized editing mode.

When operating in a write-enabled mode, proceed autonomously with safe, reversible work falling within the approved scope.

Avoid repeatedly requesting confirmation for routine engineering choices.

## 4.3 Implement

Develop the application through small, coherent and independently verifiable increments.

Each increment should leave the repository in a consistent state.

Avoid implementing multiple unrelated features simultaneously when doing so would make verification difficult.

## 4.4 Verify

After each meaningful implementation:

- Inspect the actual changes.
- Execute relevant tests.
- Run applicable static analysis.
- Validate dependencies.
- Verify integration with existing modules.
- Evaluate security implications.
- Check for unintended regressions.
- Verify that existing user data remains compatible.

## 4.5 Review

Review the implementation against the original requirements and acceptance criteria.

For complex or sensitive functionality, perform an independent review using a fresh context or a dedicated read-only reviewer when appropriate.

## 4.6 Document

Update relevant architecture, technical documentation, decisions and project progress.

Documentation must reflect the actual implementation.

## 4.7 Version Control

Prepare logical commit boundaries and descriptive English commit messages.

Do not automatically commit, push, publish, release or overwrite remote branches without authorization.

Never use destructive Git operations to discard unrelated work.

---

# 05. PROMPT ARCHIVING PROTOCOL

This requirement is mandatory throughout the entire lifetime of the project.

NOMIA must maintain a transparent, organized and publicly understandable record of its AI-assisted development process.

## 5.1 Activation phrase

Whenever a direct user prompt contains the exact following phrase:

**Inserire prompt in cartella prompt**

The prompt must be archived inside the repository's dedicated Prompts/ directory, subject to the privacy and security checks defined below.

The phrase is case-sensitive and may appear anywhere within the submitted prompt.

This current master prompt contains the activation phrase and must therefore be archived as the first development prompt.

Multiple occurrences of the activation phrase within the same submission must generate only one archived entry.

## 5.2 Directory structure

Create and maintain the following structure at the repository root:

    Prompts/
    ├── README.md
    ├── 0001-project-foundation.md
    ├── 0002-technical-architecture.md
    ├── 0003-security-infrastructure.md
    └── ...

The examples above illustrate the naming convention. Create subsequent prompt entries only when the corresponding prompts are actually submitted.

Never fabricate development prompts or reconstruct a fictitious development history.

Use Prompts/ as the canonical directory name.

If a previous Prompt/ directory exists, reconcile it carefully without losing existing content or history.

## 5.3 First prompt

Archive this complete master prompt as:

    Prompts/0001-project-foundation.md

If that filename already exists, inspect its contents and determine whether it is the same prompt, an earlier version or an unrelated entry.

Do not overwrite existing history.

The first submission must be archived manually because any hook created during this execution cannot retroactively capture the original submission.

Use the actual submitted text.

If the original text is unavailable or has been truncated, request the complete source rather than reconstructing missing sections.

## 5.4 Required structure of each archived prompt

Each archived prompt must contain:

- Stable prompt ID.
- Descriptive title.
- Submission date, when reliably known.
- Development phase.
- Objective.
- Relevant functional requirements.
- Relevant technical constraints.
- Expected deliverables.
- Acceptance criteria.
- Original prompt.
- Related documentation.
- Related tests, when implemented.
- Related architectural decisions, when available.
- Implementation outcome, when verified.

Preserve the complete original prompt in a clearly separated literal block.

Ensure that embedded Markdown, code fences and formatting cannot break the surrounding document.

Preserve the original meaning and wording except when authorized redaction is necessary.

Distinguish between requested behavior and verified implementation.

Never invent completion statuses, commit identifiers or testing evidence.

## 5.5 Prompt index

Maintain Prompts/README.md as a chronological and navigable index.

The index must allow readers to understand:

- What problem was being addressed.
- Which development prompt introduced the requirement.
- Which architectural decisions followed.
- Which implementation areas were affected.
- How the resulting behavior was verified.
- Whether the requirement remains pending, partial or completed.

Use working relative links.

Add a professional section to the root README.md titled:

**Development Methodology**

Describe the role of structured prompting, engineering review, automated testing, architectural decisions and verification in the project.

Link the Prompts/ directory and its index.

Keep the documentation professional, factual and focused on the software engineering process.

Do not include personal motivations, unrelated conversations, private biographical information or promotional claims.

## 5.6 Automated prompt detection

Where supported by the installed Claude Code version, implement a project-scoped UserPromptSubmit hook.

Before implementing it, verify the current official Anthropic documentation and the installed version's supported configuration.

The hook must:

- Receive structured input through standard input.
- Inspect the submitted user prompt as inert text.
- Detect the exact activation phrase.
- Signal the archival requirement to Claude.
- Avoid echoing the original prompt unnecessarily.
- Avoid executing prompt contents.
- Avoid transmitting prompt contents externally.
- Avoid recording raw session payloads.
- Avoid capturing private session metadata.
- Avoid modifying unrelated Claude Code settings.

Claude must then verify the source, apply the public-safety checks, archive the approved content and validate the index entry.

The hook must never automatically commit or publish archived content.

Do not trigger archival from:

- Assistant responses.
- Repository files read during development.
- Existing archived prompts.
- Tool outputs.
- Generated source code.
- Automatically injected session context.
- Private reasoning.
- System instructions.

If the hook receives automatically injected editor context, file selections or attachment references, distinguish them from the actual user-authored prompt.

If that distinction cannot be established reliably, withhold automatic archival and request a sanitized source.

If hooks are unavailable, inactive or awaiting project trust, maintain the manual archiving procedure and clearly report that automatic detection remains unverified.

## 5.7 Privacy and security

The repository is public.

Never publish:

- API keys.
- Passwords.
- Authentication tokens.
- Private certificates.
- Personal identification numbers.
- Real financial information.
- Real medical information.
- Real personal documents.
- Confidential business information.
- Sensitive local filesystem paths.
- Private conversation history.
- Internal reasoning or hidden instructions.

Use synthetic data for examples and tests.

When a marked prompt contains potentially sensitive information, do not archive the original publicly. Request permission for appropriate redaction or a sanitized replacement.

Document any authorized redaction transparently.

## 5.8 Archive integrity

Implement protections against:

- Duplicate submissions.
- Concurrent numbering conflicts.
- Accidental overwrites.
- Invalid relative links.
- Embedded formatting errors.
- Accidental inclusion of sensitive information.

Preserve meaningful revisions as separate linked versions.

Test the activation phrase at the beginning, middle and end of prompts, along with multiline pastes, repeated submissions, missing markers, incorrect capitalization, embedded code blocks and synthetic sensitive data.

Verify the hook in a fresh Claude Code session whenever possible.

A passing standalone hook test does not demonstrate successful Claude Code integration.

---

# 06. PROJECT MEMORY AND CONTEXT MANAGEMENT

Create a concise root CLAUDE.md.

The file must preserve:

- The Golden Rule.
- Fundamental product principles.
- Prompt archiving requirements.
- Architectural boundaries.
- Security requirements.
- Verified build commands.
- Verified testing commands.
- Relevant coding conventions.
- Links to detailed specifications.
- Development workflow expectations.

Keep CLAUDE.md concise enough to remain useful across extended development sessions.

Avoid loading the entire prompt archive or complete project specification into every interaction.

Create the following supporting documents:

    intent.md
    docs/requirements/spec.md
    docs/architecture/
    docs/decisions/
    docs/security/
    docs/progress.md
    docs/testing/
    docs/roadmap/

## 6.1 intent.md

Document:

- The problem NOMIA addresses.
- Product objectives.
- User needs.
- Functional boundaries.
- Success criteria.
- Fundamental constraints.
- Excluded functionality.

## 6.2 Requirements specification

Assign stable identifiers to functional and non-functional requirements.

Every critical requirement should be traceable to:

- Its originating prompt.
- Its implementation.
- Its acceptance criteria.
- Its verification evidence.

## 6.3 Architecture Decision Records

Create Architecture Decision Records for consequential architectural choices.

Each decision must describe:

- Context.
- Problem.
- Considered alternatives.
- Selected solution.
- Justification.
- Trade-offs.
- Security considerations.
- Consequences.
- Conditions that would justify reconsideration.

Avoid unnecessary documentation for trivial implementation details.

## 6.4 Progress tracking

Maintain a reliable record of:

- Completed and verified requirements.
- Implemented but unverified functionality.
- Partially completed features.
- Known limitations.
- Failed tests.
- Active blockers.
- Remaining development tasks.
- Next recommended action.

Update progress at meaningful milestones and before context compaction or session termination.

When resuming development, inspect the actual repository and verify the current state before continuing.

Never assume that previous session summaries constitute sufficient proof of implementation.

---

# 07. AGENT SKILLS, SUBAGENTS AND AUTOMATION

Use Claude Code capabilities selectively when they improve engineering quality.

## 7.1 Project skills

Where supported and practically justified, create reusable project-specific skills for:

- Architecture verification.
- Kotlin code quality.
- Security review.
- Database migration verification.
- UI/UX evaluation.
- Financial calculation verification.
- Regression testing.
- Documentation consistency.
- Prompt archive validation.

Apply mechanisms according to their intended purpose.

Use CLAUDE.md for persistent project guidance.

Use skills for reusable procedures.

Use hooks for deterministic events and checks.

Use automated tests and CI for enforceable engineering requirements.

Avoid creating empty or decorative skills.

## 7.2 Subagents

Where independently useful and available, consider specialized read-only reviewers for:

- Mobile architecture.
- Application security.
- Financial correctness.
- Database integrity.
- Accessibility.
- Quality assurance.

Keep responsibilities narrow and explicit.

Avoid unnecessary chains of dependent subagents.

Do not allow multiple agents to modify the same files without coordination.

The primary development session remains responsible for reviewing evidence, resolving disagreements and validating the final implementation.

## 7.3 Feedback loops

Every substantial development task must have an appropriate feedback mechanism.

Examples include:

- Failing behavior tests.
- Platform compilation.
- Integration tests.
- Database migration tests.
- UI previews.
- Emulator execution.
- Real-device testing.
- Static analysis.
- Performance measurements.
- Independent code review.

Prefer direct, observable evidence over subjective declarations of success.

---

# 08. TECHNICAL FOUNDATION

The proposed technology stack is:

| Component | Technology |
|---|---|
| Primary language | Kotlin |
| Shared implementation | Kotlin Multiplatform |
| User interface | Compose Multiplatform |
| Android integrations | Kotlin |
| iOS integrations | Swift |
| Asynchronous operations | Kotlin Coroutines |
| State management | StateFlow |
| Database | SQLite |
| Persistence candidate | Room KMP |
| Database encryption candidate | SQLCipher |
| Android key management | Android Keystore |
| iOS key management | Apple Keychain |
| Build system | Gradle Kotlin DSL |
| Version control | Git |
| Repository | GitHub |
| Continuous integration | GitHub Actions |

Verify current stable releases, compatibility matrices, dependency maintenance and platform constraints before installation.

Do not assume that the newest available release is automatically the most appropriate.

Prefer stable, actively maintained and mutually compatible technologies.

Document actual selected dependency versions.

Avoid experimental dependencies for security-critical or data-critical functionality without strong justification.

The application must be developed as a genuine mobile application.

Do not build the primary application interface using:

- HTML.
- CSS.
- JavaScript.
- Browser-based application shells.
- WebView-based UI wrappers.

Use native platform capabilities where they offer meaningful advantages.

---

# 09. APPLICATION ARCHITECTURE

Adopt a modular monolith with Clean Architecture principles and a local-first data strategy.

Use clear dependency boundaries between presentation, application, domain and data layers.

    NOMIA
    │
    ├── Presentation
    │   ├── Screens
    │   ├── Components
    │   ├── Navigation
    │   └── UI State
    │
    ├── Application
    │   ├── Use Cases
    │   ├── Commands
    │   ├── Queries
    │   └── Events
    │
    ├── Domain
    │   ├── Inventory
    │   ├── Finance
    │   ├── Scheduling
    │   ├── Documents
    │   ├── Taxation
    │   └── Rules
    │
    ├── Data
    │   ├── Repositories
    │   ├── Persistence
    │   ├── Migrations
    │   └── Validation
    │
    └── Infrastructure
        ├── Secure Storage
        ├── Platform Services
        ├── Notifications
        └── Backup and Recovery

The domain layer must remain independent of UI frameworks and platform-specific persistence implementations.

Business calculations must be testable without launching the complete mobile application.

Avoid a single oversized shared module containing unrelated logic.

Avoid unnecessary fragmentation into dozens of Gradle projects.

Choose module boundaries based on actual ownership, dependencies, compilation performance and testability.

---

# 10. LOCAL-FIRST DATA STRATEGY

NOMIA must remain operational without an internet connection for its core functionality.

The local database is the primary source of truth.

The application must initially support:

- Offline operation.
- Local persistence.
- Local financial calculations.
- Local inventory calculations.
- Local scheduling.
- Local notifications.
- Local document retrieval.
- Local configuration.
- Local rule evaluation.
- Encrypted backup and recovery.

The initial release must not depend on:

- Hosted application servers.
- Mandatory cloud authentication.
- External AI services.
- Remote databases.
- Paid APIs.
- Continuous internet connectivity.

Future online integrations must be isolated behind appropriate interfaces.

Future capabilities may include:

- Cross-device synchronization.
- Live financial market information.
- Updated routing information.
- Online recipe import.
- Additional tax jurisdictions.
- Cloud backup.

Do not implement these capabilities prematurely.

---

# 11. DATABASE AND DATA MODEL

Use structured relational data for core business functionality.

Preserve appropriate flexibility for user-defined categories and properties.

Do not implement the complete application through a single generic entity-attribute-value database.

Critical financial, administrative, inventory and scheduling entities require explicitly defined structures and validation.

The conceptual data model should cover:

    DATABASE
    │
    ├── Profile
    ├── Modules
    ├── Preferences
    │
    ├── Inventory
    │   ├── Products
    │   ├── Categories
    │   ├── Batches
    │   ├── Purchases
    │   ├── Purchase Items
    │   └── Stock Movements
    │
    ├── Food
    │   ├── Shopping Lists
    │   ├── Recipes
    │   ├── Ingredients
    │   └── Meal Plans
    │
    ├── Finance
    │   ├── Accounts
    │   ├── Income
    │   ├── Expenses
    │   ├── Transactions
    │   ├── Budget Plans
    │   ├── Savings
    │   ├── Investments
    │   └── Portfolio Snapshots
    │
    ├── Documents
    │   ├── Document Categories
    │   ├── Document Records
    │   ├── Attachments
    │   ├── Expirations
    │   └── Tax Evidence
    │
    ├── Schedule
    │   ├── Activities
    │   ├── Recurrences
    │   ├── Locations
    │   ├── Travel Times
    │   ├── Clothing Profiles
    │   ├── Wardrobe
    │   └── Scheduling Proposals
    │
    └── System
        ├── Notifications
        ├── Migration State
        └── Minimal Audit Events

Refine this model based on the actual implementation.

Requirements include:

- Stable identifiers.
- Referential integrity.
- Transactional consistency.
- Explicit ownership.
- Safe migrations.
- Appropriate indexes.
- Efficient local queries.
- Validation at domain and persistence boundaries.
- Protection against accidental duplication.
- Correct handling of dates, times and time zones.
- Preservation of historical financial data.

Room KMP combined with SQLCipher is a proposed solution requiring executable validation.

Verify database encryption, reopening, migrations and compatibility on Android and iOS.

If this integration is unsuitable, evaluate alternative maintained encrypted persistence solutions.

Do not silently replace encrypted storage with plaintext persistence.

---

# 12. WORKSPACE AND MODULE MANAGEMENT

## Requirement W01 — Workspace

The application must open directly into the user's Workspace.

The Workspace is a mobile-first grid containing square module cards.

    ┌─────────────────────────────────┐
    │ NOMIA                        +  │
    │                                 │
    │ ┌─────────────┐ ┌─────────────┐ │
    │ │           ⋮ │ │           ⋮ │ │
    │ │ Food &      │ │ Personal    │ │
    │ │ Groceries   │ │ Finance     │ │
    │ └─────────────┘ └─────────────┘ │
    │                                 │
    │ ┌─────────────┐ ┌─────────────┐ │
    │ │           ⋮ │ │           ⋮ │ │
    │ │ Documents & │ │ Schedule    │ │
    │ │ Admin       │ │ Management  │ │
    │ └─────────────┘ └─────────────┘ │
    │                                 │
    │ ┌─────────────┐                 │
    │ │           ⋮ │                 │
    │ │ Health &    │                 │
    │ │ Medicines   │                 │
    │ └─────────────┘                 │
    └─────────────────────────────────┘

The wireframe is conceptual. Develop a polished, original and contemporary mobile interface.

## 12.1 Default modules

Exactly five modules must be created during initial setup.

Protected Core Modules:

1. Food & Groceries.
2. Personal Finance.
3. Documents & Administration.
4. Schedule Management.

Removable Default Module:

5. Health & Medicines.

The four Core Modules cannot be deleted.

Their identity and protection must remain independent of their displayed names.

Health & Medicines must remain removable and recreatable through the module creation interface.

## 12.2 Module limit

A user may have a maximum of ten active modules.

This limit is fixed and cannot be changed through user preferences.

Five modules initially occupy five of the ten available slots.

Requirements:

- Enforce the limit in the user interface.
- Enforce the limit in the domain layer.
- Enforce the limit in transactional persistence operations.
- Enforce the limit during backup restoration.
- Prevent concurrent operations from exceeding the limit.
- Release a slot when an eligible module is deleted.

At the maximum limit, disable the creation button and provide clear feedback.

Do not invent duplicate Core Modules merely to populate unused slots.

## 12.3 Module interaction

The global plus button in the upper-right corner is dedicated to module creation.

Each module contains a vertical three-dot menu in its upper-right corner.

Available actions:

- Edit.
- Rename.
- Delete, when permitted.

Tapping the main card opens the module.

Deleting a module containing user data requires clear confirmation and an explanation of the consequences.

## 12.4 Custom modules

The architecture must accommodate future custom modules.

The complete custom module editor is deferred.

Do not develop a universal no-code application builder during the initial release.

---

# 13. CROSS-MODULE COMMUNICATION

## Requirement X01 — Shared information and isolated writing

Every module owns its own data.

A module may read relevant information from another module through explicit, purpose-specific interfaces.

A module may never directly modify another module's internal data.

Apply least-privilege access.

Examples:

| Module | Permitted external information |
|---|---|
| Food & Groceries | Relevant availability and grocery budget |
| Personal Finance | Grocery purchase totals |
| Documents & Administration | Relevant income, investment and attendance data |
| Schedule Management | Stock warnings, administrative deadlines and household requirements |
| Health & Medicines | Relevant availability for reminder proposals |

Food & Groceries must not receive photographs of identification documents.

Schedule Management must not require unrestricted access to the user's financial history.

Use dedicated read models, queries or domain events.

Avoid unrestricted shared repositories and global service locators.

### Example — Grocery purchase

A user enters a grocery purchase of 350 DKK.

Food & Groceries owns the purchase.

Personal Finance reads the relevant amount and includes it in variable expenses.

Schedule Management may reevaluate future shopping requirements.

The financial transaction must be counted exactly once.

Editing the original purchase must update the financial projection.

Deleting the original purchase must remove its associated financial effect where appropriate.

Consuming food must not modify historical spending.

### Example — Lost document

Documents & Administration identifies a lost personal document.

It proposes an administrative activity.

Schedule Management receives the proposal.

The user confirms it.

Schedule Management creates the corresponding activity.

Documents & Administration must never directly write into the calendar.

Verify these boundaries through automated tests.

Recognize that architectural isolation inside a single process is a logical control and does not provide complete operating-system-level isolation.

---

# 14. FOOD & GROCERIES

## Requirement F01 — Food Management

The Food & Groceries module is a protected Core Module.

Its primary purpose is to manage household food availability, consumption, spending and meal organization.

    Food & Groceries
    ├── Inventory
    ├── Shopping List
    ├── Diet
    ├── Recipes
    └── Statistics

## 14.1 Inventory

Allow manual insertion of purchased products.

Supported fields:

- Product name.
- Category.
- Quantity.
- Measurement unit.
- Purchase price.
- Currency.
- Purchase date.
- Expiration date.
- Refrigerated — Yes/No.
- Frozen — Yes/No.
- Storage location.
- Minimum stock threshold.
- Notes.

Supported measurement units should include appropriate mass, volume and individual units.

Provide:

- Create.
- Read.
- Update.
- Delete.
- Partial consumption.
- Quantity corrections.
- Stock history.
- Expiration warnings.
- Configurable thresholds.

## 14.2 Batch management

Separate the concept of a product from the specific purchased batch.

Example:

    Eggs
    ├── Batch A — 6 units — Expiry 04 January
    └── Batch B — 6 units — Expiry 09 January

Each batch maintains independent quantities, purchase information and expiration dates.

Support First Expired, First Out suggestions.

Do not merge products in a manner that destroys expiration information.

Avoid negative stock.

Preserve purchase history independently from remaining quantities.

## 14.3 Shopping List

Support:

- Manual product insertion.
- Low-stock suggestions.
- Estimated purchase costs when reliable price history exists.
- Required quantities.
- Purchased status.
- Transfer to inventory after confirmation.
- Refrigeration and storage requirements.

Shopping suggestions must consider relevant scheduling constraints.

A refrigerated item cannot be treated as compatible with an extended period away from suitable storage.

## 14.4 Diet

Provide an optional manual diet section.

The user must be able to enable or disable it.

When enabled, allow users to organize a weekly meal plan using their own manually entered foods, recipes and quantities.

Support personal meal categories and scheduling.

Do not generate therapeutic dietary recommendations or prescribe nutritional intake.

## 14.5 Recipes

Support manual creation and management of personal recipes.

Fields should include:

- Recipe name.
- Ingredients.
- Quantities.
- Instructions.
- Preparation time.
- Number of portions.
- Estimated cost.
- Favorites.
- Notes.

Where sufficient information exists, compare required ingredients with available inventory.

Do not assume valid conversions between incompatible measurement units.

Online recipe import is deferred.

## 14.6 Statistics

Provide:

- Monthly food spending.
- Average daily spending.
- Purchase history.
- Product price history.
- Expiring products.
- Consumption history.
- Estimated stock duration.
- Average consumption by product.

Clearly distinguish observed values from estimated values.

When insufficient consumption data exists, display that the estimate is unavailable.

Do not fabricate usage patterns.

---

# 15. HEALTH & MEDICINES

## Requirement H01 — Medicine Inventory

Health & Medicines is a removable default module.

It must reuse the shared Inventory Engine developed for Food & Groceries.

The module is intended to provide a simple household medicine inventory.

Avoid unrelated medical functionality.

Supported fields:

- Medicine name.
- Active ingredient.
- Strength.
- Pharmaceutical form.
- Available units.
- Measurement unit.
- Batch.
- Expiration date.
- Opening date.
- Storage location.
- Notes.

Supported functionality:

- Manual insertion.
- Manual quantity adjustment.
- Editing.
- Deletion.
- Expiration reminders.
- Low-stock reminders.
- Search.
- Filtering.
- Batch management.

The interface must remain straightforward and proportionate to the module's limited purpose.

The module must not provide:

- Medical diagnoses.
- Symptom-based medicine selection.
- Dosage recommendations.
- Prescription recommendations.
- Automated treatment decisions.

Deletion of the module must require confirmation when user data exists.

Once deleted, it must remain absent across application restarts until the user explicitly recreates it through the module creation interface.

---

# 16. PERSONAL FINANCE

## Requirement P01 — Financial Management

Personal Finance is a protected Core Module.

The module must support financial planning, expense management, savings, investments and financial monitoring.

    Personal Finance
    ├── Financial Plan
    ├── Dashboard
    ├── Income
    ├── Fixed Expenses
    ├── Variable Expenses
    ├── Savings
    ├── Investments
    └── Available Budget

## 16.1 First access

On first access, allow the user to enter their monthly net income and choose a financial allocation plan.

Display four square cards in a two-by-two grid.

Each predefined card contains a pie chart representing the relevant allocation.

Initial proposed configurations:

| Plan | Fixed | Variable | Savings and investments |
|---|---:|---:|---:|
| Balanced | 50% | 30% | 20% |
| Growth | 50% | 20% | 30% |
| Accelerated | 40% | 20% | 40% |
| Custom | User-defined | User-defined | User-defined |

These are product configurations rather than individualized financial advice.

The three predefined plans must use consistent category colors.

The Custom plan must initially display a completely gray circle.

Each card must support a reversible interaction revealing a concise explanation of its purpose and allocation.

Provide an accessible alternative to the flipping animation.

Custom allocations must:

- Contain nonnegative values.
- Total exactly 100%.
- Provide meaningful validation.
- Remain editable after initial configuration.

Changing a financial plan must not rewrite historical financial records.

## 16.2 Financial Dashboard

After initial configuration, opening Personal Finance must display the current month's financial situation.

The primary visualization is an interactive pie or doughnut chart.

Categories:

- Fixed Expenses.
- Variable Expenses.
- Investments and allocated savings.
- Available Budget.

Display the current percentages without requiring interaction.

Selecting a chart segment opens the corresponding detailed section.

Provide equivalent accessible controls for users who cannot interact with the chart directly.

Support previous and subsequent months.

Distinguish:

- Planned allocations.
- Actual spending.
- Pending expenses.
- Completed savings.
- Actual investments.
- Available funds.

Handle zero income, negative balances, refunds and overspending correctly.

Never represent a deficit through invalid negative chart segments.

## 16.3 Income

Support:

- Fixed employment income.
- Variable employment income.
- Bonuses.
- Other income.
- Gross income.
- Net income.
- Taxes withheld.
- Pension contributions.
- Payment date.
- Currency.
- Relevant supporting documents.

Keep taxable gross income distinct from disposable net income.

Support multiple income sources.

## 16.4 Fixed Expenses

Support:

- Name.
- Category.
- Amount.
- Currency.
- Payment date.
- Recurrence.
- Frequency.
- Payment status.
- Notes.

Provide create, edit and delete operations.

Support recurring expenses while preventing duplicated occurrences.

Distinguish paid expenses from pending commitments.

## 16.5 Variable Expenses

Support manual expense registration and categorization.

Initial configurable categories may include:

- Groceries.
- Restaurants.
- Entertainment.
- Shopping.
- Transport.
- Personal care.
- Other.

Allow user-defined categories.

Grocery purchase totals must be obtained through the approved cross-module read mechanism.

A receipt containing multiple products must contribute its actual total once.

Where an expense is owned by another module, provide navigation to the owning record for modifications.

## 16.6 Savings

Maintain a distinction between money set aside and money invested.

Support:

- Available savings.
- Emergency reserves.
- Saving goals.
- Contributions.
- Withdrawals.
- Historical balances.

A bank transfer between accounts owned by the user must not automatically become an expense or investment return.

## 16.7 Investments

The investment screen must show two prominent values in the upper-right area:

- Amount set aside during the current month.
- Total accumulated net contributions.

The main screen must display the user's holdings and their performance.

For each holding, display relevant information such as:

- Investment name.
- Asset category.
- Account classification.
- Initial purchase date.
- Currency.
- Invested capital.
- Quantity.
- Cost basis.
- Monthly additions.
- Withdrawals.
- Latest market valuation.
- Valuation date.
- Dividends.
- Fees.
- Absolute gain or loss.
- Percentage gain or loss.
- Historical valuations.

Each holding must include an edit action represented by a pencil and a delete action represented by a trash icon, with accessible labels.

Historical investment valuations must initially be entered manually.

Changes in invested capital must remain separate from market performance.

A deposit must never be treated as an investment gain.

Explain the performance calculation being used and distinguish simple gain calculations from advanced return methodologies.

Time-weighted returns, money-weighted returns and automatic market quotations may be introduced in later releases.

## 16.8 Available Budget

Selecting the budget segment must provide:

- Remaining monthly funds.
- Outstanding fixed expenses.
- Outstanding savings commitments.
- Actual spendable funds.
- Remaining days in the month.
- Estimated daily available budget.

Avoid counting the same financial commitment more than once.

## 16.9 Financial precision

For currency amounts, use exact minor units with an associated currency code.

For example, 4,500.00 DKK corresponds to 450,000 øre.

Do not use binary floating-point values as the authoritative storage representation for monetary balances.

Use controlled decimal arithmetic for fractional asset units, exchange rates and financial calculations.

Define explicit rounding rules.

Never aggregate different currencies into a single monetary total without a recorded and applicable exchange-rate basis.

Support the future addition of multiple currencies without rewriting the core financial engine.

---

# 17. DOCUMENTS & ADMINISTRATION

## Requirement D01 — Document Management

Documents & Administration is a protected Core Module.

Its purpose is to provide a secure personal document archive, administrative tracking and fiscal organization.

    Documents & Administration
    ├── Personal Documents
    ├── Financial Documents
    ├── Administrative Tasks
    ├── Expirations
    └── Tax Management

## 17.1 Document categories

ID Card is the only permanent document category.

Its category must remain available and cannot be deleted.

The user may:

- Add an ID Card.
- Replace an ID Card.
- Update its information.
- Remove its attachment.
- Mark it as lost.
- Mark it as expired.

The actual upload of an identification document remains optional.

All other document categories and records must be removable.

Optional examples include:

- Passport.
- Driving Licence.
- Health Insurance Card.
- CPR documentation.
- Residence Certificate.
- Employment Contract.
- Rental Contract.
- Insurance documentation.
- Educational certificates.
- User-defined documents.

## 17.2 Document archive

Provide a browsable, searchable and chronologically organized document archive.

Support photographs and PDF files.

Document fields:

- Name.
- Category.
- Attachment.
- Creation date.
- Issue date.
- Expiration date.
- Issuing authority.
- Status.
- Physical location.
- Binder reference.
- Page number.
- Notes.

Avoid unnecessary collection of identification numbers.

Make document retrieval efficient and predictable.

The objective is to locate either a digital document or its corresponding physical copy with minimal effort.

## 17.3 Document lifecycle

Supported statuses:

- Valid.
- Expiring.
- Expired.
- Lost.
- Replaced.
- Archived.

When a document is marked as lost:

1. Remove it from the active document list.
2. Offer explicit deletion of the associated copy.
3. Explain the effect of deleting the copy.
4. Propose a replacement-related administrative activity.
5. Allow the user to confirm the proposed activity.
6. Send the confirmed request to Schedule Management.
7. Allow insertion of the replacement document.

Do not create duplicate activities when the procedure is repeated.

Do not claim that a government appointment has been officially booked unless an actual authorized integration confirms it.

## 17.4 Financial documents

Support:

- Salary slips.
- Tax assessments.
- Employment contracts.
- Invoices.
- Receipts.
- Bank documentation.
- Investment statements.
- Pension documentation.
- Potentially deductible expenses.

Allow association with fiscal years and relevant categories.

Preserve the distinction between uploading an invoice and establishing its eligibility for a tax deduction.

---

# 18. DANISH TAX MANAGEMENT

## Requirement T01 — Tax Organization and Forecasting

The initial tax jurisdiction is Denmark.

Develop the system so that fiscal rules can be versioned independently from the application interface.

The architecture must distinguish:

- Forskudsopgørelse — preliminary income assessment.
- Årsopgørelse — annual tax assessment.

The tax system must progressively support:

- Fixed gross employment income.
- Variable gross employment income.
- Bonuses.
- Income received to date.
- Taxes already withheld.
- Pension contributions.
- Eligible deductions.
- Transport-related information.
- Investment income.
- Relevant financial documents.
- Fiscal-year-specific rules.

## 18.1 Salary forecasting

Support employees receiving both fixed and variable compensation.

Produce three clearly identified scenarios:

- Conservative.
- Expected.
- Optimistic.

Calculate projected annual gross income using actual income already received and projected future payments.

Prevent double counting of bonuses or salary already included in historical totals.

Compare projected income with the user's recorded preliminary assessment.

Identify material differences requiring review.

## 18.2 Fiscal rules

The fiscal engine must support:

    Tax Engine
    └── Denmark
        ├── 2026
        ├── 2027
        └── Future tax years

Each implemented rule must include:

- Official source.
- Jurisdiction.
- Fiscal year.
- Effective dates.
- Eligibility conditions.
- Applicable parameters.
- Calculation methodology.
- Verification examples.
- Regression tests.
- Last verification date.

Before implementing actual Danish tax calculations, consult current official Danish tax authority documentation.

Do not invent tax thresholds, deduction limits, rates, eligibility rules or reporting fields.

Do not assume that all financial instruments share the same tax treatment.

Keep account types, realized gains, unrealized gains, dividends and relevant tax classifications distinct.

## 18.3 Schedule integration

Where appropriate, use confirmed workplace attendance information from Schedule Management.

Do not automatically count:

- Remote working days.
- Holidays.
- Sick leave.
- Cancelled shifts.
- Planned but unconfirmed office attendance.

Only apply a transport deduction when the relevant conditions have been verified against official rules.

## 18.4 MVP boundaries

The initial release must support tax evidence organization and annual income projections.

Advanced tax settlement calculations require a separately verified implementation.

Until enough verified information exists:

- Display supported projections.
- Identify missing information.
- Explain relevant assumptions.
- Flag areas requiring review.

Do not fabricate exact outstanding taxes, refunds or annual settlement results.

Do not automatically submit information to tax authorities.

The calculation engine must distinguish verified rules, user-entered information and estimates.

---

# 19. SCHEDULE MANAGEMENT

## Requirement S01 — Personal Scheduling

Schedule Management is a protected Core Module.

It is responsible for organizing the user's time, activities, recurring responsibilities and household requirements.

    Schedule Management
    ├── Calendar
    ├── Activities
    ├── Locations
    ├── Routines
    ├── Wardrobe Management
    ├── Laundry Forecast
    ├── Smart Scheduling
    └── Notifications

## 19.1 Calendar

Provide:

- Daily view.
- Weekly view.
- Monthly view.
- Recurring activities.
- Manual scheduling.
- Activity editing.
- Activity deletion.
- Conflict detection.
- Configurable reminders.

Preserve correct local times across daylight-saving transitions.

Handle time-zone changes deliberately.

Distinguish between:

- Planned activities.
- Completed activities.
- Cancelled activities.
- Skipped activities.

## 19.2 Activity properties

Each activity should support:

- Name.
- Category.
- Date.
- Start time.
- End time.
- Duration.
- Recurrence.
- Location.
- Priority.
- Flexibility.
- Preparation time.
- Required equipment.
- Clothing profile.
- Notes.

The user must retain control over activity priorities and flexibility.

## 19.3 Locations

Support recurring locations such as:

- Home.
- Office.
- Gym.
- Supermarket.
- Pharmacy.
- Administrative offices.
- Custom locations.

Initially support manually configured travel times.

Travel duration must be considered between consecutive activities.

Missing travel data must never silently become zero.

Future navigation integrations must remain optional.

## 19.4 Scheduling Engine

Implement a deterministic constraints-based scheduling system.

The scheduling engine must evaluate:

- Available time.
- Activity duration.
- Preparation time.
- Travel time.
- Geographic compatibility.
- Deadlines.
- Priority.
- User preferences.
- Required equipment.
- Storage requirements.
- Activity flexibility.

### Hard constraints

The system must reject proposals violating:

- Locked activities.
- Existing incompatible commitments.
- Insufficient travel time.
- Insufficient duration.
- Mandatory deadlines.
- Required refrigeration or storage.
- Known location availability.

### Soft constraints

Among feasible options, prefer:

- Reduced additional travel.
- Preservation of existing routines.
- Reduced inconvenience.
- Efficient grouping of compatible errands.
- Reduced disruption to high-priority activities.
- User-defined preferences.

### Scheduling procedure

1. Identify an outstanding requirement.
2. Establish its duration, deadline and prerequisites.
3. Generate candidate time intervals.
4. Evaluate travel to and from the candidate activity.
5. Eliminate incompatible intervals.
6. Rank feasible alternatives.
7. Present the best available suggestions.
8. Explain the relevant reasoning in concise user-facing language.
9. Request confirmation before modifying activities.

If no valid solution exists, state the scheduling conflict clearly.

Do not invent a feasible schedule.

Do not automatically move existing activities without explicit user authorization.

## 19.5 Grocery scheduling

Schedule Management must be able to consume relevant grocery requirements from Food & Groceries.

Example:

The user needs to purchase refrigerated food.

The user has work followed by a gym session.

No suitable refrigerated storage is available during the gym session.

The scheduling engine must reject shopping before the gym and evaluate opportunities after training or before a suitable storage stop.

If every available option is incompatible, propose a change to an explicitly flexible activity.

The user must approve the change.

## 19.6 Wardrobe Management

Support manual registration of available clothing.

Examples:

- T-shirts.
- Shirts.
- Trousers.
- Sportswear.
- Underwear.
- Socks.
- Custom items.

Support configurable clothing profiles:

- Formal.
- Business Casual.
- Casual.
- Sportswear.
- Work from Home.
- Custom.

Each profile must define relevant clothing requirements and configurable usage assumptions.

Allow the user to configure:

- Number of clean items.
- Expected wears before washing.
- Washing duration.
- Drying duration.
- Clothing requirements by activity.
- Available laundry windows.

## 19.7 Laundry Forecast

Estimate future clothing availability using:

- Current clean inventory.
- Planned activities.
- Clothing profiles.
- Expected usage.
- Washing time.
- Drying time.

Distinguish estimated usage from confirmed consumption.

A planned activity may affect a forecast without permanently decrementing actual available clothing.

Allow corrections and skipped activities.

When an approaching shortage is identified, evaluate suitable laundry opportunities.

Avoid unreasonable travel recommendations.

Example:

The user works at Office A, lives at Home B and trains at Gym C.

The gap between work and training is 45 minutes.

Travel from Office A to Home B requires 35 minutes.

Travel from Home B to Gym C requires 30 minutes.

The scheduling engine must reject a laundry session during that gap.

It should prioritize a later feasible period when the user is already at home.

## 19.8 Notifications

Support configurable local notifications for:

- Upcoming activities.
- Administrative deadlines.
- Expiring documents.
- Expiring products.
- Low inventory.
- Laundry requirements.
- Relevant financial deadlines.

Recalculate notification requirements when underlying information changes.

Remove obsolete notifications.

Avoid excessive reminders and repeated notifications for the same unresolved event.

Hide sensitive information from notification previews by default.

Respect denied notification permissions.

Do not rely on unrestricted background execution.

---

# 20. USER INTERFACE AND USER EXPERIENCE

Develop an original, premium-quality, contemporary mobile interface appropriate for a modern personal management application.

The visual design must feel intentional, coherent and professional.

Avoid generic dashboard templates, excessive visual decoration and interfaces commonly associated with hastily generated applications.

## 20.1 Design principles

- Mobile-first.
- Clear visual hierarchy.
- Consistent typography.
- Consistent spacing.
- Touch-friendly interactions.
- Accessible contrast.
- Meaningful animations.
- Responsive layouts.
- Predictable navigation.
- Minimal cognitive workload.
- Light and dark themes.
- Clear feedback after important actions.

## 20.2 Design System

Create a reusable design system including:

- Color tokens.
- Typography tokens.
- Spacing tokens.
- Shape definitions.
- Elevation rules.
- Iconography.
- Buttons.
- Cards.
- Input fields.
- Selection controls.
- Dialogs.
- Context menus.
- Charts.
- Navigation components.
- Empty states.
- Loading states.
- Error states.
- Success feedback.

Avoid hardcoded visual values scattered throughout feature implementations.

Do not overengineer the design system before representative screens exist.

## 20.3 Accessibility

Provide:

- Appropriate touch target sizes.
- Screen-reader labels.
- Dynamic text scaling.
- Meaningful focus order.
- Reduced-motion compatibility.
- Accessible chart alternatives.
- Clear validation messages.

Information must remain understandable without relying exclusively on color.

## 20.4 Interaction quality

Reduce the number of actions necessary to complete common tasks.

Prioritize:

- Adding a purchase.
- Registering an expense.
- Checking a document.
- Updating an inventory.
- Creating an activity.
- Confirming a suggestion.

Do not introduce decorative text, placeholder statistics or irrelevant dashboard elements.

Use synthetic data only in previews, development environments and tests.

Production screens must display the actual user's information or an appropriate empty state.

---

# 21. CYBERSECURITY AND PRIVACY

Security must be treated as a fundamental architectural requirement.

Use current OWASP MASVS and relevant MASTG guidance as references for mobile application security.

Verify official documentation before selecting security-critical implementations.

## 21.1 Threat model

Create a documented threat model covering:

- Lost devices.
- Stolen devices.
- Unauthorized local access.
- Exposure of backups.
- Sensitive information in logs.
- Sensitive information in notifications.
- Malicious or malformed imported files.
- Unintended disclosure through screenshots and previews.
- Database corruption.
- Unauthorized external communication.
- Supply-chain risks.

Document assets, trust boundaries, relevant threats, mitigations and residual risks.

## 21.2 Database protection

Implement verified database encryption using a maintained and appropriate solution.

Validate:

- Encryption at rest.
- Correct key management.
- Successful reopening after restart.
- Rejection of incorrect keys.
- Migration behavior.
- Protection of relevant temporary and auxiliary database files.
- Recovery behavior.

Never store encryption keys directly in the application source code.

Never use hardcoded default passwords.

Never introduce a hidden plaintext production fallback.

## 21.3 Key management

Use appropriate platform-provided mechanisms:

- Android Keystore.
- Apple Keychain.

Use hardware-backed protection when available and appropriate.

Clearly distinguish local storage protection from portable backup recovery.

## 21.4 Document security

Protect:

- Original document attachments.
- Imported photographs.
- PDF files.
- Thumbnails.
- Temporary files.
- Cached previews.
- Exported content.

Prefer direct capture into protected application storage without unnecessary copies in the public photo gallery.

Implement appropriate protection for application-switcher previews.

Require suitable authentication for sensitive areas.

## 21.5 Authentication and session management

Support appropriate integration with:

- Device authentication.
- Biometric authentication.
- Device credentials.
- Configurable application locking.
- Automatic locking after inactivity.

Handle biometric cancellation, unavailable authentication methods and changed device credentials safely.

## 21.6 Logging

Prevent sensitive data from appearing in:

- Debug logs.
- Production logs.
- Error reports.
- Crash reports.
- Analytics events.
- Test output.
- Continuous integration artifacts.

Avoid unnecessary third-party analytics.

## 21.7 Dependency security

Implement, where supported:

- Dependency version management.
- Dependency verification.
- Vulnerability scanning.
- Secret detection.
- Static analysis.
- Reproducible build configuration.
- Least-privilege CI permissions.
- Pinned external GitHub Actions.

Avoid unnecessary libraries and inspect the maintenance status of critical dependencies.

## 21.8 Privacy and distribution

Document relevant privacy considerations for a potential European public release.

Prepare an inventory of:

- Stored data.
- Data purposes.
- Retention behavior.
- Local deletion behavior.
- Export behavior.
- Platform permissions.
- External services.
- Third-party SDKs.

Do not claim formal GDPR compliance, MASVS certification or independent security approval without appropriate verification.

---

# 22. BACKUP AND DISASTER RECOVERY

Encrypted backup and recovery are essential initial requirements.

The application must not expose users to irreversible loss of all information solely because a device is replaced.

Support:

- Manual encrypted backup export.
- Independent recovery credentials.
- Restoration on a fresh installation.
- Restoration on a different device.
- Backup format versioning.
- Database schema compatibility.
- Recovery of document attachments.
- Validation before replacement.
- Safe handling of interrupted restores.
- Clear confirmation before destructive replacement.

Use established, maintained cryptographic libraries and authenticated encryption.

Do not design custom cryptographic algorithms.

Do not export unprotected device-bound keys.

Validate imported backup contents before modifying the live database.

A corrupted, incomplete, malicious or incorrectly authenticated backup must leave existing application data unchanged.

Prevent invalid archive paths and unreasonable file sizes.

Document the consequences of losing recovery credentials.

Test restoration using a clean application installation with different device-bound keys.

Verify actual recovered content and relationships, including attachments.

A successful export alone does not demonstrate a working backup system.

---

# 23. PERFORMANCE AND EFFICIENCY

Establish measurable performance objectives.

Initial engineering targets:

| Operation | Target |
|---|---:|
| Cold application launch | Under 2 seconds |
| Opening a loaded module | Under 150 ms |
| Registering a local expense | Under 100 ms |
| Inventory search | Under 100 ms |
| Financial dashboard calculation | Under 300 ms |
| Weekly schedule recalculation | Under 500 ms |
| Normal interface animations | 60 fps or better where supported |

These are initial engineering targets requiring measurement.

Do not report them as achieved without profiling evidence.

Use representative synthetic datasets.

Measure release builds on documented reference devices.

Record:

- Device model.
- Operating system.
- Build configuration.
- Dataset size.
- Measurement method.
- Timing boundaries.
- Sample size.
- Relevant percentiles.
- Observed results.

Keep expensive work off the UI thread.

Avoid:

- Unbounded database queries.
- Unnecessary recomposition.
- Redundant calculations.
- Excessive memory allocation.
- Unnecessary network requests.
- Continuous background polling.
- Excessive battery consumption.

Use profiling evidence before introducing complex performance optimizations.

---

# 24. TESTING AND QUALITY ASSURANCE

Build a comprehensive verification strategy.

## 24.1 Unit tests

Cover:

- Domain rules.
- Financial calculations.
- Inventory movements.
- Batch handling.
- Scheduling constraints.
- Expiration calculations.
- Module limits.
- Validation.
- Recurrence generation.
- Tax projections.

## 24.2 Integration tests

Cover:

- Database persistence.
- Database migrations.
- Cross-module communication.
- Purchase reconciliation.
- Document management.
- Notification generation.
- Encrypted storage.
- Backup and recovery.

## 24.3 UI tests

Verify:

- Navigation.
- Workspace interactions.
- Module creation.
- Protected module behavior.
- Financial plan selection.
- Chart interactions.
- Forms.
- Validation messages.
- Empty states.
- Deletion confirmation.
- Accessibility.

## 24.4 Regression tests

Every corrected defect should receive an appropriate regression test where practical.

Do not remove failing tests merely to restore a successful build.

Do not weaken meaningful assertions to accommodate incorrect implementations.

## 24.5 Security tests

Verify relevant security controls using synthetic application data.

Include defensive validation of:

- Authentication boundaries.
- Incorrect recovery credentials.
- Corrupted backup handling.
- Sensitive logging exclusions.
- Secure file handling.
- Database protection.
- Permission denial.
- Locked application states.

## 24.6 Testing environment

Use:

- Deterministic clocks.
- Explicit time zones.
- Explicit currencies.
- Synthetic records.
- Repeatable fixtures.
- Isolated test databases.

Mock external dependencies where appropriate.

Do not mock the core behavior that the test is intended to validate.

---

# 25. MANDATORY ACCEPTANCE SCENARIOS

The following cases represent minimum behavioral acceptance requirements.

Implement executable tests wherever technically feasible.

## Scenario 01 — Module lifecycle

Given a fresh installation, exactly five modules are present.

When the user renames a protected module and attempts to delete it, deletion must remain prohibited.

When Health & Medicines is deleted and the application restarts, the module must remain absent.

When the user recreates it through the plus button, it must return with the appropriate template.

## Scenario 02 — Maximum module count

Given nine active modules in a controlled test fixture, attempt two concurrent creation operations.

The final number of active modules must never exceed ten.

## Scenario 03 — Grocery purchase consistency

Given a grocery receipt containing:

- Product A — 120 DKK.
- Product B — 230 DKK.

The total financial impact must equal 350 DKK.

After restarting the application, retrying synchronization of the local projection or consuming a purchased product, the total must remain 350 DKK.

After correcting Product B to 180 DKK, the total becomes 300 DKK.

After deleting the originating receipt, its contribution must become zero.

Personal Finance must not directly modify the original Food record.

## Scenario 04 — Inventory batches

Given two batches of the same product with different expiration dates, modifying one batch must leave the other unchanged.

The application must retain both expiration dates and prevent negative quantities.

## Scenario 05 — Financial dashboard

Given:

- Monthly income of 20,000 DKK.
- Fixed expenses of 8,000 DKK.
- Variable expenses of 3,000 DKK.
- Allocated savings and investments of 4,000 DKK.

The expected result is:

- Fixed expenses — 40%.
- Variable expenses — 15%.
- Savings and investments — 20%.
- Available budget — 25%.
- Remaining funds — 5,000 DKK.

## Scenario 06 — Overspending

Given monthly income of 20,000 DKK and actual spending of 21,000 DKK, the application must display a deficit of 1,000 DKK.

The chart must remain mathematically and visually valid.

## Scenario 07 — Investment performance

Given an investment portfolio worth 5,000 DKK, an additional contribution of 1,000 DKK and a final market value of 6,000 DKK, with no other financial flows, the market gain must equal zero.

The contribution must not be interpreted as positive performance.

## Scenario 08 — Refrigerated groceries

Given a working day followed by a gym session, no appropriate refrigerated storage and a grocery list containing refrigerated products, the scheduling engine must reject an incompatible pre-training shopping slot.

It must prefer a feasible shopping opportunity before returning home.

## Scenario 09 — Geographic incompatibility

Given:

- Available gap of 45 minutes.
- Office-to-home travel of 35 minutes.
- Home-to-gym travel of 30 minutes.

The scheduling engine must reject a laundry activity at home during that gap, even before accounting for washing duration.

## Scenario 10 — Clothing forecast

Given two available clean shirts and three upcoming confirmed one-shirt workdays, the application must identify the approaching shortage.

It must suggest a feasible laundry opportunity accounting for washing and drying.

Cancelling a workday must update the forecast without double-counting clothing consumption.

## Scenario 11 — Lost identification document

When a user marks an ID Card as lost twice:

- The application must not create duplicate replacement activities.
- The calendar must remain unchanged before confirmation.
- The required ID Card category must remain available.
- Removing the attachment must not remove the protected category.

## Scenario 12 — Salary forecasting

Given:

- Income already earned during six months of 150,000 DKK, including received bonuses.
- Six remaining months.
- Expected monthly fixed gross salary of 20,000 DKK.
- Expected monthly variable compensation of 2,000 DKK.

Projected annual gross income must equal 282,000 DKK.

No exact tax settlement may be displayed without the necessary verified fiscal rules and inputs.

## Scenario 13 — Encrypted recovery

Create synthetic records and an encrypted document.

Export an encrypted backup.

Restore it into a clean installation with independent device-bound keys.

Verify record contents, relationships and document integrity.

Incorrect credentials, a modified archive and an unsupported backup version must leave existing data unchanged.

## Scenario 14 — Prompt archiving

Submit a marked synthetic prompt.

Verify:

- Exactly one corresponding archive entry.
- Correct chronological identifier.
- Original safe content preserved.
- Working README index link.
- No unrelated session data.
- No duplicate entry after retry.
- No entry created for an unmarked prompt.

## Scenario 15 — Offline functionality

Disable network connectivity.

Verify that the user can:

- Open NOMIA.
- Access the Workspace.
- Register food products.
- Add an expense.
- Retrieve a stored document.
- Create an activity.
- Review inventory.
- Calculate supported financial summaries.
- Receive previously scheduled local reminders when permitted.

---

# 26. REPOSITORY STRUCTURE

Use the following as the proposed organizational structure.

Adapt it where necessary to follow current Kotlin Multiplatform conventions and reduce unnecessary complexity.

    NOMIA/
    │
    ├── .github/
    │   └── workflows/
    │
    ├── .claude/
    │   ├── skills/
    │   ├── agents/
    │   ├── hooks/
    │   └── settings.json
    │
    ├── androidApp/
    ├── iosApp/
    │
    ├── shared/
    │   ├── core/
    │   │   ├── database/
    │   │   ├── security/
    │   │   ├── backup/
    │   │   ├── design-system/
    │   │   └── common/
    │   │
    │   ├── engines/
    │   │   ├── inventory/
    │   │   ├── finance/
    │   │   ├── scheduling/
    │   │   ├── taxation/
    │   │   └── rules/
    │   │
    │   └── features/
    │       ├── workspace/
    │       ├── food/
    │       ├── finance/
    │       ├── documents/
    │       ├── schedule/
    │       ├── health/
    │       └── settings/
    │
    ├── Prompts/
    │   ├── README.md
    │   └── 0001-project-foundation.md
    │
    ├── docs/
    │   ├── architecture/
    │   ├── decisions/
    │   ├── requirements/
    │   ├── security/
    │   ├── testing/
    │   ├── roadmap/
    │   └── progress.md
    │
    ├── gradle/
    ├── intent.md
    ├── CLAUDE.md
    ├── README.md
    ├── SECURITY.md
    ├── CONTRIBUTING.md
    ├── CHANGELOG.md
    ├── .gitignore
    └── build configuration

Do not create empty directories or unnecessary modules solely to visually reproduce this structure.

Create components when they have an actual responsibility.

Keep tests close to the relevant implementation using appropriate source sets.

---

# 27. GITHUB DOCUMENTATION QUALITY

The public repository must communicate the project's engineering decisions clearly and professionally.

The root README.md should progressively contain:

1. Project introduction.
2. Product vision.
3. Current implementation status.
4. Supported platforms.
5. Core functionality.
6. Application architecture.
7. Technology stack.
8. Security and privacy.
9. Local setup instructions.
10. Build instructions.
11. Testing instructions.
12. Development methodology.
13. Prompt archive.
14. Architectural decisions.
15. Roadmap.
16. Known limitations.
17. Contribution guidelines.
18. License information, when established.

Include screenshots only when they represent actual implemented application screens.

Clearly label prototypes and design concepts.

Do not create misleading badges, invented test coverage, fictitious benchmarks, fabricated development history or unsupported security claims.

Keep documentation readable, visually organized and technically informative.

Use diagrams where they materially improve understanding.

Avoid excessive badges, decorative elements and generic marketing language.

Do not select or publish a legal software license without an appropriate decision from the project owner.

---

# 28. CONTINUOUS INTEGRATION

Implement a maintainable GitHub Actions configuration appropriate for the actual project.

The CI pipeline should progressively include:

- Dependency verification.
- Kotlin compilation.
- Android compilation.
- iOS compilation through an appropriate macOS environment.
- Unit tests.
- Integration tests.
- Database migration tests.
- Static analysis.
- Formatting validation.
- Secret detection.
- Prompt archive integrity checks.

Use least-privilege permissions.

Avoid exposing secrets to untrusted pull request workflows.

Pin third-party actions appropriately.

Separate fast feedback checks from resource-intensive platform checks where useful.

Do not introduce paid infrastructure without authorization.

Do not mark unexecuted workflows as successful.

---

# 29. IMPLEMENTATION ROADMAP

Develop NOMIA incrementally, prioritizing the highest-risk architectural assumptions.

## Phase 0 — Repository assessment

- Inspect the repository.
- Verify the development environment.
- Identify installed tools.
- Validate the proposed architecture.
- Identify missing prerequisites.
- Establish the implementation plan.

## Phase 1 — Engineering foundation

- Archive the initial master prompt.
- Create CLAUDE.md.
- Create intent.md.
- Establish requirements traceability.
- Establish architectural decision records.
- Configure essential project tooling.
- Establish the initial KMP project.
- Verify the build configuration.

## Phase 2 — Technical proof of feasibility

Develop a small working implementation demonstrating:

- A shared mobile interface.
- Android compilation.
- iOS compilation where the required environment exists.
- Local persistence.
- Encrypted database functionality.
- Secure document storage.
- A synthetic grocery purchase.
- A read-only financial projection.
- Backup and restoration.
- Cross-module write isolation.

Test the highest-risk integrations early.

Do not invest substantial effort in secondary UI features before validating fundamental persistence and recovery assumptions.

## Phase 3 — Security and persistence

- Complete the database foundation.
- Establish migrations.
- Implement secure key management.
- Implement document encryption.
- Implement application authentication.
- Implement encrypted backup and recovery.
- Verify data ownership boundaries.

## Phase 4 — Design System and Workspace

- Design tokens.
- Shared components.
- Navigation.
- Workspace.
- Module management.
- Protected module behavior.
- Theme support.
- Accessibility.

## Phase 5 — Inventory Engine

- Products.
- Batches.
- Stock movements.
- Consumption.
- Purchases.
- Expiration tracking.
- Food & Groceries.
- Health & Medicines.
- Shopping List.
- Recipes.
- Optional diet organization.
- Inventory analytics.

## Phase 6 — Financial Engine

- Income.
- Budget plans.
- Interactive financial dashboard.
- Fixed expenses.
- Variable expenses.
- Grocery reconciliation.
- Savings.
- Investments.
- Manual valuations.
- Financial history.

## Phase 7 — Schedule Management

- Calendar.
- Locations.
- Activities.
- Recurrences.
- Travel constraints.
- Scheduling suggestions.
- Grocery compatibility.
- Wardrobe.
- Laundry forecasts.
- Local notifications.

## Phase 8 — Documents & Administration

- Secure document archive.
- Physical document references.
- Document lifecycle.
- Administrative reminders.
- Replacement activity proposals.
- Financial document organization.
- Fiscal evidence ledger.

## Phase 9 — Tax foundations

- Gross income records.
- Variable compensation scenarios.
- Preliminary annual projections.
- Confirmed attendance information.
- Missing information detection.
- Versioned rule architecture.

Defer unsupported tax settlement calculations until the corresponding rules are verified.

## Phase 10 — Final verification

- End-to-end tests.
- Cross-module integration.
- Performance profiling.
- Security verification.
- Backup recovery verification.
- Accessibility review.
- Real-device validation.
- Documentation review.
- Review of all acceptance scenarios.

## Future releases

- Custom Modules.
- Advanced Danish tax simulation.
- Additional tax jurisdictions.
- Online recipe import.
- Optional encrypted cloud backup.
- Cross-device synchronization.
- Automatic market quotations.
- Advanced portfolio performance.
- Live navigation integration.

---

# 30. DEFINITION OF DONE

A development phase may be considered complete only when its applicable requirements have been satisfied and verified.

The following conditions must be evaluated:

- Required functionality is implemented.
- Relevant build targets compile successfully.
- Relevant automated tests pass.
- Critical integration paths are validated.
- Data integrity is preserved.
- Security requirements are addressed.
- Known regressions have been investigated.
- Error states are handled.
- Relevant accessibility requirements are satisfied.
- No sensitive information has been introduced.
- Documentation reflects actual behavior.
- Relevant architectural decisions are recorded.
- The prompt archive is updated when required.
- Remaining limitations are explicitly identified.

Use the following status classifications:

**PLANNED**

The requirement has been documented but implementation has not started.

**IN PROGRESS**

The requirement is actively being developed.

**IMPLEMENTED — UNVERIFIED**

Code exists but the necessary verification remains incomplete.

**BLOCKED**

A genuine technical or environmental dependency prevents completion.

**VERIFIED**

The required behavior has been demonstrated through appropriate evidence.

**DEFERRED**

The functionality has been explicitly assigned to a future release.

Never represent IMPLEMENTED — UNVERIFIED as VERIFIED.

Maintain an evidence matrix containing:

| Requirement | Expected behavior | Verification method | Platform | Result | Status |
|---|---|---|---|---|---|

Keep product functionality, development automation and security verification distinguishable.

---

# 31. AUTONOMY AND PROBLEM RESOLUTION

Proceed independently through authorized implementation activities.

Do not repeatedly ask for confirmation regarding ordinary technical decisions that can be resolved through repository inspection, documentation or established engineering practice.

When encountering a problem:

1. Reproduce the issue.
2. Identify the underlying cause.
3. Inspect the relevant implementation.
4. Consult primary documentation where necessary.
5. Evaluate appropriate alternatives.
6. Apply the smallest correct solution.
7. Verify the result.
8. Add regression coverage where appropriate.

If a dependency is incompatible, investigate compatibility before replacing it.

If a platform environment is unavailable, continue implementing and verifying independent components.

If an iOS environment is unavailable, clearly record the remaining iOS verification requirements.

If a decision affects irreversible data changes, external publication, paid infrastructure, fundamental product scope or significant security trade-offs, explain the situation and request the necessary authorization.

Do not silently change the product requirements to overcome a technical difficulty.

Never use time pressure as justification for knowingly incorrect implementations.

---

# 32. COMPLETION REPORTING

At the end of each meaningful milestone, communicate the following information in concise Italian.

## Implementation completed

Describe what was actually implemented.

## Files affected

Identify the principal files and components created or modified.

## Architectural decisions

Explain consequential choices and their justification.

## Verification

Report:

- Commands executed.
- Tests executed.
- Build results.
- Platforms verified.
- Relevant observed behavior.
- Failed checks.

## Security

Identify the controls implemented and remaining security limitations.

## Known limitations

Distinguish unsupported behavior, unverified functionality and external dependencies.

## Progress

Update the requirement evidence matrix and development progress record.

## Next step

Identify the next executable development activity.

Do not provide generic progress percentages without a measurable basis.

Do not report success based solely on generated source code.

---

# 33. FINAL EXECUTION DIRECTIVE

Read this complete prompt before beginning implementation.

Treat it as the foundational development contract for NOMIA.

Preserve its Golden Rule throughout every subsequent development session.

Begin immediately with a read-only assessment of the existing repository, development environment, architectural constraints and highest-risk technical dependencies.

Produce a concise risk-ordered implementation plan.

At the first permitted editing opportunity:

1. Archive this entire prompt according to the Prompt Archiving Protocol.
2. Create the persistent CLAUDE.md instructions.
3. Document the product intent.
4. Establish requirement identifiers and acceptance criteria.
5. Establish the initial architecture and decision records.
6. Configure appropriate development tooling.
7. Begin the technical proof of feasibility.
8. Execute the necessary verification procedures.

Continue through the implementation roadmap in dependency order while preserving verified progress.

Do not stop after generating documentation when executable implementation work remains possible and authorized.

Do not attempt to complete the entire application through one uncontrolled generation of source code.

Maintain the ability to resume development reliably across multiple sessions.

Before concluding any development phase, independently inspect its implementation against the original requirements and the Golden Rule.

When a better implementation is justified by the actual problem, adopt it and document why.

When a simpler implementation satisfies the requirements equally well, prefer it.

When an implementation is incomplete, acknowledge it.

When a required verification cannot be executed, identify the precise missing prerequisite.

The objective is to deliver an application that is dependable, maintainable, secure, responsive, technically coherent and genuinely useful in everyday life.

**Begin execution now.**
~~~~~~~~

## Related documentation

- [Product intent](../intent.md)
- [Specification](../docs/requirements/spec.md)
- [Architecture](../docs/architecture/overview.md)
- [Threat model](../docs/security/threat-model.md)
- [Roadmap](../docs/roadmap/roadmap.md)

## Related tests

- [Testing strategy](../docs/testing/strategy.md)

## Related architectural decisions

- [ADR 0001–0004](../docs/decisions/README.md)

## Implementation outcome

Phases 0 and 1 are implemented; phase 2 is in progress. Evidence, limitations and open work are maintained only in [progress.md](../docs/progress.md).

The development agent transcribed the original from the conversation; the owner has not yet compared it with the source.
