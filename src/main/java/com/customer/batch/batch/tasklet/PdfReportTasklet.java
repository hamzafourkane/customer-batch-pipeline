package com.customer.batch.batch.tasklet;

import com.customer.batch.batch.config.BatchJobConfig;
import com.customer.batch.batch.config.BatchProperties;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Generates a PDF summary report detailing the result of the customer import job.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PdfReportTasklet implements Tasklet {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'").withZone(ZoneOffset.UTC);

    private final BatchProperties properties;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws IOException, DocumentException {
        ExecutionContext jobContext = chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext();

        long totalCustomers = jobContext.containsKey(BatchJobConfig.TOTAL_CUSTOMERS_CONTEXT_KEY)
                ? jobContext.getLong(BatchJobConfig.TOTAL_CUSTOMERS_CONTEXT_KEY)
                : 0L;

        Path outputPath = Path.of(properties.reportOutput()).toAbsolutePath();
        Path parentDir = outputPath.getParent();
        if (parentDir != null) {
            Files.createDirectories(parentDir);
        }

        writePdfReport(outputPath, totalCustomers);
        log.info("PDF summary report generated at: {}", outputPath);
        return RepeatStatus.FINISHED;
    }

    private void writePdfReport(Path outputPath, long totalCustomers)
            throws IOException, DocumentException {
        Document document = new Document();
        try (OutputStream outputStream = Files.newOutputStream(outputPath)) {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            document.add(new Paragraph("Customer Import Summary Report", titleFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Generated at: " + TIMESTAMP_FORMATTER.format(Instant.now()), bodyFont));
            document.add(new Paragraph("Total imported customers: " + totalCustomers, bodyFont));
            document.close();
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }
}
