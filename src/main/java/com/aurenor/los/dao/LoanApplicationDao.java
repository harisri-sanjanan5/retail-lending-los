package com.aurenor.los.dao;

import com.aurenor.los.model.LoanApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

/**
 * JDBC access to LOAN_APPLICATION. Hand-written SQL, kept close to the original DB2 statements.
 */
@Repository
public class LoanApplicationDao {

    private static final String COLUMNS = "ID, APPLICANT_NAME, SSN_LAST4, EMAIL, ANNUAL_INCOME, MONTHLY_DEBTS, "
            + "CREDIT_SCORE, REQUESTED_AMOUNT, TERM_MONTHS, PURPOSE, COLLATERAL_VALUE, STATUS, RISK_TIER, "
            + "INTEREST_RATE, MONTHLY_PAYMENT, DECLINE_REASONS, BRANCH_CODE, CREATED_DATE, DECISION_DATE";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long insert(final LoanApplication a) {
        final String sql = "INSERT INTO LOAN_APPLICATION (APPLICANT_NAME, SSN_LAST4, EMAIL, ANNUAL_INCOME, MONTHLY_DEBTS, "
                + "CREDIT_SCORE, REQUESTED_AMOUNT, TERM_MONTHS, PURPOSE, COLLATERAL_VALUE, STATUS, BRANCH_CODE, CREATED_DATE) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, a.getApplicantName());
            ps.setString(2, a.getSsnLast4());
            ps.setString(3, a.getEmail());
            ps.setBigDecimal(4, a.getAnnualIncome());
            ps.setBigDecimal(5, a.getMonthlyDebts());
            ps.setInt(6, a.getCreditScore());
            ps.setBigDecimal(7, a.getRequestedAmount());
            ps.setInt(8, a.getTermMonths());
            ps.setString(9, a.getPurpose());
            ps.setBigDecimal(10, a.getCollateralValue());
            ps.setString(11, a.getStatus());
            ps.setString(12, a.getBranchCode());
            ps.setTimestamp(13, new Timestamp(a.getCreatedDate().getTime()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void updateDecision(LoanApplication a) {
        jdbcTemplate.update("UPDATE LOAN_APPLICATION SET STATUS = ?, RISK_TIER = ?, INTEREST_RATE = ?, MONTHLY_PAYMENT = ?, "
                        + "DECLINE_REASONS = ?, DECISION_DATE = ? WHERE ID = ?",
                a.getStatus(), a.getRiskTier(), a.getInterestRate(), a.getMonthlyPayment(), a.getDeclineReasons(),
                a.getDecisionDate() == null ? null : new Timestamp(a.getDecisionDate().getTime()), a.getId());
    }

    public LoanApplication findById(Long id) {
        List<LoanApplication> results = jdbcTemplate.query("SELECT " + COLUMNS + " FROM LOAN_APPLICATION WHERE ID = ?",
                new LoanApplicationRowMapper(), id);
        return results.isEmpty() ? null : results.get(0);
    }

    /** Branch staff search by applicant name (partial match). */
    public List<LoanApplication> findByApplicantName(String name) {
        String sql = "SELECT " + COLUMNS + " FROM LOAN_APPLICATION WHERE UPPER(APPLICANT_NAME) LIKE '%"
                + name.toUpperCase() + "%' ORDER BY CREATED_DATE DESC";
        return jdbcTemplate.query(sql, new LoanApplicationRowMapper());
    }

    public int countByStatus(String status) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM LOAN_APPLICATION WHERE STATUS = ?",
                Integer.class, status);
        return count == null ? 0 : count;
    }

    static class LoanApplicationRowMapper implements RowMapper<LoanApplication> {
        @Override
        public LoanApplication mapRow(ResultSet rs, int rowNum) throws SQLException {
            LoanApplication a = new LoanApplication();
            a.setId(rs.getLong("ID"));
            a.setApplicantName(rs.getString("APPLICANT_NAME"));
            a.setSsnLast4(rs.getString("SSN_LAST4"));
            a.setEmail(rs.getString("EMAIL"));
            a.setAnnualIncome(rs.getBigDecimal("ANNUAL_INCOME"));
            a.setMonthlyDebts(rs.getBigDecimal("MONTHLY_DEBTS"));
            a.setCreditScore(rs.getInt("CREDIT_SCORE"));
            a.setRequestedAmount(rs.getBigDecimal("REQUESTED_AMOUNT"));
            a.setTermMonths(rs.getInt("TERM_MONTHS"));
            a.setPurpose(rs.getString("PURPOSE"));
            a.setCollateralValue(rs.getBigDecimal("COLLATERAL_VALUE"));
            a.setStatus(rs.getString("STATUS"));
            a.setRiskTier(rs.getString("RISK_TIER"));
            a.setInterestRate(rs.getBigDecimal("INTEREST_RATE"));
            a.setMonthlyPayment(rs.getBigDecimal("MONTHLY_PAYMENT"));
            a.setDeclineReasons(rs.getString("DECLINE_REASONS"));
            a.setBranchCode(rs.getString("BRANCH_CODE"));
            a.setCreatedDate(rs.getTimestamp("CREATED_DATE"));
            a.setDecisionDate(rs.getTimestamp("DECISION_DATE"));
            return a;
        }
    }
}
