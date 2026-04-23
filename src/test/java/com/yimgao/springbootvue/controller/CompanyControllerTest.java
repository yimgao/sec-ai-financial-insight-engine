package com.yimgao.springbootvue.controller;

import com.yimgao.springbootvue.service.CompanyService;
import com.yimgao.springbootvue.web.dto.CompanyResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CompanyController.class)
class CompanyControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyService companyService;

    @Test
    void getCompanyReturnsSuccessEnvelope() throws Exception {
        when(companyService.getCompany("NVDA")).thenReturn(new CompanyResponse(1L, "0001045810", "NVDA", "NVIDIA CORP", "Semiconductors"));
        mockMvc.perform(get("/api/v1/companies/NVDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.ticker").value("NVDA"));
    }
}
