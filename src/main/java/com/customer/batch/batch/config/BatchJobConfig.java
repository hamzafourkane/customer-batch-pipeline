package com.customer.batch.batch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines the sequential batch job orchestrating ingestion, statistics aggregation, and reporting.
 */
@Configuration
public class BatchJobConfig {

    public static final String TOTAL_CUSTOMERS_CONTEXT_KEY = "totalCustomers";

    @Bean
    public Job customerImportJob(
            JobRepository jobRepository,
            Step importCustomersStep,
            Step statisticsStep,
            Step pdfReportStep) {
        return new JobBuilder("customerImportJob", jobRepository)
                .start(importCustomersStep)
                .next(statisticsStep)
                .next(pdfReportStep)
                .build();
    }
}
