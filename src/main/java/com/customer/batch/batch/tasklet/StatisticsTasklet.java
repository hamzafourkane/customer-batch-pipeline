package com.customer.batch.batch.tasklet;

import com.customer.batch.batch.config.BatchJobConfig;
import com.customer.batch.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

/**
 * Aggregates customer statistics from the database and stores them in the job execution context.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatisticsTasklet implements Tasklet {

    private final CustomerRepository customerRepository;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        long totalCustomers = customerRepository.count();

        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .putLong(BatchJobConfig.TOTAL_CUSTOMERS_CONTEXT_KEY, totalCustomers);

        log.info("Aggregated customer statistics: totalCustomers={}", totalCustomers);
        return RepeatStatus.FINISHED;
    }
}
