#!/usr/bin/env python3
"""UserPromptSubmit hook: signal that a submitted prompt must be archived.

The hook reads the hook payload from standard input, treats the prompt as inert
text and looks for the exact activation phrase. It never writes files, never
echoes the prompt and never uses any other field of the payload.
"""

import json
import re
import sys

ACTIVATION_PHRASE = "Inserire prompt in cartella prompt"

# Blocks the harness or an editor adds around the text the user wrote.
# `pasted_content` is deliberately absent: a paste is part of the submission.
INJECTED_TAGS = (
    "system-reminder",
    "task-notification",
    "cross-session-message",
    "ide_opened_file",
    "ide_selection",
    "ide_diagnostics",
    "local-command-stdout",
    "local-command-stderr",
)

_TAG_NAMES = "|".join(re.escape(tag) for tag in INJECTED_TAGS)
_INJECTED_BLOCK = re.compile(rf"<({_TAG_NAMES})\b[^>]*>.*?</\1\s*>", re.DOTALL)
_INJECTED_TAG = re.compile(rf"</?(?:{_TAG_NAMES})\b")

ARCHIVE_MESSAGE = (
    "The submitted prompt contains the NOMIA archiving phrase. Archive it once, "
    "following the prompt-archive skill: verify the source is the user's own text, "
    "run the public-safety checks, create the entry with scripts/prompt_archive.py "
    "and validate it. Do not commit or publish the entry automatically."
)
EXCLUDE_MESSAGE = (
    " The submission also carries injected context blocks (editor, harness or "
    "notification text). Leave those out of the archived text."
)
WITHHOLD_MESSAGE = (
    "The NOMIA archiving phrase was found, but user-written text could not be "
    "separated reliably from injected context. Do not archive automatically: ask "
    "the user for a sanitized copy of the prompt."
)


def message_for(prompt: str) -> "str | None":
    """Return the context to give Claude, or None when nothing must be archived."""
    if ACTIVATION_PHRASE not in prompt:
        return None
    user_text = _INJECTED_BLOCK.sub("", prompt)
    if _INJECTED_TAG.search(user_text):
        return WITHHOLD_MESSAGE
    if ACTIVATION_PHRASE not in user_text:
        return None
    return ARCHIVE_MESSAGE + (EXCLUDE_MESSAGE if user_text != prompt else "")


def main() -> int:
    try:
        prompt = json.load(sys.stdin).get("prompt")
    except (ValueError, AttributeError):
        # Reported without payload contents; exit 1 does not block the prompt.
        print("prompt_archive_signal: unreadable hook input", file=sys.stderr)
        return 1
    message = message_for(prompt) if isinstance(prompt, str) else None
    if message:
        json.dump(
            {
                "hookSpecificOutput": {
                    "hookEventName": "UserPromptSubmit",
                    "additionalContext": message,
                }
            },
            sys.stdout,
        )
    return 0


if __name__ == "__main__":
    sys.exit(main())
