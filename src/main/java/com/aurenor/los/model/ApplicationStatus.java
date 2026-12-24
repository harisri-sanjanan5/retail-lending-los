package com.aurenor.los.model;

/**
 * Application status codes. Stored as VARCHAR in LOAN_APPLICATION.STATUS.
 * Kept as String constants for compatibility with the reporting extracts (see RPT-0042).
 */
public final class ApplicationStatus {

    public static final String SUBMITTED = "SUBMITTED";
    public static final String APPROVED = "APPROVED";
    public static final String DECLINED = "DECLINED";
    public static final String REFERRED = "REFERRED";
    public static final String WITHDRAWN = "WITHDRAWN";

    private ApplicationStatus() {
    }
}
