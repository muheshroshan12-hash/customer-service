package com.banking.customer.event;

import java.util.UUID;

public record CustomerCreatedEvent(UUID customerId) {
}
