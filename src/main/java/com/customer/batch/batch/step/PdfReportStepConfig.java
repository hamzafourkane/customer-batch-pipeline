package com.customer.batch.batch.step;

import com.customer.batch.batch.tasklet.PdfReportTasklet;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configures the PDF report generation step.
 */
@Configuration
public class PdfReportStepConfig {

    @Bean
    public Step pdfReportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            PdfReportTasklet pdfReportTasklet) {
        return new StepBuilder("pdfReportStep", jobRepository)
                .tasklet(pdfReportTasklet, transactionManager)
                .build();
    }
}
