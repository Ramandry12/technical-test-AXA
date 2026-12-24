package com.catalog;

import com.catalog.support.AsyncMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void endToEndFlowAndOpenApiDocs() throws Exception {
        // OpenAPI docs endpoint is publicly accessible
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());

        // Register & login
        AsyncMvc.perform(mvc, post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"citra","email":"citra@example.com","password":"Secret@123"}
                                """))
                .andExpect(status().isCreated());

        String loginRes = AsyncMvc.perform(mvc, post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"citra@example.com","password":"Secret@123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String auth = "Bearer " + json.readTree(loginRes).get("token").asText();

        // Create product
        String created = AsyncMvc.perform(mvc, post("/api/products")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mechanical Keyboard","description":"Tactile","price":120.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        int id = json.readTree(created).get("id").asInt();

        // Search
        AsyncMvc.perform(mvc, get("/api/products/search")
                        .param("name", "keyboard").param("minPrice", "50").param("maxPrice", "200")
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));

        // Update & verify cache eviction
        AsyncMvc.perform(mvc, put("/api/products/" + id)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mechanical Keyboard v2","description":"Hot-swap","price":140.00}
                                """))
                .andExpect(status().isOk());

        AsyncMvc.perform(mvc, get("/api/products/" + id).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mechanical Keyboard v2"));

        // Delete & confirm 404
        AsyncMvc.perform(mvc, delete("/api/products/" + id).header("Authorization", auth))
                .andExpect(status().isNoContent());

        AsyncMvc.perform(mvc, get("/api/products/" + id).header("Authorization", auth))
                .andExpect(status().isNotFound());
    }
}
