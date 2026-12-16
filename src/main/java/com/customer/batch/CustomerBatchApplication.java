package com.customer.batch;

import com.customer.batch.batch.config.BatchProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the Customer Batch Pipeline application.
 */
@SpringBootApplication
@EnableConfigurationProperties(BatchProperties.class)
public class CustomerBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerBatchApplication.class, args);
    }
}
