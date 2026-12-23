#!/usr/bin/env python3
"""Create and validate entries of the public prompt archive (Prompts/).

    prompt_archive.py scan  --source FILE
    prompt_archive.py add   --source FILE --details FILE.json
    prompt_archive.py index
    prompt_archive.py check

Entries are never overwritten. The index is generated from the metadata table of
each entry, so it cannot drift from the archive.
"""

import argparse
import contextlib
import hashlib
import json
import os
import re
import sys
import time
from pathlib import Path

DEFAULT_ARCHIVE = Path(__file__).resolve().parent.parent / "Prompts"
ENTRY_NAME = re.compile(r"^(\d{4})-[a-z0-9]+(?:-[a-z0-9]+)*\.md$")
SLUG = re.compile(r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
FENCE_LINE = re.compile(r"^(~{8,})text$", re.MULTILINE)
INDEX_START, INDEX_END = "<!-- index:start -->", "<!-- index:end -->"
STATUSES = ("PENDING", "PARTIAL", "COMPLETED")

# Metadata shown in each entry's table, in order: (details key, label).
METADATA = (
    ("title", "Title"),
    ("submitted", "Submitted"),
    ("phase", "Development phase"),
    ("problem", "Problem addressed"),
    ("areas", "Affected areas"),
    ("decision_summary", "Decisions"),
    ("verification", "Verification"),
    ("status", "Status"),
)
# Sections before and after the original prompt: (details key, heading).
SECTIONS_BEFORE = (
    ("objective", "Objective"),
    ("requirements", "Relevant functional requirements"),
    ("constraints", "Relevant technical constraints"),
    ("deliverables", "Expected deliverables"),
    ("acceptance", "Acceptance criteria"),
)
SECTIONS_AFTER = (
    ("documentation", "Related documentation"),
    ("tests", "Related tests"),
    ("decisions", "Related architectural decisions"),
    ("outcome", "Implementation outcome"),
)

SENSITIVE = (
    ("private key", re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----")),
    ("certificate", re.compile(r"-----BEGIN CERTIFICATE-----")),
    (
        "access token or API key",
        re.compile(
            r"\b(?:gh[pousr]_[A-Za-z0-9]{20,}|github_pat_\w{20,}|sk-[A-Za-z0-9_-]{16,}"
            r"|AKIA[0-9A-Z]{16}|AIza[0-9A-Za-z_-]{30,}|xox[abprs]-[A-Za-z0-9-]{10,}"
            r"|eyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]+)"
        ),
    ),
    (
        "credential assignment",
        re.compile(
            r"(?i)\b(?:password|passwd|pwd|secret|token|api[_ -]?key)\b[\"']?\s*[:=]\s*[\"']?[^\s\"']{6,}"
        ),
    ),
    ("email address", re.compile(r"\b[\w.+-]+@[\w-]+(?:\.[\w-]+)+\b")),
    ("Danish CPR number", re.compile(r"\b(?:0[1-9]|[12]\d|3[01])(?:0[1-9]|1[0-2])\d{2}[- ]?\d{4}\b")),
    ("Italian tax code", re.compile(r"\b[A-Z]{6}\d{2}[A-EHLMPRST]\d{2}[A-Z]\d{3}[A-Z]\b")),
    ("IBAN", re.compile(r"\b[A-Z]{2}\d{2}(?: ?[A-Z0-9]{4}){3,7}(?: ?[A-Z0-9]{1,3})?\b")),
    ("local user path", re.compile(r"(?:/home/|/Users/|[A-Za-z]:\\Users\\)[^\s/\\<>]+")),
)
CARD_CANDIDATE = re.compile(r"\b\d(?:[ -]?\d){12,18}\b")


class ArchiveError(Exception):
    """A condition that must stop archiving."""


def normalize(text: str) -> str:
    """Unify line endings and drop trailing blank lines; nothing else changes."""
    return text.replace("\r\n", "\n").replace("\r", "\n").rstrip("\n")


def digest(text: str) -> str:
    return hashlib.sha256(normalize(text).encode("utf-8")).hexdigest()


def _passes_luhn(number: str) -> bool:
    digits = [int(char) for char in number if char.isdigit()]
    total = sum(digits[-1::-2])
    total += sum(sum(divmod(2 * digit, 10)) for digit in digits[-2::-2])
    return total % 10 == 0


def find_sensitive(text: str) -> "list[tuple[int, str]]":
    """Return (line number, category) pairs; matched values are never returned."""
    findings = set()
    for number, line in enumerate(text.splitlines(), start=1):
        findings.update((number, name) for name, pattern in SENSITIVE if pattern.search(line))
        if any(_passes_luhn(match.group()) for match in CARD_CANDIDATE.finditer(line)):
            findings.add((number, "payment card number"))
    return sorted(findings)


def fence_for(text: str) -> str:
    longest = max((len(run) for run in re.findall(r"~+", text)), default=0)
    return "~" * max(8, longest + 1)


def entries(archive: Path) -> "list[Path]":
    return sorted(path for path in archive.glob("*.md") if ENTRY_NAME.match(path.name))


def original_prompt(document: str) -> str:
    opening = FENCE_LINE.search(document)
    if not opening:
        raise ArchiveError("original prompt block not found")
    start = opening.end() + 1
    end = document.find(f"\n{opening.group(1)}\n", start)
    if end < 0:
        raise ArchiveError("original prompt block is not closed")
    return document[start:end]


def metadata(document: str) -> "dict[str, str]":
    head = document.split("\n## ", 1)[0]
    return dict(re.findall(r"^\| ([^|]+?) \| (.*?) \|$", head, re.MULTILINE))


def _render_section(heading: str, value) -> str:
    body = "\n".join(f"- {item}" for item in value) if isinstance(value, list) else value
    return f"## {heading}\n\n{body}\n"


def render(prompt_id: str, text: str, details: dict) -> str:
    fence = fence_for(text)
    table = [f"| {label} | {details[key]} |" for key, label in METADATA]
    parts = [
        f"# Prompt {prompt_id} — {details['title']}\n",
        "| Field | Value |\n|---|---|\n"
        + f"| Prompt ID | {prompt_id} |\n"
        + "\n".join(table)
        + f"\n| SHA-256 of the original | `{digest(text)}` |\n",
        *(_render_section(heading, details[key]) for key, heading in SECTIONS_BEFORE),
        "## Original prompt\n\n"
        "The text below is the literal submission. It records requested behaviour, "
        "not verified implementation.\n\n"
        f"{fence}text\n{normalize(text)}\n{fence}\n",
        *(_render_section(heading, details[key]) for key, heading in SECTIONS_AFTER),
    ]
    return "\n".join(parts)


def validate_details(details: dict) -> None:
    keys = [key for key, _ in METADATA + SECTIONS_BEFORE + SECTIONS_AFTER] + ["slug"]
    missing = [key for key in keys if not details.get(key)]
    if missing:
        raise ArchiveError("missing details: " + ", ".join(missing))
    if not SLUG.match(details["slug"]):
        raise ArchiveError("slug must be lowercase kebab-case")
    if details["status"] not in STATUSES:
        raise ArchiveError("status must be one of " + ", ".join(STATUSES))
    broken = [key for key, _ in METADATA if re.search(r"[|\n]", str(details[key]))]
    if broken:
        raise ArchiveError("table values cannot contain '|' or line breaks: " + ", ".join(broken))


@contextlib.contextmanager
def archive_lock(archive: Path, timeout: float = 10.0):
    lock = archive / ".lock"
    deadline = time.monotonic() + timeout
    while True:
        try:
            os.close(os.open(lock, os.O_CREAT | os.O_EXCL | os.O_WRONLY))
            break
        except FileExistsError:
            if time.monotonic() >= deadline:
                raise ArchiveError(f"archive is locked; remove {lock.name} if no archiving is running")
            time.sleep(0.05)
    try:
        yield
    finally:
        lock.unlink()


def add(archive: Path, text: str, details: dict) -> "tuple[Path, bool]":
    """Archive the prompt. Returns the entry and whether it was created now."""
    if not normalize(text).strip():
        raise ArchiveError("the prompt is empty")
    validate_details(details)
    findings = find_sensitive(text + "\n" + json.dumps(details, ensure_ascii=False))
    if findings:
        listed = "; ".join(f"line {line}: {name}" for line, name in findings)
        raise ArchiveError(f"possible sensitive information, not archived ({listed})")
    with archive_lock(archive):
        existing = entries(archive)
        for path in existing:
            if digest(original_prompt(path.read_text(encoding="utf-8"))) == digest(text):
                return path, False
        number = max((int(path.name[:4]) for path in existing), default=0) + 1
        prompt_id = f"{number:04d}"
        target = archive / f"{prompt_id}-{details['slug']}.md"
        with open(target, "x", encoding="utf-8", newline="\n") as handle:
            handle.write(render(prompt_id, text, details))
        write_index(archive)
    return target, True


def index_table(archive: Path) -> str:
    rows = [
        "| ID | Prompt | Submitted | Problem addressed | Decisions | Affected areas | Verification | Status |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for path in entries(archive):
        data = metadata(path.read_text(encoding="utf-8"))
        cells = [f"[{data.get('Title', path.stem)}]({path.name})"] + [
            data.get(label, "—")
            for label in ("Submitted", "Problem addressed", "Decisions", "Affected areas", "Verification", "Status")
        ]
        rows.append(f"| {path.name[:4]} | " + " | ".join(cells) + " |")
    return "\n".join(rows)


def indexed(archive: Path) -> str:
    current = (archive / "README.md").read_text(encoding="utf-8")
    if INDEX_START not in current or INDEX_END not in current:
        raise ArchiveError("Prompts/README.md has no index markers")
    before, rest = current.split(INDEX_START, 1)
    after = rest.split(INDEX_END, 1)[1]
    return f"{before}{INDEX_START}\n{index_table(archive)}\n{INDEX_END}{after}"


def write_index(archive: Path) -> None:
    (archive / "README.md").write_text(indexed(archive), encoding="utf-8", newline="\n")


def _link_problems(path: Path, document: str) -> "list[str]":
    problems = []
    for target in re.findall(r"\]\(([^)\s]+)\)", document):
        if re.match(r"[a-z]+:", target) or target.startswith("#"):
            continue
        if not (path.parent / target.split("#")[0]).exists():
            problems.append(f"{path.name}: broken link {target}")
    return problems


def check(archive: Path) -> "list[str]":
    problems, seen = [], {}
    paths = entries(archive)
    for path in archive.iterdir():
        if path.name != "README.md" and path not in paths:
            problems.append(f"unexpected file {path.name}")
    if [int(path.name[:4]) for path in paths] != list(range(1, len(paths) + 1)):
        problems.append("prompt IDs are not unique and consecutive")
    for path in paths:
        document = path.read_text(encoding="utf-8")
        try:
            text = original_prompt(document)
        except ArchiveError as error:
            problems.append(f"{path.name}: {error}")
            continue
        data = metadata(document)
        if data.get("Prompt ID") != path.name[:4]:
            problems.append(f"{path.name}: prompt ID does not match the file name")
        if data.get("SHA-256 of the original", "").strip("`") != digest(text):
            problems.append(f"{path.name}: original prompt does not match its recorded hash")
        if data.get("Status") not in STATUSES:
            problems.append(f"{path.name}: invalid status")
        if digest(text) in seen:
            problems.append(f"{path.name}: duplicates {seen[digest(text)]}")
        seen[digest(text)] = path.name
        annotations = document.replace(text, "", 1)
        for _, heading in SECTIONS_BEFORE + SECTIONS_AFTER:
            if f"\n## {heading}\n" not in annotations:
                problems.append(f"{path.name}: missing section {heading}")
        problems += [f"{path.name}:{line}: possible {name}" for line, name in find_sensitive(document)]
        problems += _link_problems(path, annotations)
    readme = (archive / "README.md").read_text(encoding="utf-8")
    problems += _link_problems(archive / "README.md", readme)
    if indexed(archive) != readme:
        problems.append("README.md index is out of date: run prompt_archive.py index")
    return problems


def main(arguments=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n", 1)[0])
    parser.add_argument("--archive", type=Path, default=DEFAULT_ARCHIVE)
    commands = parser.add_subparsers(dest="command", required=True)
    for name in ("scan", "add"):
        command = commands.add_parser(name)
        command.add_argument("--source", type=Path, required=True)
        if name == "add":
            command.add_argument("--details", type=Path, required=True)
    commands.add_parser("index")
    commands.add_parser("check")
    options = parser.parse_args(arguments)
    try:
        if options.command == "scan":
            findings = find_sensitive(options.source.read_text(encoding="utf-8"))
            for line, name in findings:
                print(f"line {line}: possible {name}")
            return 1 if findings else 0
        if options.command == "add":
            details = json.loads(options.details.read_text(encoding="utf-8"))
            path, created = add(options.archive, options.source.read_text(encoding="utf-8"), details)
            print(f"{'created' if created else 'already archived as'} {path.name}")
        elif options.command == "index":
            write_index(options.archive)
        else:
            problems = check(options.archive)
            print("\n".join(problems) if problems else "prompt archive is valid")
            return 1 if problems else 0
    except (ArchiveError, OSError, ValueError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
