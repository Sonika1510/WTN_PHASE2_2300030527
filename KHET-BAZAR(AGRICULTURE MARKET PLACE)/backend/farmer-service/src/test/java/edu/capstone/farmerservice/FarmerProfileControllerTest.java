package edu.capstone.farmerservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class FarmerProfileControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void profileReturnsMaskedBankAccount() throws Exception {
        var farmerId = UUID.randomUUID().toString();
        var body = """
                {"farmName":"Green Acres","village":"Rampur","district":"Nashik","state":"Maharashtra",
                 "cropsGrown":["Rice","Wheat"],"bankName":"Co-op Bank","bankIfsc":"COOP0001",
                 "bankAccountNumber":"123456789012"}
                """;

        mvc.perform(post("/farmers/me").with(auth(farmerId)).header("X-User-Id", farmerId).header("X-User-Role", "FARMER")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bankAccountMasked").value("********9012"));
        mvc.perform(get("/farmers/me").with(auth(farmerId)).header("X-User-Id", farmerId).header("X-User-Role", "FARMER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bankAccountNumber").doesNotExist());

        var updated = body.replace("Green Acres", "Green Fields");
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/farmers/me").with(auth(farmerId))
                        .header("X-User-Id", farmerId).header("X-User-Role", "FARMER")
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.farmName").value("Green Fields"));
    }

    private static RequestPostProcessor auth(String userId) {
        return jwt().jwt(token -> token.subject(userId).claim("role", "FARMER"))
                .authorities(new SimpleGrantedAuthority("ROLE_FARMER"));
    }
}
