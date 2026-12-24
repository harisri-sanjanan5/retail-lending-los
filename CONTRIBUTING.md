# Contributing

Humans and AI agents follow the same workflow; agents also follow [AGENTS.md](AGENTS.md).

1. Start from an issue with acceptance criteria.
2. Branch from `main`: `fix/<n>-slug`, `refactor/<n>-slug`, or `agent/<n>-slug`.
3. Characterise current behaviour with tests before changing it.
4. `mvn -B verify` on JDK 8 must pass.
5. CI, CodeQL and a CODEOWNER approval are required to merge. Squash-merge with a Conventional Commit title.
