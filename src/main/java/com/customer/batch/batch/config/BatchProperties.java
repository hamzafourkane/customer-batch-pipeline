package com.customer.batch.batch.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

/**
 * Externalized configuration properties for the customer batch pipeline.
 *
 * @param inputFile    CSV resource containing customer records
 * @param chunkSize    number of records processed per transaction chunk
 * @param reportOutput destination file path for the generated PDF summary report
 */
@Validated
@ConfigurationProperties(prefix = "app.batch")
public record BatchProperties(
        @NotNull Resource inputFile,
        @Min(1) int chunkSize,
        @NotBlank String reportOutput
) {
}
