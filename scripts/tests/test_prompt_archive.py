import json
import subprocess
import sys
import tempfile
import unittest
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / "scripts"), str(ROOT / ".claude" / "hooks")]
sys.dont_write_bytecode = True

import prompt_archive as archive  # noqa: E402
import prompt_archive_signal as signal  # noqa: E402

PHRASE = signal.ACTIVATION_PHRASE


def details(slug="synthetic-prompt", **changes):
    keys = [key for key, _ in archive.METADATA + archive.SECTIONS_BEFORE + archive.SECTIONS_AFTER]
    return {**{key: f"Synthetic {key}" for key in keys}, "status": "PENDING", "slug": slug, **changes}


def run_hook(payload):
    data = payload if isinstance(payload, str) else json.dumps(payload)
    return subprocess.run(
        [sys.executable, str(ROOT / ".claude/hooks/prompt_archive_signal.py")],
        input=data, capture_output=True, text=True, check=False,
    )


class HookTest(unittest.TestCase):
    def assert_signalled(self, prompt):
        result = run_hook({"prompt": prompt, "session_id": "private-session"})
        self.assertEqual(0, result.returncode)
        output = json.loads(result.stdout)["hookSpecificOutput"]
        self.assertEqual("UserPromptSubmit", output["hookEventName"])
        self.assertNotIn("private-session", result.stdout)
        return output["additionalContext"]

    def assert_silent(self, prompt):
        result = run_hook({"prompt": prompt})
        self.assertEqual((0, ""), (result.returncode, result.stdout))

    def test_detects_phrase_at_beginning_middle_and_end(self):
        for prompt in (f"{PHRASE} do this", f"do {PHRASE} this", f"do this\n{PHRASE}"):
            self.assertIn("Archive it once", self.assert_signalled(prompt))

    def test_detects_phrase_in_multiline_paste_and_code_block(self):
        self.assert_signalled(f'<pasted_content id="1">\nline\n{PHRASE}\n</pasted_content id="1">')
        self.assert_signalled(f"```text\n{PHRASE}\n```")

    def test_signals_once_for_repeated_phrase_without_echoing_the_prompt(self):
        context = self.assert_signalled(f"{PHRASE} marker-text {PHRASE}")
        self.assertEqual(1, context.count("Archive it once"))
        self.assertNotIn("marker-text", context)

    def test_ignores_missing_phrase_and_wrong_capitalization(self):
        self.assert_silent("An ordinary request")
        self.assert_silent(PHRASE.lower())
        self.assert_silent(PHRASE.upper())

    def test_ignores_phrase_found_only_in_injected_context(self):
        for tag in signal.INJECTED_TAGS:
            self.assert_silent(f"Question\n<{tag}>{PHRASE}</{tag}>")

    def test_asks_to_exclude_injected_context_from_a_marked_prompt(self):
        context = self.assert_signalled(f"{PHRASE}\n<ide_selection>code</ide_selection>")
        self.assertIn("Leave those out", context)

    def test_withholds_archiving_when_injected_context_is_ambiguous(self):
        self.assertIn("Do not archive", self.assert_signalled(f"<ide_selection>code\n{PHRASE}"))

    def test_prompt_contents_are_not_executed(self):
        with tempfile.TemporaryDirectory() as directory:
            target = Path(directory) / "created"
            self.assert_signalled(f"{PHRASE} $(touch {target}) `touch {target}`")
            self.assertFalse(target.exists())

    def test_malformed_input_does_not_block_or_leak(self):
        for payload in ("not json secret-value", '["secret-value"]'):
            result = run_hook(payload)
            self.assertEqual(1, result.returncode)
            self.assertNotIn("secret-value", result.stdout + result.stderr)


class ArchiveTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.path = Path(directory.name)
        (self.path / "README.md").write_text(
            f"# Index\n\n{archive.INDEX_START}\n{archive.INDEX_END}\n\nFooter\n", encoding="utf-8"
        )

    def readme(self):
        return (self.path / "README.md").read_text(encoding="utf-8")

    def test_archives_safe_prompt_once_with_a_working_index_link(self):
        text = f"{PHRASE}\r\nBuild a synthetic feature.\n"
        entry, created = archive.add(self.path, text, details())
        again, created_again = archive.add(self.path, text.replace("\r", ""), details("other-name"))
        self.assertEqual((True, False), (created, created_again))
        self.assertEqual(entry, again)
        self.assertEqual("0001-synthetic-prompt.md", entry.name)
        self.assertEqual(archive.normalize(text), archive.original_prompt(entry.read_text(encoding="utf-8")))
        self.assertEqual(1, self.readme().count("](0001-synthetic-prompt.md)"))
        self.assertTrue(self.readme().endswith("\n\nFooter\n"))
        self.assertEqual([], archive.check(self.path))

    def test_embedded_formatting_cannot_close_the_literal_block(self):
        text = "~~~~~~~~\n```kotlin\nval a = 1\n```\n~~~~~~~~~~~~\n## Objective\n| a | b |"
        entry, _ = archive.add(self.path, text, details())
        self.assertEqual(text, archive.original_prompt(entry.read_text(encoding="utf-8")))
        self.assertEqual([], archive.check(self.path))

    def test_revision_is_a_new_entry(self):
        archive.add(self.path, "Version one", details())
        entry, _ = archive.add(self.path, "Version two", details())
        self.assertEqual("0002-synthetic-prompt.md", entry.name)
        self.assertEqual([], archive.check(self.path))

    def test_concurrent_submissions_get_distinct_consecutive_ids(self):
        with ThreadPoolExecutor(8) as pool:
            list(pool.map(lambda n: archive.add(self.path, f"Prompt {n}", details()), range(12)))
        self.assertEqual(12, len(archive.entries(self.path)))
        self.assertEqual([], archive.check(self.path))

    def test_sensitive_prompts_are_refused_without_revealing_the_value(self):
        samples = {
            "access token or API key": "ghp_" + "a" * 36,
            "private key": "-----BEGIN RSA PRIVATE KEY-----",
            "credential assignment": "password: synthetic-value",
            "email address": "person@example.org",
            "Danish CPR number": "010190-1234",
            "Italian tax code": "RSSMRA80A01H501U",
            "IBAN": "DK50 0040 0440 1162 43",
            "local user path": "/Users/someone/file",
            "payment card number": "4111 1111 1111 1111",
        }
        for category, value in samples.items():
            with self.subTest(category), self.assertRaises(archive.ArchiveError) as caught:
                archive.add(self.path, f"line\n{value}", details())
            self.assertIn(f"line 2: {category}", str(caught.exception))
            self.assertNotIn(value, str(caught.exception))
        self.assertEqual([], archive.entries(self.path))

    def test_incomplete_details_are_refused(self):
        for changes in ({"objective": ""}, {"slug": "../escape"}, {"status": "DONE"}, {"title": "a | b"}):
            with self.subTest(changes), self.assertRaises(archive.ArchiveError):
                archive.add(self.path, "Prompt", details(**changes))

    def test_check_reports_tampering_broken_links_and_stale_index(self):
        entry, _ = archive.add(self.path, "Original words", details(documentation=["[gone](missing.md)"]))
        entry.write_text(
            entry.read_text(encoding="utf-8").replace("Original words", "Changed words").replace("| PENDING |", "| COMPLETED |"),
            encoding="utf-8",
        )
        report = "\n".join(archive.check(self.path))
        for expected in ("recorded hash", "broken link missing.md", "out of date"):
            self.assertIn(expected, report)


class RepositoryArchiveTest(unittest.TestCase):
    def test_repository_archive_is_valid(self):
        self.assertEqual([], archive.check(ROOT / "Prompts"))


if __name__ == "__main__":
    unittest.main()
