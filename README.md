# Customer Batch Pipeline

A Spring Batch ETL pipeline built with **Spring Boot 4.1** and **Java 17** that ingests customer records from CSV, validates and normalizes the data, persists records to a relational database (H2), aggregates summary statistics, and generates a PDF execution report.

---

## Verify a run

```mermaid
flowchart LR
  CSV --> Processor --> H2 --> Statistics --> PDF
```

Start with [the sample input](src/main/resources/data/customers.csv). Run `mvn test` to exercise the processor and the import job, then `mvn spring-boot:run` from the repository root. Inspect `reports/customer-import-report.pdf` relative to the working directory. Compare the output with the accepted records, accounting for rows filtered during processing.

## Architecture Overview

```mermaid
flowchart LR
    A["CSV Input (customers.csv)"] --> B["importCustomersStep (Chunk)"]
    B -->|"Normalized Records"| C["H2 Database (customers)"]
    B --> D["statisticsStep (Tasklet)"]
    C -->|"Count Query"| D
    D -->|"JobExecutionContext"| E["pdfReportStep (Tasklet)"]
    E --> F["PDF Report (reports/customer-import-report.pdf)"]
```

### Job Pipeline (`customerImportJob`)

1. **`importCustomersStep`** *(Chunk-oriented, configurable chunk size)*
   - **Reader** (`CustomerCsvReaderConfig`): Reads `customers.csv` via `FlatFileItemReader`, skipping the CSV header row.
   - **Processor** (`CustomerItemProcessor`): Trims whitespace, normalizes `lastName` and `firstName` to uppercase, normalizes `email` to lowercase, and filters out incomplete records.
   - **Writer** (`CustomerJdbcWriterConfig`): Performs batched SQL inserts into the `customers` table via `JdbcBatchItemWriter`.
2. **`statisticsStep`** *(Tasklet)*
   - `StatisticsTasklet` queries the total number of persisted customers via `CustomerRepository` and stores `totalCustomers` in the `JobExecutionContext`.
3. **`pdfReportStep`** *(Tasklet)*
   - `PdfReportTasklet` reads `totalCustomers` from the `JobExecutionContext` and generates a timestamped PDF summary report using iTextPDF.

---

## Tech Stack

| Component | Technology |
| :--- | :--- |
| Language | Java 17 |
| Framework | Spring Boot 4.1.2 / Spring Batch |
| Persistence | Spring Data JPA, Spring JDBC, H2 Database |
| Validation | Jakarta Bean Validation |
| PDF Reporting | iTextPDF 5.5.13.3 |
| Testing | JUnit 5, AssertJ, Spring Boot Test |
| Build Tool | Apache Maven |

---

## Project Structure

```text
customer-batch-pipeline/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/customer/batch/
    │   │   ├── CustomerBatchApplication.java
    │   │   ├── batch/
    │   │   │   ├── config/
    │   │   │   │   ├── BatchJobConfig.java
    │   │   │   │   └── BatchProperties.java
    │   │   │   ├── processor/
    │   │   │   │   └── CustomerItemProcessor.java
    │   │   │   ├── reader/
    │   │   │   │   └── CustomerCsvReaderConfig.java
    │   │   │   ├── step/
    │   │   │   │   ├── CustomerImportStepConfig.java
    │   │   │   │   ├── PdfReportStepConfig.java
    │   │   │   │   └── StatisticsStepConfig.java
    │   │   │   ├── tasklet/
    │   │   │   │   ├── PdfReportTasklet.java
    │   │   │   │   └── StatisticsTasklet.java
    │   │   │   └── writer/
    │   │   │       └── CustomerJdbcWriterConfig.java
    │   │   ├── domain/
    │   │   │   └── Customer.java
    │   │   └── repository/
    │   │       └── CustomerRepository.java
    │   └── resources/
    │       ├── application.yml
    │       └── data/
    │           └── customers.csv
    └── test/
        └── java/com/customer/batch/
            ├── CustomerImportJobIntegrationTest.java
            └── batch/processor/
                └── CustomerItemProcessorTest.java
```

---

## Configuration

All pipeline parameters are externalized in `src/main/resources/application.yml`:

| Property | Default Value | Description |
| :--- | :--- | :--- |
| `app.batch.input-file` | `classpath:data/customers.csv` | Source CSV resource to ingest |
| `app.batch.chunk-size` | `5` | Number of records per transaction chunk |
| `app.batch.report-output` | `reports/customer-import-report.pdf` | Destination path for the generated PDF report |

---

## Getting Started

### Prerequisites

- JDK 17+
- Maven 3.9+

### Run Tests

```bash
mvn test
```

### Run the Application

```bash
mvn spring-boot:run
```

Once started:
- The `customerImportJob` executes automatically and logs completion metrics.
- The generated PDF summary report is written to `reports/customer-import-report.pdf`.
- The H2 web console is available at `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:customer_batch`, `User Name`: `sa`, empty password).
