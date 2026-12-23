# ADR 0001 — Kotlin Multiplatform with few, ownership-based modules

**Context.** One team must deliver the same rules on Android and iOS. The proposed structure lists about fifteen
modules, most of them for later phases.

**Problem.** Share as much correct code as possible, keep module boundaries enforceable, and avoid empty projects.

**Alternatives**

| Option | For | Against |
|---|---|---|
| Two native applications | Best platform integration | Financial and scheduling rules implemented and verified twice |
| One shared module | Simplest build | Boundaries exist only by convention |
| All proposed modules now | Matches the diagram | Empty projects and slower builds |
| **Modules created when they gain a responsibility** | Enforced boundaries at low cost | Structure grows over time |

**Decision.** Kotlin Multiplatform with the modules in the [overview](../architecture/overview.md). Pure modules have
a JVM and an iOS target; Android consumes the JVM variant. Only modules with Android-specific code get an Android
target.

**Versions.** Chosen from the official compatibility tables in December 2026, preferring releases with some months of
use over the newest: Kotlin 2.4.21 (2.5.0 had just been released) and Gradle 9.7.0, the highest version in Kotlin
2.4.2x's supported range. Exact versions are in `gradle/libs.versions.toml`.

**Trade-offs.** Common code cannot use Android or Apple APIs directly. JVM tests are fast but do not replace tests on
devices.

**Security.** Fewer dependencies and one implementation of each rule reduce the surface to review.

**Consequences.** iOS sources are type-checked on Linux, but linking and running iOS code needs macOS.

**Reconsider when** a platform needs behaviour that shared code can only imitate badly, or build times suffer.
