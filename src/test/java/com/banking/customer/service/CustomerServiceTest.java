package com.banking.customer.service;

import com.banking.customer.api.CreateCustomerRequest;
import com.banking.customer.domain.Customer;
import com.banking.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void duplicateEmailIsRejectedWithoutSavingOrPublishingEvent() {
        String email = "already-used@example.com";
        when(customerRepository.existsByEmailIgnoreCase(email)).thenReturn(true);

        CreateCustomerRequest request = new CreateCustomerRequest(
                "Asha",
                "Rao",
                email,
                "555-0100"
        );

        assertThrows(EmailAlreadyUsedException.class, () -> customerService.create(request));
        verify(customerRepository, never()).save(any(Customer.class));
        verify(eventPublisher, never()).publishEvent(any());
    }
}
