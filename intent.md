# Product intent

## Problem

Running a household means remembering many small things: what is in the fridge, what a month has cost, when a
document expires, when there is time to shop. The information is spread over notes, apps and paper, and keeping it
together takes time and attention.

## Objective

NOMIA minimizes the time people spend organizing their lives. It keeps money, time, food, medicines, documents and
household duties in one private place and lets each area use what another already knows.

The name refers to the Greek *oikonomia*, the management of a household.

**Every feature must answer yes to one question:** does it save more time, attention or effort than it asks for?

## User needs

- Record a purchase or an expense in a few seconds, and only once.
- See what is available, what expires soon and what can still be spent this month.
- Find a document, or the binder that holds the paper copy, without searching.
- Get suggestions for errands that respect travel, opening times and the rest of the day.
- Trust that private information stays private and survives the loss of a phone.

## Boundaries

| In scope for the first release | Excluded |
|---|---|
| Food, finance, documents, schedule and health inventory modules | Medical advice, dosage or diet prescriptions |
| Manual entry, local calculation and local reminders | Financial advice and automatic market quotations |
| Annual income projections and tax evidence for Denmark | Exact tax settlements and submissions to authorities |
| Encrypted storage, backup and restore | Accounts, servers, cloud synchronization, analytics |
| Suggestions the user confirms | Automatic changes to the user's plans |

The complete list of deferred functions is in the [roadmap](docs/roadmap/roadmap.md).

## Constraints

- Native mobile application for Android and iOS; no web view interface.
- Fully usable without a network connection.
- The product contains no artificial intelligence. AI is a development tool only.
- Usable without technical knowledge and with assistive technology.

## Success criteria

- All [acceptance scenarios](docs/requirements/spec.md#acceptance-scenarios) pass on both platforms.
- The performance targets in the specification are met on documented reference devices.
- A person can move to a new phone using only a backup file and its recovery code.
- No readable user data is found in storage, logs, notifications or backups during security verification.
