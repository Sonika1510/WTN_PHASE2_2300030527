package edu.capstone.productservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void searchFiltersAndOnlyOwnerCanEditProduct() throws Exception {
        var farmerId = UUID.randomUUID().toString();
        var body = """
                {"name":"Basmati Rice","category":"RICE","description":"Organic long grain",
                 "pricePerKg":80.00,"minimumOrderQuantityKg":5.0,"organic":true,
                 "harvestDate":"2026-11-10","image":"https://example.com/rice.jpg","farmerDistrict":"Nashik"}
                """;
        var result = mvc.perform(post("/products").with(auth(farmerId, "FARMER"))
                        .header("X-User-Id", farmerId).header("X-User-Role", "FARMER")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        var productId = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/products").param("keyword", "basmati").param("category", "RICE")
                        .param("minPrice", "70").param("organic", "true").param("district", "nashik")
                        .param("sortBy", "price").param("direction", "desc").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Basmati Rice"));

        var otherFarmer = UUID.randomUUID().toString();
        mvc.perform(put("/products/" + productId).with(auth(otherFarmer, "FARMER"))
                        .header("X-User-Id", otherFarmer).header("X-User-Role", "FARMER")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        var updated = body.replace("Basmati Rice", "Premium Basmati");
        mvc.perform(put("/products/" + productId).with(auth(farmerId, "FARMER")).header("X-User-Id", farmerId)
                        .header("X-User-Role", "FARMER").contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Premium Basmati"));
        mvc.perform(patch("/products/" + productId + "/deactivate").with(auth(farmerId, "FARMER"))
                        .header("X-User-Id", farmerId).header("X-User-Role", "FARMER"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/products").param("keyword", "premium"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void invalidPaginationReturnsBadRequest() throws Exception {
        expectBadPagination("page", "-1");
        expectBadPagination("size", "0");
        expectBadPagination("size", "101");
    }

    @Test
    void paginationAcceptsBoundsAndDefaults() throws Exception {
        mvc.perform(get("/products").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1));

        mvc.perform(get("/products").param("page", "0").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(100));

        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void customerCannotAddProductOrForgeFarmerRoleHeader() throws Exception {
        var body = """
                {"name":"Rice","category":"RICE","description":"Rice",
                 "pricePerKg":80.00,"minimumOrderQuantityKg":5.0,"organic":false,
                 "harvestDate":"2026-11-10","farmerDistrict":"Nashik"}
                """;
        for (var role : java.util.List.of("CUSTOMER", "RETAILER", "WHOLESALER")) {
            var buyerId = UUID.randomUUID().toString();
            mvc.perform(post("/products").with(auth(buyerId, role))
                            .header("X-User-Id", buyerId).header("X-User-Role", role)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isForbidden());
        }
        var customerId = UUID.randomUUID().toString();
        mvc.perform(post("/products").with(auth(customerId, "CUSTOMER"))
                        .header("X-User-Id", customerId).header("X-User-Role", "FARMER")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    private void expectBadPagination(String parameter, String value) throws Exception {
        mvc.perform(get("/products").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.path").value("/products"))
                .andExpect(jsonPath("$.fieldErrors").isMap())
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    private static RequestPostProcessor auth(String userId, String role) {
        return jwt().jwt(token -> token.subject(userId).claim("role", role))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
