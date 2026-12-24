package com.aurenor.los.model;

/**
 * Principal reasons for credit denial, disclosed to the applicant in the adverse action notice
 * (ECOA / Regulation B). Wording follows the bank's approved notice template.
 */
public enum AdverseActionReason {

    CREDIT_SCORE("Credit score below the minimum required"),
    DEBT_TO_INCOME("Debt obligations too high relative to income"),
    LOAN_TO_VALUE("Requested amount too high relative to collateral value"),
    AMOUNT_OUT_OF_RANGE("Requested amount outside the range offered for this product"),
    TERM_OUT_OF_RANGE("Requested term outside the range offered for this product"),
    INSUFFICIENT_INCOME("Income insufficient for amount of credit requested");

    private final String noticeText;

    AdverseActionReason(String noticeText) {
        this.noticeText = noticeText;
    }

    public String getNoticeText() {
        return noticeText;
    }
}
