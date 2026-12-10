package com.ezamora.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityJwtApplicationTests {

    @Autowired MockMvc mvc;

    @Test
    void publicEndpointNeedsNoToken() throws Exception {
        mvc.perform(get("/api/public/ping")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutTokenIs401() throws Exception {
        mvc.perform(get("/api/me"))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void tokenEndpointRejectsBadPassword() throws Exception {
        mvc.perform(post("/auth/token").with(httpBasic("ana", "mala")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void fullFlow_basicLogin_thenBearerToken() throws Exception {
        String body = mvc.perform(post("/auth/token").with(httpBasic("ana", "user123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token_type").value("Bearer"))
            .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.access_token");

        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user").value("ana"))
            .andExpect(jsonPath("$.roles[0]").value("USER"));
    }

    @Test
    void userRoleCannotReachAdminRoute() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminRoleReachesAdminRoute() throws Exception {
        mvc.perform(get("/api/admin/stats")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
            .andExpect(status().isOk());
    }

    @Test
    void methodSecurity_ownerOnly() throws Exception {
        mvc.perform(get("/api/reports/ana").with(jwt().jwt(j -> j.subject("ana"))))
            .andExpect(status().isOk());
        mvc.perform(get("/api/reports/root").with(jwt().jwt(j -> j.subject("ana"))))
            .andExpect(status().isForbidden());
    }
}
