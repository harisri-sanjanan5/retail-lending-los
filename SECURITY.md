# Security policy

`retail-lending-los` is a demonstration system for a fictional bank and holds only synthetic data. It is a legacy
codebase and has known weaknesses that are tracked openly as issues for the modernisation demos.

## Reporting a vulnerability

Use **Security → Report a vulnerability** on this repository. Do not open a public issue.

## Controls in this repository

| Control | Where |
|---|---|
| CodeQL (Java) on every PR and weekly | `.github/workflows/codeql.yml` |
| Dependabot version and security updates | `.github/dependabot.yml` |
| Secret scanning and push protection | Repository settings |
| Protected `main`: PR, passing checks, CODEOWNER review | Repository rulesets |

## Known weaknesses (tracked as issues)

- End-of-life logging library (log4j 1.x).
- Personal data written to application logs.
- No authentication on the API (intended to run behind the branch network gateway).
