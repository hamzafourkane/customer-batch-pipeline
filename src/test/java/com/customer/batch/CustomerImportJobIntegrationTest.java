package com.customer.batch;

import com.customer.batch.domain.Customer;
import com.customer.batch.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CustomerImportJobIntegrationTest {

    @TempDir
    static Path tempDir;

    private static Path reportPath;

    @Autowired
    private CustomerRepository customerRepository;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        reportPath = tempDir.resolve("customer-import-report.pdf");
        registry.add("app.batch.report-output", () -> reportPath.toString());
    }

    @Test
    void shouldImportCustomersNormalizeDataAndGeneratePdfReport() throws Exception {
        List<Customer> customers = customerRepository.findAll();

        assertThat(customers).hasSize(3);
        assertThat(customers)
                .extracting(Customer::getLastName)
                .containsExactlyInAnyOrder("MOHAMMED", "RACHID", "NOUR");
        assertThat(customers)
                .extracting(Customer::getEmail)
                .allMatch(email -> email.equals(email.toLowerCase()));

        assertThat(Files.exists(reportPath)).isTrue();
        assertThat(Files.size(reportPath)).isGreaterThan(0L);
    }
}
