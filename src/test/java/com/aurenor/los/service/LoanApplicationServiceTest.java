package com.aurenor.los.service;

import com.aurenor.los.model.AmortizationLine;
import com.aurenor.los.model.ApplicationStatus;
import com.aurenor.los.model.LoanApplication;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LoanApplicationServiceTest {

    private LoanApplicationService service;

    @Before
    public void setUp() {
        service = new LoanApplicationService();
    }

    private LoanApplication application(int score, String income, String debts, String amount, int term, String purpose) {
        LoanApplication a = new LoanApplication();
        a.setApplicantName("Test Applicant");
        a.setSsnLast4("1234");
        a.setCreditScore(score);
        a.setAnnualIncome(new BigDecimal(income));
        a.setMonthlyDebts(new BigDecimal(debts));
        a.setRequestedAmount(new BigDecimal(amount));
        a.setTermMonths(term);
        a.setPurpose(purpose);
        return a;
    }

    @Test
    public void validApplicationHasNoValidationErrors() {
        assertTrue(service.validate(application(720, "90000", "500", "20000", 48, LoanApplication.PURPOSE_PERSONAL)).isEmpty());
    }

    @Test
    public void autoLoanRequiresVehicleValue() {
        List<String> errors = service.validate(application(720, "90000", "500", "20000", 48, LoanApplication.PURPOSE_AUTO));
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Vehicle value"));
    }

    @Test
    public void missingFieldsAreAllReported() {
        LoanApplication a = new LoanApplication();
        a.setCreditScore(900);
        assertEquals(7, service.validate(a).size());
    }

    @Test
    public void riskTiers() {
        assertEquals(LoanApplicationService.TIER_A, service.riskTier(800));
        assertEquals(LoanApplicationService.TIER_A, service.riskTier(740));
        assertEquals(LoanApplicationService.TIER_B, service.riskTier(739));
        assertEquals(LoanApplicationService.TIER_B, service.riskTier(700));
        assertEquals(LoanApplicationService.TIER_B, service.riskTier(680));
        assertEquals(LoanApplicationService.TIER_C, service.riskTier(679));
        assertEquals(LoanApplicationService.TIER_C, service.riskTier(650));
        assertEquals(LoanApplicationService.TIER_C, service.riskTier(620));
        assertNull(service.riskTier(619));
    }

    @Test
    public void primeApplicantIsApprovedAndPriced() {
        LoanApplication a = application(760, "120000", "900", "25000", 60, LoanApplication.PURPOSE_PERSONAL);
        service.evaluate(a);
        assertEquals(ApplicationStatus.APPROVED, a.getStatus());
        assertEquals("A", a.getRiskTier());
        assertEquals(new BigDecimal("0.0749"), a.getInterestRate());
        assertEquals(new BigDecimal("500.83"), a.getMonthlyPayment());
        assertNull(a.getDeclineReasons());
    }

    @Test
    public void lowScoreIsDeclinedWithReason() {
        LoanApplication a = application(590, "80000", "400", "10000", 36, LoanApplication.PURPOSE_PERSONAL);
        service.evaluate(a);
        assertEquals(ApplicationStatus.DECLINED, a.getStatus());
        assertEquals("CREDIT_SCORE", a.getDeclineReasons());
        assertNull(a.getInterestRate());
    }

    @Test
    public void highExistingDebtIsDeclined() {
        LoanApplication a = application(720, "60000", "2400", "10000", 36, LoanApplication.PURPOSE_PERSONAL);
        service.evaluate(a);
        assertEquals(ApplicationStatus.DECLINED, a.getStatus());
        assertEquals("DEBT_TO_INCOME", a.getDeclineReasons());
    }

    @Test
    public void autoLoanAboveMaximumLtvIsDeclined() {
        LoanApplication a = application(760, "120000", "500", "40000", 60, LoanApplication.PURPOSE_AUTO);
        a.setCollateralValue(new BigDecimal("30000"));
        service.evaluate(a);
        assertEquals(ApplicationStatus.DECLINED, a.getStatus());
        assertEquals("LOAN_TO_VALUE", a.getDeclineReasons());
    }

    @Test
    public void multipleReasonsAreReported() {
        LoanApplication a = application(580, "40000", "2000", "150000", 120, LoanApplication.PURPOSE_PERSONAL);
        service.evaluate(a);
        assertEquals("AMOUNT_OUT_OF_RANGE,TERM_OUT_OF_RANGE,CREDIT_SCORE,DEBT_TO_INCOME", a.getDeclineReasons());
    }

    @Test
    public void pricingAddersAndDiscounts() {
        assertEquals(new BigDecimal("0.0999"), service.price("B", 48, LoanApplication.PURPOSE_PERSONAL));
        assertEquals(new BigDecimal("0.1049"), service.price("B", 72, LoanApplication.PURPOSE_PERSONAL));
        assertEquals(new BigDecimal("0.0674"), service.price("A", 60, LoanApplication.PURPOSE_AUTO));
        assertEquals(new BigDecimal("0.1449"), service.price("C", 36, LoanApplication.PURPOSE_HOME_IMPROVEMENT));
    }

    @Test
    public void monthlyPaymentMatchesStandardFormula() {
        assertEquals(new BigDecimal("500.83"), service.monthlyPayment(new BigDecimal("25000"), new BigDecimal("0.0749"), 60));
        assertEquals(new BigDecimal("322.62"), service.monthlyPayment(new BigDecimal("10000"), new BigDecimal("0.0999"), 36));
    }

    @Test
    public void scheduleHasOneLinePerMonthAndInterestFalls() {
        List<AmortizationLine> lines = service.schedule(new BigDecimal("10000"), new BigDecimal("0.0999"), 36);
        assertEquals(36, lines.size());
        assertEquals(new BigDecimal("83.25"), lines.get(0).getInterest());
        assertTrue(lines.get(35).getInterest().compareTo(lines.get(0).getInterest()) < 0);
        assertFalse(lines.get(0).getRemainingBalance().compareTo(new BigDecimal("10000")) >= 0);
    }
}
