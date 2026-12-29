package com.aurenor.los.service;

import com.aurenor.los.dao.LoanApplicationDao;
import com.aurenor.los.model.AdverseActionReason;
import com.aurenor.los.model.AmortizationLine;
import com.aurenor.los.model.ApplicationStatus;
import com.aurenor.los.model.LoanApplication;
import com.aurenor.los.util.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Loan application processing: intake validation, credit decision, pricing, repayment schedule and
 * adverse action notices.
 *
 * Credit policy RLP-2019-04 (see docs/credit-policy.md):
 *   - Amount 1,000 to 100,000; term 12 to 84 months.
 *   - Credit score 740+ tier A; 680-739 tier B; 620-679 tier C; below 620 decline.
 *   - Debt-to-income, including the new loan payment, at most 43% (36% for tier C).
 *   - Auto loans: loan-to-value at most 120%.
 *
 * Originally written 2014 for the branch origination screens; REST API added 2019.
 */
@Service
public class LoanApplicationService {

    private static final Logger LOG = Logger.getLogger(LoanApplicationService.class);

    public static final BigDecimal MIN_AMOUNT = new BigDecimal("1000");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("100000");
    public static final int MIN_TERM = 12;
    public static final int MAX_TERM = 84;

    public static final String TIER_A = "A";
    public static final String TIER_B = "B";
    public static final String TIER_C = "C";

    private static final BigDecimal MAX_DTI = new BigDecimal("0.43");
    private static final BigDecimal MAX_DTI_TIER_C = new BigDecimal("0.36");
    private static final BigDecimal MAX_LTV_AUTO = new BigDecimal("1.20");

    private static final BigDecimal RATE_TIER_A = new BigDecimal("0.0749");
    private static final BigDecimal RATE_TIER_B = new BigDecimal("0.0999");
    private static final BigDecimal RATE_TIER_C = new BigDecimal("0.1449");
    private static final BigDecimal LONG_TERM_ADDER = new BigDecimal("0.0050");
    private static final BigDecimal AUTO_DISCOUNT = new BigDecimal("0.0075");

    private LoanApplicationDao loanApplicationDao;

    @Autowired
    public void setLoanApplicationDao(LoanApplicationDao loanApplicationDao) {
        this.loanApplicationDao = loanApplicationDao;
    }

    // ------------------------------------------------------------------ intake

    public LoanApplication submit(LoanApplication application) {
        List<String> errors = validate(application);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(StringUtils.join(errors, "; "));
        }
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setCreatedDate(new Date());
        LOG.info("New application from " + application.getApplicantName() + " SSN ***-**-" + application.getSsnLast4()
                + " income " + application.getAnnualIncome() + " amount " + application.getRequestedAmount());
        Long id = loanApplicationDao.insert(application);
        application.setId(id);
        return application;
    }

    public List<String> validate(LoanApplication application) {
        List<String> errors = new ArrayList<String>();
        if (StringUtils.isBlank(application.getApplicantName())) {
            errors.add("Applicant name is required");
        }
        if (application.getSsnLast4() == null || !application.getSsnLast4().matches("\\d{4}")) {
            errors.add("Last four digits of SSN are required");
        }
        if (application.getAnnualIncome() == null || application.getAnnualIncome().signum() <= 0) {
            errors.add("Annual income must be greater than zero");
        }
        if (application.getMonthlyDebts() == null || application.getMonthlyDebts().signum() < 0) {
            errors.add("Monthly debts must be zero or more");
        }
        if (application.getRequestedAmount() == null) {
            errors.add("Requested amount is required");
        }
        if (application.getCreditScore() < 300 || application.getCreditScore() > 850) {
            errors.add("Credit score must be between 300 and 850");
        }
        if (application.getPurpose() == null) {
            errors.add("Purpose is required");
        } else if (LoanApplication.PURPOSE_AUTO.equals(application.getPurpose())
                && (application.getCollateralValue() == null || application.getCollateralValue().signum() <= 0)) {
            errors.add("Vehicle value is required for auto loans");
        }
        return errors;
    }

    // ---------------------------------------------------------------- decision

    public LoanApplication decide(Long applicationId) {
        LoanApplication application = loanApplicationDao.findById(applicationId);
        if (application == null) {
            throw new IllegalArgumentException("Application " + applicationId + " not found");
        }
        if (!ApplicationStatus.SUBMITTED.equals(application.getStatus())) {
            throw new IllegalStateException("Application " + applicationId + " is already " + application.getStatus());
        }
        evaluate(application);
        application.setDecisionDate(new Date());
        loanApplicationDao.updateDecision(application);
        if (ApplicationStatus.DECLINED.equals(application.getStatus())) {
            LOG.info("Adverse action notice due by " + DateUtil.format(DateUtil.noticeDeadline(application.getDecisionDate()))
                    + " for application " + applicationId);
        }
        return application;
    }

    /** Applies the credit policy and sets status, tier, rate, payment and decline reasons. */
    public void evaluate(LoanApplication application) {
        List<AdverseActionReason> reasons = new ArrayList<AdverseActionReason>();

        if (application.getRequestedAmount().compareTo(MIN_AMOUNT) < 0
                || application.getRequestedAmount().compareTo(MAX_AMOUNT) > 0) {
            reasons.add(AdverseActionReason.AMOUNT_OUT_OF_RANGE);
        }
        if (application.getTermMonths() < MIN_TERM || application.getTermMonths() > MAX_TERM) {
            reasons.add(AdverseActionReason.TERM_OUT_OF_RANGE);
        }

        String tier = riskTier(application.getCreditScore());
        if (tier == null) {
            reasons.add(AdverseActionReason.CREDIT_SCORE);
        }

        BigDecimal monthlyIncome = application.getAnnualIncome().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        BigDecimal dti = application.getMonthlyDebts().divide(monthlyIncome, 4, RoundingMode.HALF_UP);
        BigDecimal maxDti = TIER_C.equals(tier) ? MAX_DTI_TIER_C : MAX_DTI;
        if (dti.compareTo(maxDti) > 0) {
            reasons.add(AdverseActionReason.DEBT_TO_INCOME);
        }

        if (LoanApplication.PURPOSE_AUTO.equals(application.getPurpose())) {
            BigDecimal ltv = application.getRequestedAmount().divide(application.getCollateralValue(), 4, RoundingMode.HALF_UP);
            if (ltv.compareTo(MAX_LTV_AUTO) > 0) {
                reasons.add(AdverseActionReason.LOAN_TO_VALUE);
            }
        }

        if (!reasons.isEmpty()) {
            application.setStatus(ApplicationStatus.DECLINED);
            application.setRiskTier(tier);
            application.setDeclineReasons(joinReasons(reasons));
            application.setInterestRate(null);
            application.setMonthlyPayment(null);
            return;
        }

        BigDecimal rate = price(tier, application.getTermMonths(), application.getPurpose());
        application.setStatus(ApplicationStatus.APPROVED);
        application.setRiskTier(tier);
        application.setInterestRate(rate);
        application.setMonthlyPayment(monthlyPayment(application.getRequestedAmount(), rate, application.getTermMonths()));
        application.setDeclineReasons(null);
    }

    public String riskTier(int creditScore) {
        if (creditScore >= 740) {
            return TIER_A;
        }
        if (creditScore >= 680) {
            return TIER_B;
        }
        if (creditScore >= 620) {
            return TIER_C;
        }
        return null;
    }

    private String joinReasons(List<AdverseActionReason> reasons) {
        List<String> codes = new ArrayList<String>();
        for (int i = 0; i < reasons.size() && i < 4; i++) {
            codes.add(reasons.get(i).name());
        }
        return StringUtils.join(codes, ",");
    }

    // ----------------------------------------------------------------- pricing

    public BigDecimal price(String tier, int termMonths, String purpose) {
        BigDecimal rate;
        if (TIER_A.equals(tier)) {
            rate = RATE_TIER_A;
        } else if (TIER_B.equals(tier)) {
            rate = RATE_TIER_B;
        } else {
            rate = RATE_TIER_C;
        }
        if (termMonths > 60) {
            rate = rate.add(LONG_TERM_ADDER);
        }
        if (LoanApplication.PURPOSE_AUTO.equals(purpose)) {
            rate = rate.subtract(AUTO_DISCOUNT);
        }
        return rate.setScale(4, RoundingMode.HALF_UP);
    }

    /** Level monthly payment: P * r / (1 - (1 + r)^-n). */
    public BigDecimal monthlyPayment(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        double r = annualRate.doubleValue() / 12;
        double p = principal.doubleValue();
        double payment = p * r / (1 - Math.pow(1 + r, -termMonths));
        return new BigDecimal(payment).setScale(2, RoundingMode.HALF_UP);
    }

    // ---------------------------------------------------------------- schedule

    public List<AmortizationLine> schedule(Long applicationId) {
        LoanApplication application = loanApplicationDao.findById(applicationId);
        if (application == null) {
            throw new IllegalArgumentException("Application " + applicationId + " not found");
        }
        if (!ApplicationStatus.APPROVED.equals(application.getStatus())) {
            throw new IllegalStateException("Schedules are only available for approved applications");
        }
        return schedule(application.getRequestedAmount(), application.getInterestRate(), application.getTermMonths());
    }

    public List<AmortizationLine> schedule(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        List<AmortizationLine> lines = new ArrayList<AmortizationLine>();
        BigDecimal payment = monthlyPayment(principal, annualRate, termMonths);
        double balance = principal.doubleValue();
        double monthlyRate = annualRate.doubleValue() / 12;
        for (int n = 1; n <= termMonths; n++) {
            double interest = balance * monthlyRate;
            double principalPart = payment.doubleValue() - interest;
            balance = balance - principalPart;
            lines.add(new AmortizationLine(n, payment,
                    new BigDecimal(principalPart).setScale(2, RoundingMode.HALF_UP),
                    new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP),
                    new BigDecimal(balance).setScale(2, RoundingMode.HALF_UP)));
        }
        return lines;
    }

    // ------------------------------------------------------------------ notices

    public String adverseActionNotice(Long applicationId) {
        LoanApplication application = loanApplicationDao.findById(applicationId);
        if (application == null || !ApplicationStatus.DECLINED.equals(application.getStatus())) {
            throw new IllegalStateException("No adverse action notice for application " + applicationId);
        }
        StringBuilder notice = new StringBuilder();
        notice.append("Aurenor Bank, N.A.\n");
        notice.append("Notice of Action Taken - ").append(DateUtil.format(application.getDecisionDate())).append("\n\n");
        notice.append("Dear ").append(application.getApplicantName()).append(",\n\n");
        notice.append("Thank you for your recent application for a ")
                .append(application.getPurpose().toLowerCase().replace('_', ' '))
                .append(" loan. We are unable to approve your application for the following reason(s):\n\n");
        for (String code : application.getDeclineReasons().split(",")) {
            notice.append(" - ").append(AdverseActionReason.valueOf(code).getNoticeText()).append("\n");
        }
        notice.append("\nThe federal Equal Credit Opportunity Act prohibits creditors from discriminating against credit ")
                .append("applicants on the basis of race, color, religion, national origin, sex, marital status, or age ")
                .append("(provided the applicant has the capacity to contract).\n");
        return notice.toString();
    }

    // ------------------------------------------------------------------ search

    public List<LoanApplication> search(String applicantName) {
        return loanApplicationDao.findByApplicantName(applicantName);
    }

    public LoanApplication get(Long id) {
        LoanApplication application = loanApplicationDao.findById(id);
        if (application == null) {
            throw new IllegalArgumentException("Application " + id + " not found");
        }
        return application;
    }
}
