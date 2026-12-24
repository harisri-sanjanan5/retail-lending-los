# retail-lending-los

[![CI](https://github.com/harisri-sanjanan5/retail-lending-los/actions/workflows/ci.yml/badge.svg)](https://github.com/harisri-sanjanan5/retail-lending-los/actions/workflows/ci.yml)
[![CodeQL](https://github.com/harisri-sanjanan5/retail-lending-los/actions/workflows/codeql.yml/badge.svg)](https://github.com/harisri-sanjanan5/retail-lending-los/actions/workflows/codeql.yml)

**Aurenor Bank's retail loan origination system** for personal, home-improvement, debt-consolidation and auto
loans. Branch staff and the online channel submit applications; the system validates them, applies credit policy
RLP-2019-04, prices approved loans, produces repayment schedules, and generates Regulation B adverse action notices.

> **Legacy system, scheduled for modernisation.** Java 8, Spring Boot 2.7, JUnit 4, hand-written JDBC and
> log4j 1.x, carried over from the 2014 WebSphere deployment. See [docs/modernisation-plan.md](docs/modernisation-plan.md).
>
> Aurenor Bank is fictional and all data is synthetic. This estate is built and maintained with AI coding agents
> under human review.

```mermaid
flowchart LR
    BR[Branch origination screens] --> API
    WEB[digital-banking-portal] -.->|planned| API
    subgraph LOS[retail-lending-los]
        API[LoanApplicationController] --> SVC[LoanApplicationService<br/>validation, policy, pricing,<br/>schedule, notices]
        SVC --> DAO[LoanApplicationDao<br/>JdbcTemplate]
        DAO --> DB[(LOAN_APPLICATION)]
    end
    SVC -.->|booked loans, planned| CL[core-ledger]
```

## Run it

```bash
mvn spring-boot:run          # JDK 8, port 8082, embedded H2 with synthetic applications
docker build -t retail-lending-los . && docker run -p 8082:8082 retail-lending-los
```

| Endpoint | Purpose |
|---|---|
| `POST /api/loans/applications` | Submit an application |
| `GET /api/loans/applications/{id}` | Application with decision |
| `GET /api/loans/applications?name=` | Branch search by applicant name |
| `POST /api/loans/applications/{id}/decision` | Run the credit decision |
| `GET /api/loans/applications/{id}/schedule` | Repayment schedule (approved loans) |
| `GET /api/loans/applications/{id}/adverse-action-notice` | Notice text (declined applications) |

## Credit policy

Summarised in [docs/credit-policy.md](docs/credit-policy.md): amount and term limits, risk tiers by credit score,
debt-to-income limits including the new payment, loan-to-value for auto loans, and the rate grid.

## Working with agents

[AGENTS.md](AGENTS.md) sets the rules. This repository is where agents demonstrate **legacy modernisation**:
characterisation tests first, then refactoring, then platform upgrades, each as a separate, reviewable PR.

## License

Demo use only; all rights reserved. See [LICENSE](LICENSE).
