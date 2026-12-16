package com.customer.batch.batch.step;

import com.customer.batch.batch.tasklet.StatisticsTasklet;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configures the statistics aggregation step.
 */
@Configuration
public class StatisticsStepConfig {

    @Bean
    public Step statisticsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            StatisticsTasklet statisticsTasklet) {
        return new StepBuilder("statisticsStep", jobRepository)
                .tasklet(statisticsTasklet, transactionManager)
                .build();
    }
}
