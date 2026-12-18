package com.lokesh.customermanagement.exception;

import com.lokesh.customermanagement.customer.CustomerController;
import com.lokesh.customermanagement.customer.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void returnsNotFoundErrorResponse() throws Exception {
        when(customerService.getCustomerById(42L))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 42"));

        mockMvc.perform(get("/api/customers/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Customer not found with id: 42"))
                .andExpect(jsonPath("$.path").value("/api/customers/42"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());

        verify(customerService).getCustomerById(42L);
    }

    @Test
    void returnsConflictErrorResponseForDuplicateEmail() throws Exception {
        when(customerService.createCustomer(
                new com.lokesh.customermanagement.customer.CreateCustomerRequest(
                        "Alex Smith", "alex@example.com", "+1 555-0101"
                )
        )).thenThrow(new DuplicateResourceException(
                "A customer with email 'alex@example.com' already exists"
        ));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Smith",
                                  "email": "alex@example.com",
                                  "phone": "+1 555-0101"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("A customer with email 'alex@example.com' already exists"))
                .andExpect(jsonPath("$.path").value("/api/customers"))
                .andExpect(jsonPath("$.validationErrors").doesNotExist());
    }

    @Test
    void returnsBadRequestWithFieldValidationMessages() throws Exception {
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

        verifyNoInteractions(customerService);
    }
}
