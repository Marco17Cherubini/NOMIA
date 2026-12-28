# ADR 0004 — Read interfaces owned by the consumer, computed on read

**Context.** Finance must include grocery receipts, and later modules need similar information. Every module owns its
data, and a receipt must count exactly once.

**Problem.** Share information without shared write access, duplicates or synchronization errors.

**Alternatives**

| Option | For | Against |
|---|---|---|
| Finance copies purchases on an event | Decoupled | Missed or repeated events cause wrong totals; needs reconciliation |
| Shared repository | Little code | Any module can change any data |
| **Consumer declares a read interface, computed on read** | Nothing to synchronize; minimal access | A query per read |

**Decision.** The consuming module declares the interface and `data` implements it. No derived amounts are stored.

**Justification.** The totals of a month come from an indexed query over few rows. Correcting or deleting a receipt
changes the result immediately, and a duplicate cannot exist.

**Security.** The interface exposes amounts only, not products or stock. Isolation is logical, within one process.

**Trade-offs and consequences.** Finance shows grocery entries but must send the user to Food to change them.
Actions that need another module's cooperation, such as a proposed activity for a lost document, will use an explicit
request that the owning module accepts after the user confirms.

**Reconsider when** measurements show that a projection is too slow on realistic data.
