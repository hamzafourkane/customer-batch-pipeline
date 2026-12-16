package com.customer.batch.batch.processor;

import com.customer.batch.domain.Customer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerItemProcessorTest {

    private final CustomerItemProcessor processor = new CustomerItemProcessor();

    @Test
    void shouldNormalizeCustomerFields() {
        Customer input = new Customer(null, "  doe ", " Jane ", " Jane.Doe@Example.COM ");

        Customer result = processor.process(input);

        assertThat(result).isNotNull();
        assertThat(result.getLastName()).isEqualTo("DOE");
        assertThat(result.getFirstName()).isEqualTo("JANE");
        assertThat(result.getEmail()).isEqualTo("jane.doe@example.com");
    }

    @Test
    void shouldFilterOutNullOrIncompleteCustomers() {
        assertThat(processor.process(null)).isNull();
        assertThat(processor.process(new Customer(null, "", "Jane", "jane@example.com"))).isNull();
        assertThat(processor.process(new Customer(null, "Doe", "  ", "jane@example.com"))).isNull();
        assertThat(processor.process(new Customer(null, "Doe", "Jane", null))).isNull();
    }
}
