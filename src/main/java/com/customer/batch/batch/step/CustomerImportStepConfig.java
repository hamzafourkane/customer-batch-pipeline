package com.customer.batch.batch.step;

import com.customer.batch.batch.config.BatchProperties;
import com.customer.batch.domain.Customer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configures the chunk-oriented step that imports customer records from CSV into the database.
 */
@Configuration
public class CustomerImportStepConfig {

    @Bean
    public Step importCustomersStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            BatchProperties properties,
            FlatFileItemReader<Customer> customerCsvReader,
            ItemProcessor<Customer, Customer> customerItemProcessor,
            JdbcBatchItemWriter<Customer> customerJdbcWriter) {
        return new StepBuilder("importCustomersStep", jobRepository)
                .<Customer, Customer>chunk(properties.chunkSize())
                .transactionManager(transactionManager)
                .reader(customerCsvReader)
                .processor(customerItemProcessor)
                .writer(customerJdbcWriter)
                .build();
    }
}
