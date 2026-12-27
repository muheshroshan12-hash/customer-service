package com.banking.customer.service;

import com.banking.customer.api.CreateCustomerRequest;
import com.banking.customer.api.CustomerResponse;
import com.banking.customer.domain.Customer;
import com.banking.customer.event.CustomerCreatedEvent;
import com.banking.customer.repository.CustomerRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CustomerService(
            CustomerRepository customerRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    public CustomerResponse create(CreateCustomerRequest request) {
        if (customerRepository.existsByEmailIgnoreCase(request.email())) {
            throw new EmailAlreadyUsedException(request.email());
        }

        Customer customer = new Customer(
                request.firstName().trim(),
                request.lastName().trim(),
                request.email().trim(),
                request.phone() == null ? null : request.phone().trim()
        );
        Customer savedCustomer = customerRepository.save(customer);
        eventPublisher.publishEvent(new CustomerCreatedEvent(savedCustomer.getId()));
        return CustomerResponse.from(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {
        return customerRepository.findById(id)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
