# eCFR Agency Metrics Explorer

This project is a Spring Boot application that downloads and analyzes U.S. eCFR (Code of Federal Regulations) data by agency.[file:1] It exposes REST APIs and a simple web UI to view:

- Word count per agency
- Historical changes over time
- A checksum per agency
- A custom **regulatory density** metric (words per section)

It is designed as a response to the **USDS Software Engineering Take-Home Assessment**.[file:1]

---

## 1. Problem and approach

### Goal

The assessment asks for a system that can:

1. Download current eCFR data and store it server‑side.[file:1]
2. Provide APIs that retrieve the stored data.[file:1]
3. Provide a UI to analyze:
  - Word count per agency
  - Historical changes over time
  - A checksum per agency
  - At least one additional custom metric[file:1]

### High-level approach

- Use the public eCFR / related APIs as the data source.[web:2][web:11]
- Build a Spring Boot backend with:
  - Ingestion service to fetch eCFR data and compute metrics.
  - JPA entities to store agencies and snapshot metrics.
  - REST APIs for programmatic access.
- Build a simple Thymeleaf + Bootstrap UI:
  - List all agencies with metrics.
  - Show a per‑agency detail page with a historical chart.

The implementation is intentionally focused and lightweight to stay within the suggested size and complexity constraints.[file:1]

---

## 2. Architecture overview

### Backend

- **Framework:** Spring Boot 3 (REST + Thymeleaf)[web:36][web:37]
- **Language:** Java 17
- **Persistence:** Spring Data JPA
- **Database:** H2 (default; can be switched to Postgres)
- **External HTTP client:** `RestTemplate`

#### Responsibilities

- **EcfrIngestionService**
  - Fetch eCFR regulatory metadata and content for a given snapshot date.[web:2][web:10]
  - Group text by agency (using `short_name` from `/admin/v1/agencies.json` as the code).
  - Compute metrics:
    - Total word count per agency
    - Section count per agency (heuristic)
    - Checksum (SHA‑256 of concatenated text)
    - Regulatory density = words / sections
  - Persist per‑agency snapshots (and optionally history).

- **AgencyService**
  - Read stored data.
  - Build DTOs for:
    - Agency summaries (latest metrics per agency).
    - Agency detail view (summary + history).

- **AgencyController (REST)**
  - `POST /api/admin/ingest` – trigger ingestion for a date.
  - `GET /api/agencies` – list all agencies with latest metrics.
  - `GET /api/agencies/{id}` – detail view as JSON.
  - `GET /api/agencies/{id}/metrics` – history over time.
  - `GET /api/agencies/{id}/snapshot/latest` – latest metrics only.

### Frontend (UI)

- **Template engine:** Thymeleaf
- **Styling:** Bootstrap via CDN
- **Charting:** Chart.js via CDN
- **Controllers:**
  - `AgencyPageController` – serves HTML pages using Thymeleaf.

Pages:

- `GET /`
  - Table of agencies with:
    - Name
    - Word count
    - Section count
    - Regulatory density
    - Checksum
- `GET /agencies/{id}`
  - Agency detail:
    - Latest metrics
    - Line chart of historical word count per snapshot.



IMPORTANT: Ingesting data with Postman (this brings data to the application):
- The system does not automatically ingest data on startup. You must trigger ingestion manually via the admin API.
   - Endpoint
   - Method: POST
      - URL: http://localhost:8080/api/admin/ingest?snapshotDate=YYYY-MM-DD
      - Example: http://localhost:8080/api/admin/ingest?snapshotDate=2025-12-31
   
  - OR, use curl command to trigger ingestion:
    ```bash
    curl -X POST "http://localhost:8080/api/admin/ingest?snapshotDate=2025-12-31"
    ```

In Postman, try:
  - Endpoint
  - Method: GET
  - URL: http://localhost:8080/api/agencies/1
  - URL: http://localhost:8080/api/agencies
  - URL: http://localhost:8080/api/agencies/1/snapshot/latest
  - URL: http://localhost:8080/api/agencies/1/metrics?from=2020-01-01&to=2026-01-01

Browser, access your UI:
  - http://localhost:8080

Browser, access agencies data:
  - https://www.ecfr.gov/api/admin/v1/agencies.json
  - https://www.ecfr.gov/api/search/v1/results?query=Administrative%20Conference%20of%20the%20United%20States


---

## 4. API documentation

Swagger UI:

  - http://localhost:8080/swagger-ui.html

---

## 3. Project structure

Standard Maven + Spring Boot layout.[web:19][web:20][web:23]

```text
ecfr-metrics/
├── pom.xml
├── README.md
├── src
│   ├── main
│   │   ├── java
│   │   │   └── gov/usds/ecfrmetrics
│   │   │       ├── EcfrMetricsApplication.java
│   │   │       ├── controller
│   │   │       │   ├── AgencyController.java         # REST API
│   │   │       │   └── AgencyPageController.java     # Thymeleaf UI
│   │   │       ├── service
│   │   │       │   ├── AgencyService.java
│   │   │       │   └── EcfrIngestionService.java
│   │   │       ├── model
│   │   │       │   ├── Agency.java
│   │   │       │   ├── AgencySnapshot.java
│   │   │       │   └── AgencyHistoryPoint.java
│   │   │       ├── repository
│   │   │       │   ├── AgencyRepository.java
│   │   │       │   ├── AgencySnapshotRepository.java
│   │   │       │   └── AgencyHistoryPointRepository.java
│   │   │       └── dto
│   │   │           ├── AgencySummaryDto.java
│   │   │           ├── AgencyHistoryPointDto.java
│   │   │           └── AgencyDetailViewDto.java
│   │   └── resources
│   │       ├── application.yml
│   │       ├── templates
│   │       │   ├── agencies.html                     # list view
│   │       │   └── agency-detail.html                # detail + chart
│   │       └── static                                # optional CSS/JS
│   └── test
│       └── java/gov/usds/ecfrmetrics
│           ├── EcfrMetricsApplicationTests.java
│           ├── service/AgencyServiceTests.java
│           └── controller/AgencyControllerTests.java



