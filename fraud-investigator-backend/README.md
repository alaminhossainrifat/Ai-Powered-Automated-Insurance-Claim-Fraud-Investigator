# 🛡️ Automated Insurance Claim Fraud Investigator

An AI-powered backend system that automatically analyzes insurance claims for fraud using OCR, rule-based validation, and AI scoring.

---

## 🧠 How It Works

```
User uploads documents (Accident Photo, FIR, Repair Bill)
        ↓
OCR extracts text from images/PDFs
        ↓
Validation rules check for fraud indicators
        ↓
AI generates fraud score (0-100) with reasoning
        ↓
Investigator reviews and makes final decision
        ↓
User receives email notification
```

---

## ⚙️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.4 |
| Database | PostgreSQL |
| Security | JWT Authentication |
| OCR | OCR.space API |
| AI Scoring | OpenRouter (Google Gemma 4) |
| Email | JavaMailSender (Gmail SMTP) |

---

## 📦 Project Structure

```
src/main/java/com/alaminhossainrifat/fraud_investigator_backend/
├── controller/        # REST API endpoints
├── service/           # Business logic
├── repository/        # Database operations
├── entity/            # JPA entities (DB tables)
├── dto/               # Request/Response objects
├── security/          # JWT filter, config, utils
└── exception/         # Global exception handler
```

---

## 🗄️ Database Tables

| Table | Description |
|-------|-------------|
| `users` | System users with roles (ADMIN/INVESTIGATOR/USER) |
| `claims` | Insurance claims with fraud score and reasoning |
| `documents` | Uploaded files with OCR extracted text |
| `fraud_flags` | Individual fraud indicators per claim |
| `claim_history` | User's previous claim and fraud history |

---

## 🔐 Authentication

JWT-based stateless authentication.

| Endpoint | Method | Access |
|----------|--------|--------|
| `/api/auth/register` | POST | Public |
| `/api/auth/login` | POST | Public |

**Login response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGci...",
    "role": "ADMIN",
    "email": "rifat@gmail.com"
  }
}
```

Include token in all protected requests:
```
Authorization: Bearer <token>
```

---

## 📋 API Endpoints

### Claim Management

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/claims` | USER+ | Create new claim |
| GET | `/api/claims` | ADMIN | Get all claims |
| GET | `/api/claims/{id}` | USER+ | Get single claim |
| GET | `/api/claims/my-claims` | USER+ | Get my claims |
| PATCH | `/api/claims/{id}/status` | ADMIN/INVESTIGATOR | Update claim status |
| GET | `/api/claims/{id}/report` | USER+ | Get fraud report |

### Document & OCR

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/claims/{claimId}/documents/upload` | USER+ | Upload document |
| POST | `/api/claims/{claimId}/documents/{docId}/extract-text` | USER+ | Run OCR |

### Fraud Analysis

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/claims/{claimId}/validate` | USER+ | Run validation rules |
| POST | `/api/claims/{claimId}/analyze` | USER+ | Generate AI fraud score |

---

## 🔄 Complete Fraud Detection Flow

For a new claim, hit these endpoints in order:

```
1. POST /api/claims                              → Create claim
2. POST /api/claims/{id}/documents/upload        → Upload document
3. POST /api/claims/{id}/documents/{docId}/extract-text → OCR
4. POST /api/claims/{id}/validate                → Fraud flags
5. POST /api/claims/{id}/analyze                 → AI score
6. GET  /api/claims/{id}/report                  → Full report
```

---

## 📊 Fraud Score & Recommendation

| Score | Risk Level | Recommendation |
|-------|-----------|----------------|
| 0-30 | Low | APPROVE |
| 31-69 | Medium | MANUAL REVIEW |
| 70-100 | High | REJECT |

---

## 🚩 Fraud Flags

| Flag Type | Description | Severity |
|-----------|-------------|----------|
| `BIN_NOT_FOUND` | No valid Bangladesh BIN (9-digit) in repair bill | HIGH |
| `SUSPICIOUS_REPAIR_COST` | Repair cost exceeds 500,000 BDT threshold | HIGH |
| `DATE_MISMATCH` | FIR year doesn't match claim accident year | MEDIUM |
| `DUPLICATE_IMAGE` | Same image used in another claim | HIGH |
| `VEHICLE_NUMBER_MISMATCH` | Vehicle number not found in vehicle info doc | HIGH |

---

## 📬 Email Notifications

Automatic emails are sent when:
- Claim is submitted → confirmation email
- Claim status changes (APPROVED/REJECTED/REVIEW) → status update email

---

## 🚀 Getting Started

### Prerequisites
- Java 21+
- PostgreSQL
- Maven

### Setup

1. Clone the repository
2. Create PostgreSQL database:
```sql
CREATE DATABASE fraud_investigator;
```

3. Configure `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fraud_investigator
spring.datasource.username=postgres
spring.datasource.password=your_password

jwt.secret=your_256bit_secret
jwt.expiration=86400000

ocr.api.key=your_ocr_space_key
ocr.api.url=https://api.ocr.space/parse/image

openrouter.api.key=your_openrouter_key
openrouter.api.url=https://openrouter.ai/api/v1/chat/completions
openrouter.model=google/gemma-4-31b-it:free

spring.mail.username=your_gmail
spring.mail.password=your_app_password
```

4. Run the application:
```bash
mvn spring-boot:run
```

Server starts at `http://localhost:8080`

---

## 👥 User Roles

| Role | Permissions |
|------|-------------|
| `USER` | Create claims, upload documents, view own claims |
| `INVESTIGATOR` | All USER permissions + update claim status |
| `ADMIN` | Full access — all claims, all operations |

---

## 📝 Standard API Response Format

All endpoints return:
```json
{
  "success": true,
  "status": 200,
  "message": "Operation description",
  "data": { }
}
```

Error response:
```json
{
  "success": false,
  "status": 400,
  "message": "Error description",
  "data": null
}
```

---

## 🔧 External Services

| Service | Purpose | Free Tier |
|---------|---------|-----------|
| [OCR.space](https://ocr.space) | Extract text from images/PDFs | 25,000 req/month |
| [OpenRouter](https://openrouter.ai) | AI fraud scoring via Gemma 4 | Free models available |
| Gmail SMTP | Email notifications | Free |

---

*Built with ❤️ using Spring Boot 3.4 + PostgreSQL + AI*