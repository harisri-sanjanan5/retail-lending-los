# Modernisation plan

## Where we are

| Area | Today | Target |
|---|---|---|
| Runtime | Java 8 | Java 21 |
| Framework | Spring Boot 2.7 (`javax.*`) | Spring Boot 3.x (`jakarta.*`) |
| Tests | JUnit 4, thin coverage | JUnit 5, characterisation tests around every policy rule |
| Data access | `JdbcTemplate` with string-built SQL | Parameterised queries; Flyway migrations |
| Domain | One service class, mutable JavaBeans, String statuses | Policy, pricing and schedule as separate, pure components; records and enums |
| Dates | `java.util.Date`, shared `SimpleDateFormat` | `java.time` |
| Money | Mix of `BigDecimal` and `double` | `BigDecimal` throughout with explicit rounding |
| Logging | log4j 1.x (end of life, known CVEs) | SLF4J + Logback via Spring Boot, no personal data |

## Order of work

Each step is its own set of agent-ready issues, merged and released before the next starts.

1. **Safety net.** Characterisation tests for every rule in `docs/credit-policy.md`; fix known policy defects with
   tests that prove them.
2. **Security.** Parameterise SQL; remove personal data from logs; replace log4j 1.x.
3. **Untangle.** Extract `CreditPolicy`, `Pricing`, `AmortizationCalculator` and `AdverseActionNotices` from
   `LoanApplicationService`, behaviour unchanged.
4. **Modern Java.** `java.time`, enums for status, records for value objects; JUnit 5.
5. **Platform.** Java 21 and Spring Boot 3 (`javax` to `jakarta`), container on a supported base image.

## Exit criteria

All policy rules covered by tests; no CodeQL or Dependabot high/critical alerts; build on Java 21; the same synthetic
applications produce the same decisions before and after, except where a documented defect was fixed.
