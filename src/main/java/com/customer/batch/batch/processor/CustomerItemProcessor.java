package com.customer.batch.batch.processor;

import com.customer.batch.domain.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Normalizes and validates incoming {@link Customer} records prior to persistence.
 * Records with missing mandatory fields are filtered out.
 */
@Slf4j
@Component
public class CustomerItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        if (customer == null
                || !StringUtils.hasText(customer.getLastName())
                || !StringUtils.hasText(customer.getFirstName())
                || !StringUtils.hasText(customer.getEmail())) {
            log.warn("Skipping invalid customer record with missing required fields: {}", customer);
            return null;
        }

        Customer normalized = new Customer();
        normalized.setId(customer.getId());
        normalized.setLastName(customer.getLastName().trim().toUpperCase(Locale.ROOT));
        normalized.setFirstName(customer.getFirstName().trim().toUpperCase(Locale.ROOT));
        normalized.setEmail(customer.getEmail().trim().toLowerCase(Locale.ROOT));
        return normalized;
    }
}
