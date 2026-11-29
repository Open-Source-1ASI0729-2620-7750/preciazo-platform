package com.preciazo.platform;

import com.jayway.jsonpath.JsonPath;
import com.preciazo.platform.routing.infrastructure.external.OsrmRoutingClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:merchant-access;MODE=MySQL;DB_CLOSE_DELAY=-1")
class MerchantAccessApiTest {
    private static final String STORE = "/api/v1/merchant/store";
    private static final String INVENTORY = "/api/v1/merchant/inventory";
    private static final String PROMOTIONS = "/api/v1/merchant/promotions";
    private static final String SUMMARY = "/api/v1/analytics/merchant-summary";
    private static final String PASSWORD = "Synthetic-test-passphrase-2026!";

    @Autowired MockMvc mvc;
    @MockitoBean OsrmRoutingClient routingClient;

    @Test
    void onlyMerchantsCanUseTheMerchantPortal() throws Exception {
        String buyer = newAccount("scope-buyer@example.test", "ROLE_BUYER");
        mvc.perform(get(STORE)).andExpect(status().isUnauthorized());
        mvc.perform(get(STORE).header("Authorization", buyer)).andExpect(status().isForbidden());
        mvc.perform(post(INVENTORY).header("Authorization", buyer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productName":"Rice","category":"Food","price":4.50}
                                """))
                .andExpect(status().isForbidden());
        mvc.perform(get(SUMMARY).header("Authorization", buyer)).andExpect(status().isForbidden());
    }

    @Test
    void merchantsCreateAndOperateSeparateStores() throws Exception {
        String first = newAccount("first-shop@example.test", "ROLE_MERCHANT");
        String second = newAccount("second-shop@example.test", "ROLE_MERCHANT");
        mvc.perform(get(STORE).header("Authorization", first)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/shopping-lists").header("Authorization", first))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users").header("Authorization", first)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users/me").header("Authorization", first)).andExpect(status().isOk());

        updateStore(first, "First Shop", "12345678901");
        updateStore(second, "Second Shop", "12345678902");
        updateStore(first, "First Shop Updated", "12345678901");
        mvc.perform(get(STORE).header("Authorization", first))
                .andExpect(status().isOk()).andExpect(jsonPath("$.businessName").value("First Shop Updated"));
        mvc.perform(get(STORE).header("Authorization", second))
                .andExpect(status().isOk()).andExpect(jsonPath("$.businessName").value("Second Shop"));

        String item = mvc.perform(post(INVENTORY).header("Authorization", first)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productName":"Rice","category":"Food","price":4.50}
                                """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int itemId = JsonPath.read(item, "$.id");
        mvc.perform(get(INVENTORY).header("Authorization", second))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(patch(INVENTORY + "/" + itemId).header("Authorization", second)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"OUT_OF_STOCK"}
                                """))
                .andExpect(status().isNotFound());
        mvc.perform(patch(INVENTORY + "/" + itemId).header("Authorization", first)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"OUT_OF_STOCK"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OUT_OF_STOCK"));

        String promotion = mvc.perform(post(PROMOTIONS).header("Authorization", first)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productName":"Rice","promoPrice":3.50,"originalPrice":4.50}
                                """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int promotionId = JsonPath.read(promotion, "$.id");
        mvc.perform(get(PROMOTIONS).header("Authorization", second))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get(SUMMARY).header("Authorization", second))
                .andExpect(status().isOk()).andExpect(jsonPath("$.storeName").value("Second Shop"))
                .andExpect(jsonPath("$.totalInventoryItems").value(0));
        mvc.perform(delete(PROMOTIONS + "/" + promotionId).header("Authorization", second))
                .andExpect(status().isNotFound());
        mvc.perform(delete(PROMOTIONS + "/" + promotionId).header("Authorization", first))
                .andExpect(status().isNoContent());
    }

    @Test
    void publicRegistrationRejectsAdministratorRoles() throws Exception {
        mvc.perform(post("/api/v1/authentication/sign-up").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email":"restricted-role@example.test","fullName":"Test Account",
                         "password":"Synthetic-test-passphrase-2026!","roles":["ROLE_ADMIN"]}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private String newAccount(String email, String role) throws Exception {
        mvc.perform(post("/api/v1/authentication/sign-up").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email":"%s","fullName":"Test Account","password":"%s","roles":["%s"]}
                        """.formatted(email, PASSWORD, role)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.roles[0]").value(role));
        String session = mvc.perform(post("/api/v1/authentication/sign-in")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(session, "$.token");
    }

    private void updateStore(String authorization, String name, String ruc) throws Exception {
        mvc.perform(put(STORE).header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"businessName":"%s","ruc":"%s","address":"Test address","phone":"555-0100",
                                 "scheduleWeek":"08:00 - 18:00","scheduleSat":"08:00 - 12:00","scheduleSun":"Closed"}
                                """.formatted(name, ruc)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.businessName").value(name));
    }
}
