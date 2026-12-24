package com.aurenor.los.web;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class LoanApplicationApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    public void getsSeededApplication() throws Exception {
        mvc.perform(get("/api/loans/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicantName").value("Rosa Delacroix-Hart"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    public void submitsAndDecidesAnApplication() throws Exception {
        String body = "{\"applicantName\":\"Nadia Fairbrook\",\"ssnLast4\":\"5521\",\"annualIncome\":110000,"
                + "\"monthlyDebts\":700,\"creditScore\":765,\"requestedAmount\":18000,\"termMonths\":48,"
                + "\"purpose\":\"PERSONAL\",\"branchCode\":\"BR001\"}";
        mvc.perform(post("/api/loans/applications").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
        mvc.perform(post("/api/loans/applications/6/decision"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.riskTier").value("A"));
    }

    @Test
    public void rejectsInvalidApplication() throws Exception {
        mvc.perform(post("/api/loans/applications").contentType(MediaType.APPLICATION_JSON).content("{\"creditScore\":700}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void searchesByName() throws Exception {
        mvc.perform(get("/api/loans/applications").param("name", "reinholt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].applicantName").value("Tomasz Reinholt"));
    }

    @Test
    public void producesAdverseActionNotice() throws Exception {
        mvc.perform(get("/api/loans/applications/2/adverse-action-notice"))
                .andExpect(status().isOk());
    }
}
