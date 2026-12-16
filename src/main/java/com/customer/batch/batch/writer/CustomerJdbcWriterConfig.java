package com.customer.batch.batch.writer;

import com.customer.batch.domain.Customer;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Configures the JDBC batch writer persisting {@link Customer} records into the database.
 */
@Configuration
public class CustomerJdbcWriterConfig {

    @Bean
    public JdbcBatchItemWriter<Customer> customerJdbcWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Customer>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO customers (last_name, first_name, email)
                        VALUES (:lastName, :firstName, :email)
                        """)
                .beanMapped()
                .build();
    }
}
