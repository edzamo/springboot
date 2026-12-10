package com.ezamora.web;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FruitApiTests {

    @Autowired MockMvc mvc;

    private static final String APPLE = "{\"name\":\"Manzana\",\"price\":0.50}";

    private String createApple() throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/fruits").contentType(MediaType.APPLICATION_JSON).content(APPLE))
            .andExpect(status().isCreated()).andReturn();
        return r.getResponse().getHeader("Location");
    }

    @Test
    void create_returns201_andLocation() throws Exception {
        mvc.perform(post("/api/v1/fruits").contentType(MediaType.APPLICATION_JSON).content(APPLE))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/v1/fruits/")))
            .andExpect(jsonPath("$.name").value("Manzana"));
    }

    @Test
    void read_update_delete_flow() throws Exception {
        String location = createApple();
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(0.50));
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Manzana roja\",\"price\":0.60}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Manzana roja"));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void notFound_isProblemDetail() throws Exception {
        mvc.perform(get("/api/v1/fruits/9999"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
            .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidBody_is400_withProblemDetail() throws Exception {
        mvc.perform(post("/api/v1/fruits").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"price\":-1}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void queryParams_filterAndPaginate() throws Exception {
        createApple();
        mvc.perform(post("/api/v1/fruits").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Mango\",\"price\":2.00}")).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/fruits").param("minPrice", "1.00").param("size", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].name").value("Mango"));
    }

    @Test
    void upload_acceptsMultipart() throws Exception {
        String location = createApple();
        var file = new MockMultipartFile("file", "manzana.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart(location + "/image").file(file))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bytes").value(3))
            .andExpect(jsonPath("$.filename").value("manzana.png"));
    }

    @Test
    void cors_allowsConfiguredOrigin_only() throws Exception {
        mvc.perform(options("/api/v1/fruits").header("Origin", "http://localhost:4200").header("Access-Control-Request-Method", "GET"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(options("/api/v1/fruits").header("Origin", "http://malo.example").header("Access-Control-Request-Method", "GET"))
            .andExpect(status().isForbidden());
    }

    @Test
    void openApiDocument_isPublished() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.paths['/api/v1/fruits']").exists());
    }
}
