# Prompt archive

This directory records the prompts that directed the AI-assisted development of
NOMIA. Each entry keeps the literal submission next to its objective, acceptance
criteria, related decisions and verified outcome, so that a requirement can be
traced from request to evidence.

An entry describes what was *requested*. What is actually implemented and verified
is tracked in [docs/progress.md](../docs/progress.md).

## Index

<!-- index:start -->
| ID | Prompt | Submitted | Problem addressed | Decisions | Affected areas | Verification | Status |
|---|---|---|---|---|---|---|---|
| 0001 | [Project foundation and master requirements](0001-project-foundation.md) | 2026-12-23 | Personal management data is spread over many tools; NOMIA needs a verifiable foundation before features are built | ADR 0001–0004 | Whole project | See outcome | PARTIAL |
<!-- index:end -->

Status values: **PENDING** (no verified implementation), **PARTIAL** (some
requirements verified), **COMPLETED** (all requirements verified).

## How entries are created

1. A user prompt containing the activation phrase is detected by a
   `UserPromptSubmit` hook, which only signals the need to archive.
2. The text is checked for sensitive information. A prompt with findings is not
   archived until its author approves a redacted version.
3. `scripts/prompt_archive.py add` assigns the next ID and writes the entry.
   Existing entries are never overwritten; a revision becomes a new, linked entry.
4. `scripts/prompt_archive.py check` validates numbering, hashes, links, required
   sections and this index. The same check runs in continuous integration.

The index above is generated from the entries. After editing an entry's metadata,
run `python3 scripts/prompt_archive.py index`.
