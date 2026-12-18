package com.lokesh.customermanagement.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createsCustomerAndReturnsCreated() throws Exception {
        CreateCustomerRequest request =
                new CreateCustomerRequest("Alex Smith", "alex@example.com", "+1 555-0101");
        when(customerService.createCustomer(request)).thenReturn(customerResponse(1L));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Smith",
                                  "email": "alex@example.com",
                                  "phone": "+1 555-0101"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alex@example.com"));

        verify(customerService).createCustomer(request);
    }

    @Test
    void retrievesCustomerById() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(customerResponse(1L));

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alex Smith"));

        verify(customerService).getCustomerById(1L);
    }

    @Test
    void retrievesAllCustomers() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(customerResponse(1L)));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].email").value("alex@example.com"));

        verify(customerService).getAllCustomers();
    }

    @Test
    void updatesCustomer() throws Exception {
        UpdateCustomerRequest request =
                new UpdateCustomerRequest("Alex Smith", "alex@example.com", "+1 555-0101");
        when(customerService.updateCustomer(1L, request)).thenReturn(customerResponse(1L));

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Smith",
                                  "email": "alex@example.com",
                                  "phone": "+1 555-0101"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alex@example.com"));

        verify(customerService).updateCustomer(1L, request);
    }

    @Test
    void deletesCustomerAndReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(customerService).deleteCustomer(1L);
    }

    @Test
    void rejectsInvalidCreateRequestWithoutCallingService() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "phone": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }

    @Test
    void rejectsInvalidUpdateRequestWithoutCallingService() throws Exception {
        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alex Smith",
                                  "email": "not-an-email",
                                  "phone": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }

    private CustomerResponse customerResponse(Long id) {
        Instant timestamp = Instant.parse("2026-01-01T00:00:00Z");
        return new CustomerResponse(
                id,
                "Alex Smith",
                "alex@example.com",
                "+1 555-0101",
                timestamp,
                timestamp
        );
    }
}
