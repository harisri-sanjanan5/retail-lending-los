# Credit policy RLP-2019-04 (retail unsecured and auto)

Owner: Retail Credit Risk. This summary is the reference for the origination system. Where code and this document
disagree, the document is correct and the code is a defect.

## Eligibility

| Rule | Limit |
|---|---|
| Requested amount | 1,000 to 100,000 USD |
| Term | 12 to 84 months |
| Purpose | Auto, personal, home improvement, debt consolidation |

## Risk tiers

| Credit score | Tier |
|---|---|
| 740 and above | A |
| 680 to 739 | B |
| 620 to 679 | C |
| Below 620 | Decline (reason: credit score) |

## Capacity

Debt-to-income (DTI) = (existing monthly debt payments **+ the proposed loan's monthly payment**) / gross monthly income.

| Tier | Maximum DTI |
|---|---|
| A, B | 43% |
| C | 36% |

## Collateral (auto loans)

Loan-to-value = requested amount / vehicle value. Maximum 120%.

## Pricing

| Tier | Base annual rate |
|---|---|
| A | 7.49% |
| B | 9.99% |
| C | 14.49% |

Adjustments: terms over 60 months +0.50%; auto loans -0.75%.

Monthly payment is the level payment that repays the loan exactly over the term. Each instalment is rounded to the
cent; the **final instalment is adjusted** so the balance after it is exactly zero.

## Adverse action

Declined applicants receive a notice within 30 days stating up to four principal reasons, using the approved
wording in `AdverseActionReason`.
