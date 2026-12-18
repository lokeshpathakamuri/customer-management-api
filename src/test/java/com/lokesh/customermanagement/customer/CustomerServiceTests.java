package com.lokesh.customermanagement.customer;

import com.lokesh.customermanagement.exception.DuplicateResourceException;
import com.lokesh.customermanagement.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTests {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createsCustomer() {
        CreateCustomerRequest request =
                new CreateCustomerRequest("Alex Smith", "alex@example.com", "+1 555-0101");
        CustomerEntity customer = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        CustomerResponse response = response(1L, "Alex Smith", "alex@example.com");

        when(customerRepository.existsByEmail(request.email())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        assertThat(customerService.createCustomer(request)).isEqualTo(response);

        verify(customerRepository).existsByEmail(request.email());
        verify(customerMapper).toEntity(request);
        verify(customerRepository).save(customer);
        verify(customerMapper).toResponse(customer);
    }

    @Test
    void rejectsCreationWhenEmailAlreadyExists() {
        CreateCustomerRequest request =
                new CreateCustomerRequest("Alex Smith", "alex@example.com", "+1 555-0101");
        when(customerRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("alex@example.com");

        verify(customerRepository).existsByEmail(request.email());
        verifyNoInteractions(customerMapper);
    }

    @Test
    void retrievesCustomerById() {
        CustomerEntity customer = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        CustomerResponse response = response(1L, "Alex Smith", "alex@example.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(response);

        assertThat(customerService.getCustomerById(1L)).isEqualTo(response);
    }

    @Test
    void rejectsRetrievalWhenCustomerDoesNotExist() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("1");

        verifyNoInteractions(customerMapper);
    }

    @Test
    void retrievesAllCustomers() {
        CustomerEntity first = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        CustomerEntity second = new CustomerEntity("Jamie Doe", "jamie@example.com", "+1 555-0102");
        CustomerResponse firstResponse = response(1L, "Alex Smith", "alex@example.com");
        CustomerResponse secondResponse = response(2L, "Jamie Doe", "jamie@example.com");
        when(customerRepository.findAll()).thenReturn(List.of(first, second));
        when(customerMapper.toResponse(first)).thenReturn(firstResponse);
        when(customerMapper.toResponse(second)).thenReturn(secondResponse);

        assertThat(customerService.getAllCustomers())
                .containsExactly(firstResponse, secondResponse);
    }

    @Test
    void updatesCustomer() {
        UpdateCustomerRequest request =
                new UpdateCustomerRequest("Alex Jones", "alex.jones@example.com", "+1 555-0103");
        CustomerEntity customer = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        CustomerResponse response = response(1L, "Alex Jones", "alex.jones@example.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailAndIdNot(request.email(), 1L)).thenReturn(false);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        assertThat(customerService.updateCustomer(1L, request)).isEqualTo(response);

        verify(customerRepository).existsByEmailAndIdNot(request.email(), 1L);
        verify(customerMapper).updateEntity(customer, request);
    }

    @Test
    void rejectsUpdateWhenCustomerDoesNotExist() {
        UpdateCustomerRequest request =
                new UpdateCustomerRequest("Alex Jones", "alex.jones@example.com", "+1 555-0103");
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateCustomer(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(customerMapper);
    }

    @Test
    void rejectsUpdateWhenEmailBelongsToAnotherCustomer() {
        UpdateCustomerRequest request =
                new UpdateCustomerRequest("Alex Jones", "jamie@example.com", "+1 555-0103");
        CustomerEntity customer = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailAndIdNot(request.email(), 1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateCustomer(1L, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("jamie@example.com");

        verifyNoInteractions(customerMapper);
    }

    @Test
    void deletesCustomer() {
        CustomerEntity customer = new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    void rejectsDeletionWhenCustomerDoesNotExist() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deleteCustomer(1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(customerMapper);
    }

    private CustomerResponse response(Long id, String name, String email) {
        return new CustomerResponse(id, name, email, "+1 555-0101", null, null);
    }
}
