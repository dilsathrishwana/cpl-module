# CPL Module – Paper Laying System

The **CPL (Paper Laying) module** of a **Legislative Business Management System**, built to digitalize how official papers (such as annual reports) are prepared, reviewed and laid on the table of a State Legislative Assembly.

A department creates a paper and uploads its PDF. The paper then moves through review and approval, gets a laying date, and is finally marked as laid. Every status change is recorded in the paper's history.

---

## Features

- **Paper workflow**: create → submit → approve / return (with remarks) → schedule → lay
- **Status history**: each status change of a paper is tracked with a timestamp
- **PDF upload & download**: documents are stored in **MinIO** object storage
- **Redis caching**: paper lookups are cached, and the cache is evicted when a paper changes
- **Database versioning**: schema managed with **Liquibase**
- **Validation**: request DTOs validated with Jakarta Bean Validation
- **Clean structure**: Controller → Service → Repository layers, with DTOs for requests

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| Framework | Spring Boot 3 (Spring Web, Spring Data JPA, Validation, Cache) |
| ORM | Hibernate / JPA |
| Database | MySQL |
| DB Migrations | Liquibase |
| Cache | Redis (Memurai on Windows) |
| File Storage | MinIO (S3-compatible object storage) |
| Utilities | Lombok |
| API Testing | Postman |
| IDE | IntelliJ IDEA |

---

## Paper Workflow

```
 DRAFT ──submit──▶ SUBMITTED ──approve──▶ APPROVED ──schedule──▶ SCHEDULED ──lay──▶ LAID
                        │
                        └──return (remarks)──▶ RETURNED
```

---

## API Endpoints

Base URL: `http://localhost:8080/api/papers`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/papers` | Create a new paper (JSON body) |
| GET | `/api/papers` | Get all papers |
| GET | `/api/papers/{id}` | Get a paper by ID |
| PUT | `/api/papers/{id}/submit` | Submit a paper for review |
| PUT | `/api/papers/{id}/approve` | Approve a paper |
| PUT | `/api/papers/{id}/return?remarks=...` | Return a paper with remarks |
| PUT | `/api/papers/{id}/schedule?date=yyyy-MM-dd` | Schedule the laying date |
| PUT | `/api/papers/{id}/lay` | Mark the paper as laid |
| GET | `/api/papers/{id}/history` | Get the status history of a paper |
| POST | `/api/papers/{id}/document` | Upload the paper's PDF (form-data, key: `file`) |
| GET | `/api/papers/{id}/document` | Download the paper's PDF |

### Sample request – Create paper

```http
POST /api/papers
Content-Type: application/json

{
  "title": "Annual Report 2025-26",
  "paperType": "ANNUAL_REPORT",
  "departmentId": 1
}
```

### Sample request – Upload PDF (Postman)

- Method: `POST`
- URL: `http://localhost:8080/api/papers/7/document`
- Body → **form-data** → Key: `file` (type **File**) → select a PDF

---

## Getting Started

### Prerequisites

- Java (JDK) and Maven
- MySQL
- Redis (or Memurai on Windows)
- MinIO

### 1. Clone the repository

```bash
git clone https://github.com/dilsathrishwana/cpl-module.git
cd cpl-module
```

### 2. Create the database

```sql
CREATE DATABASE cpl_db;
```

Liquibase creates the tables automatically when the app starts.

### 3. Start Redis

Make sure Redis / Memurai is running on the default port `6379`.

### 4. Start MinIO

```bash
minio server C:\minio\data --console-address ":9001"
```

- API: `http://localhost:9000`
- Console: `http://localhost:9001`
- Create a bucket named **`papers`**

### 5. Configure `application.properties`

Update the values to match your setup (property names may differ slightly in the project):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cpl_db
spring.datasource.username=root
spring.datasource.password=your_password

spring.data.redis.host=localhost
spring.data.redis.port=6379

minio.url=http://localhost:9000
minio.access-key=your_access_key
minio.secret-key=your_secret_key
minio.bucket=papers
```

### 6. Run the application

```bash
mvn spring-boot:run
```

The app starts on **`http://localhost:8080`**.

---

## Project Structure

```
com.assembly.cplmodule
├── config        # MinIO and Redis configuration
├── controller    # REST controllers (PaperController)
├── dto           # Request DTOs (PaperRequest)
├── entity        # JPA entities (Paper, PaperHistory)
├── repository    # Spring Data JPA repositories
└── service       # Business logic (PaperService)
```

---

## Author

**Dilsath Rishwana**
Java Full Stack Developer

- GitHub: [dilsathrishwana](https://github.com/dilsathrishwana)
- LinkedIn: [dilsathrishwana](https://www.linkedin.com/in/dilsathrishwana)
