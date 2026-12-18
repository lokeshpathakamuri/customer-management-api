package com.lokesh.customermanagement.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CustomerRepositoryTests {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void findsCustomerByEmail() {
        CustomerEntity customer = customerRepository.saveAndFlush(
                new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101")
        );

        assertThat(customerRepository.findByEmail("alex@example.com"))
                .isPresent()
                .get()
                .extracting(CustomerEntity::getId)
                .isEqualTo(customer.getId());
    }

    @Test
    void checksWhetherEmailExists() {
        customerRepository.saveAndFlush(
                new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101")
        );

        assertThat(customerRepository.existsByEmail("alex@example.com")).isTrue();
        assertThat(customerRepository.existsByEmail("missing@example.com")).isFalse();
    }

    @Test
    void checksEmailExistsForAnotherCustomerButExcludesProvidedId() {
        CustomerEntity customer = customerRepository.saveAndFlush(
                new CustomerEntity("Alex Smith", "alex@example.com", "+1 555-0101")
        );
        CustomerEntity otherCustomer = customerRepository.saveAndFlush(
                new CustomerEntity("Jamie Doe", "jamie@example.com", "+1 555-0102")
        );

        assertThat(customerRepository.existsByEmailAndIdNot("alex@example.com", customer.getId()))
                .isFalse();
        assertThat(customerRepository.existsByEmailAndIdNot("alex@example.com", otherCustomer.getId()))
                .isTrue();
        assertThat(customerRepository.existsByEmailAndIdNot("missing@example.com", customer.getId()))
                .isFalse();
    }
}
