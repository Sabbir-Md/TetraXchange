package com.tetraxchange.admin.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.tetraxchange.admin.api.IntegrationStatusController.class)
@Import(SecurityConfig.class)
class AdminSecurityConfigTest {
    @Autowired MockMvc mvc;
    @MockBean JwtDecoder jwtDecoder;
    @Test void anonymousIsUnauthorized() throws Exception {
        mvc.perform(get("/admin/IntegrationStatus")).andExpect(status().isUnauthorized());
    }
    @Test @WithMockUser(roles = "BUYER") void buyerIsForbidden() throws Exception {
        mvc.perform(get("/admin/IntegrationStatus")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles = "SELLER") void sellerIsForbidden() throws Exception {
        mvc.perform(get("/admin/IntegrationStatus")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles = "ADMIN") void adminCanReadStatus() throws Exception {
        mvc.perform(get("/admin/IntegrationStatus")).andExpect(status().isOk());
    }
}