package com.lokesh.customermanagement.customer;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void completesCustomerCrudLifecycle() throws Exception {
        String email = uniqueEmail();
        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Alex Smith", email, "+1 555-0101")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alex Smith"))
                .andExpect(jsonPath("$.email").value(email))
                .andReturn();

        Number idValue = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
        long customerId = idValue.longValue();

        mockMvc.perform(get("/api/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.name").value("Alex Smith"))
                .andExpect(jsonPath("$.email").value(email));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem(email)));

        mockMvc.perform(put("/api/customers/{id}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerJson("Alex Jones", email, "+1 555-0102")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.name").value("Alex Jones"))
                .andExpect(jsonPath("$.phone").value("+1 555-0102"));

        mockMvc.perform(delete("/api/customers/{id}", customerId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{id}", customerId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Customer not found with id: " + customerId))
                .andExpect(jsonPath("$.path").value("/api/customers/" + customerId))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());
    }

    @Test
    void rejectsCreationWhenEmailAlreadyExists() throws Exception {
        String email = uniqueEmail();
        String request = customerJson("Alex Smith", email, "+1 555-0101");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("A customer with email '" + email + "' already exists"))
                .andExpect(jsonPath("$.path").value("/api/customers"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());
    }

    @Test
    void rejectsInvalidCustomerRequest() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "phone": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.path").value("/api/customers"))
                .andExpect(jsonPath("$.validationErrors.name[0]").value("Name is required"))
                .andExpect(jsonPath("$.validationErrors.email[0]").value("Email must be valid"))
                .andExpect(jsonPath("$.validationErrors.phone[0]")
                        .value("Phone must contain 7 to 20 digits and valid phone characters"));
    }

    private String uniqueEmail() {
        return "customer-" + UUID.randomUUID() + "@example.com";
    }

    private String customerJson(String name, String email, String phone) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "phone": "%s"
                }
                """.formatted(name, email, phone);
    }
}
