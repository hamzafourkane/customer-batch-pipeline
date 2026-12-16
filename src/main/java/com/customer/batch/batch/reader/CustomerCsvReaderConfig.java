package com.customer.batch.batch.reader;

import com.customer.batch.batch.config.BatchProperties;
import com.customer.batch.domain.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the CSV {@link FlatFileItemReader} for customer ingestion.
 */
@Slf4j
@Configuration
public class CustomerCsvReaderConfig {

    @Bean
    public FlatFileItemReader<Customer> customerCsvReader(BatchProperties properties) {
        log.info("Initializing CSV reader for resource: {}", properties.inputFile());
        return new FlatFileItemReaderBuilder<Customer>()
                .name("customerCsvReader")
                .resource(properties.inputFile())
                .linesToSkip(1)
                .delimited()
                .names("lastName", "firstName", "email")
                .targetType(Customer.class)
                .build();
    }
}
