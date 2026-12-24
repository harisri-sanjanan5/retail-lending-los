# AGENTS.md

Rules for AI coding agents working in `retail-lending-los`, a legacy loan origination system that decides who gets
credit. Its decisions are regulated (fair lending, adverse action notices), so behaviour changes must be deliberate,
visible and reviewed.

## How to work in this codebase

1. **Characterise before you change.** Before refactoring or upgrading, add tests that pin today's behaviour
   (including behaviour you think is wrong). Then change code, and update only the tests your change is meant to
   change, explaining each in the PR.
2. **One kind of change per PR.** A bug fix, a refactor, and a platform upgrade are three PRs.
3. **Stay on Java 8 / Spring Boot 2.7** unless the issue is the upgrade itself.

## What an agent may do

- Pick up issues labelled `agent-ready`. One issue per branch (`agent/<issue>-<slug>`), one branch per PR.
- Change code, tests and docs needed for the issue.

## What an agent must not do

- Merge, approve or dismiss reviews; push to `main`; force-push.
- Change credit policy values (score bands, DTI, LTV, rates) unless the issue is a policy change approved by
  credit risk. A bug where code disagrees with `docs/credit-policy.md` is fixed in code, not in the document.
- Change adverse action reason wording without compliance approval.
- Log personal data (names, SSN fragments, income, email). Use the application ID.
- Add real personal data to tests or seed data.
- Modify `.github/workflows`, `CODEOWNERS` or this file unless the issue explicitly asks for it.

## Build and verify

```bash
mvn -B verify          # JDK 8; unit tests (JUnit 4) and API tests on embedded H2
mvn spring-boot:run    # http://localhost:8082
```

## Code map

| Path | What it does |
|---|---|
| `service/LoanApplicationService` | Everything: validation, decision, pricing, payment, schedule, notices, search |
| `dao/LoanApplicationDao` | JDBC access with hand-written SQL |
| `web/LoanApplicationController` | REST endpoints and error mapping |
| `model/` | JavaBeans and String status constants |
| `util/DateUtil` | Shared date formatting and due-date arithmetic |
| `resources/schema.sql`, `data.sql` | Schema and synthetic seed data (run on startup) |
