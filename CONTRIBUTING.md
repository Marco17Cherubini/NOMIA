# Contributing

The project has no license yet, so contributions cannot be accepted at the moment. Issues are welcome.

Work in this repository follows [CLAUDE.md](CLAUDE.md), whose rules apply to people as well: small verified changes,
tests for behaviour, documentation that matches the code, and no real personal data anywhere.

Before proposing a change, run:

```bash
./gradlew :androidApp:lintDebug ktlintCheck jvmTest :shared:data:verifyCommonMainNomiaDatabaseMigration
python3 -m unittest discover -s scripts/tests
```
