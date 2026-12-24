package com.aurenor.los.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * A retail loan application. Mutable JavaBean mapped by hand in LoanApplicationDao.
 */
public class LoanApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PURPOSE_AUTO = "AUTO";
    public static final String PURPOSE_PERSONAL = "PERSONAL";
    public static final String PURPOSE_HOME_IMPROVEMENT = "HOME_IMPROVEMENT";
    public static final String PURPOSE_DEBT_CONSOLIDATION = "DEBT_CONSOLIDATION";

    private Long id;
    private String applicantName;
    private String ssnLast4;
    private String email;
    private BigDecimal annualIncome;
    private BigDecimal monthlyDebts;
    private int creditScore;
    private BigDecimal requestedAmount;
    private int termMonths;
    private String purpose;
    private BigDecimal collateralValue;
    private String status;
    private String riskTier;
    private BigDecimal interestRate;
    private BigDecimal monthlyPayment;
    private String declineReasons;
    private String branchCode;
    private Date createdDate;
    private Date decisionDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    public String getSsnLast4() { return ssnLast4; }
    public void setSsnLast4(String ssnLast4) { this.ssnLast4 = ssnLast4; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public BigDecimal getAnnualIncome() { return annualIncome; }
    public void setAnnualIncome(BigDecimal annualIncome) { this.annualIncome = annualIncome; }
    public BigDecimal getMonthlyDebts() { return monthlyDebts; }
    public void setMonthlyDebts(BigDecimal monthlyDebts) { this.monthlyDebts = monthlyDebts; }
    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }
    public int getTermMonths() { return termMonths; }
    public void setTermMonths(int termMonths) { this.termMonths = termMonths; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public BigDecimal getCollateralValue() { return collateralValue; }
    public void setCollateralValue(BigDecimal collateralValue) { this.collateralValue = collateralValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskTier() { return riskTier; }
    public void setRiskTier(String riskTier) { this.riskTier = riskTier; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public void setMonthlyPayment(BigDecimal monthlyPayment) { this.monthlyPayment = monthlyPayment; }
    public String getDeclineReasons() { return declineReasons; }
    public void setDeclineReasons(String declineReasons) { this.declineReasons = declineReasons; }
    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    public Date getDecisionDate() { return decisionDate; }
    public void setDecisionDate(Date decisionDate) { this.decisionDate = decisionDate; }
}
