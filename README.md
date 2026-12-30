# AMC Reminder SaaS - Production Spring Boot Backend

A production-grade, multi-tenant B2B SaaS backend engineered for Equipment Servicing & Maintenance companies (AC servicing, RO water purifiers, CCTV installation & maintenance, and multi-category service providers) operating across India.

Engineered with architectural parity to the reference enterprise backend (`ondemand-backend`), preserving identical package layout, Spring Security session authentication, MongoDB DAO abstraction patterns, multi-tenant isolation, error hierarchy, and engineering conventions.

---

## 1. Architectural Highlights

- **Framework Stack**: Java 25 LTS, Spring Boot 3.5.2, Undertow high-concurrency web server.
- **Session Authentication (Zero JWT)**: Spring Security stateful session management using `JSESSIONID` HttpOnly cookies with `SameSite=Lax` (configurable to `None` for cross-domain SSL) and concurrent session control.
- **Multi-Tenant Isolation**: 
  - Every tenant-owned document inherits from `CompanyBasedMongoAbstractDao<T>`.
  - The `companyId` is resolved strictly from the authenticated security context via `AmcRequestContextFilter` and `AmcRequestContextFacade`.
  - Frontend-supplied tenant identifiers are strictly forbidden and never trusted.
  - Cross-tenant cross-referencing validation ensures customers, equipment, and contracts cannot bridge tenants.
- **Non-Destructive AMC Contract Lifecycle**:
  - Renewals never mutate or overwrite past contracts. A new contract document is created with `previousContractId` chaining.
  - The superseded contract status is transitioned to `EXPIRED` or `RENEWED` with `renewedContractId` backlink, preserving immutable revenue and audit history.
  - Contract cancellation automatically cascades to purge pending scheduled reminder jobs.
- **Distributed Atomic Reminder Scheduler**:
  - Automated cron-driven background dispatcher (`ReminderJobScheduler`).
  - Safe concurrent job execution via MongoDB atomic `findAndModify` locking (`claimJob`), preventing duplicate customer notifications across horizontal EC2 instances.
  - Self-healing abandoned job recovery with lock timeouts and exponential backoff retry.
- **Omnichannel Communication**:
  - Official Meta WhatsApp Cloud API client with HMAC-SHA256 webhook signature verification.
  - Amazon Simple Email Service (SES) AWS SDK v2 client with automated local dev mock fallback.
- **Enterprise Excel Ingestion**:
  - Apache POI 5.3.0 streaming bulk customer import with row-by-row validation, duplicate phone detection, and branded template generation (`CustomerExcelImportService`).

---

## 2. Technology Stack & Dependencies

| Component | Technology | Version | Purpose |
|---|---|---|---|
| Runtime | OpenJDK | 25 LTS | Core platform |
| Framework | Spring Boot | 3.5.2 | Web MVC, Security, Scheduling |
| Web Server | Undertow | 3.5.2 (Embedded) | High-throughput, non-blocking I/O |
| Database | MongoDB Atlas | 7.0+ / 8.0+ | Multi-tenant document persistence |
| Data Access | Spring Data MongoDB | 4.x / 3.5.2 | `MongoTemplate`, Compound Indexes |
| Security | Spring Security | 6.x / 3.5.2 | Session auth, BCrypt, Auth Handlers |
| Spreadsheet | Apache POI / poi-ooxml | 5.3.0 | Customer Excel bulk import & templates |
| Email Service | AWS SDK v2 SES | 2.29.51 | Transactional email notifications |
| Messaging | Meta WhatsApp Cloud API | Graph API v21.0 | WhatsApp template messaging |
| API Docs | SpringDoc OpenAPI | 2.8.5 | Swagger UI & OpenAPI 3.0 specs |
| Utilities | Lombok, Commons-Lang3 | Latest | Boilerplate reduction, string safety |

---

## 3. Package & Multi-Module Architecture

The project follows the identical multi-module Maven organization as the reference enterprise backend (`ondemand-backend`):

```
amc-reminder/
├── pom.xml                                  # Root reactor aggregator POM
├── amc-parent/                              # Parent BOM & dependency management POM
│   └── pom.xml
├── library/                                 # Shared in-house libraries
│   ├── lib-exception/                       # Exception handling library module
│   │   ├── pom.xml
│   │   └── src/main/java/in/amcreminder/lib/exception/
│   │       ├── handler/
│   │       │   └── AmcGlobalExceptionHandler.java # Uniform RFC 7807 error handler
│   │       └── model/
│   │           ├── AmcErrorType.java        # Standardized error codes & HTTP mappings
│   │           ├── AmcException.java        # Base business runtime exception
│   │           ├── AmcValidationException.java # DTO field validation exception
│   │           └── ExceptionDetails.java    # RFC error payload representation
│   └── lib-mongo/                           # MongoDB core infrastructure module
│       ├── pom.xml
│       └── src/main/java/in/amcreminder/lib/mongo/
│           ├── common/
│           │   └── UserInfo.java            # Audit stamp (userId, alias, name)
│           ├── config/
│           │   └── MongoConfig.java         # MongoTemplate & MongoClient provider
│           ├── model/
│           │   ├── BaseMongoEntity.java     # _id, createdAt, updatedAt, audit info
│           │   ├── MultiMongoProperties.java# Atlas pool & connection configuration
│           │   └── SequenceId.java          # Atomic sequential ID generator
│           └── repository/
│               ├── MongoAbstractDao.java    # Base DAO with audit hooks & pagination
│               └── CompanyBasedMongoAbstractDao.java # Tenant-scoped DAO operations
└── amc-service/                             # Primary B2B SaaS web application module
    ├── pom.xml                              # Depends on lib-mongo and lib-exception
    └── src/
        ├── main/
        │   ├── java/in/amcreminder/
        │   │   ├── AmcReminderApplication.java # Spring Boot entry point (@ComponentScan("in.amcreminder.*"))
        │   │   ├── config/                  # CorsRequestFilter, WebMvcConfig, OpenApiConfig
        │   │   ├── controller/              # REST Controllers (v1): Amc, Auth, Customer, Dashboard, etc.
        │   │   ├── enums/                   # 17 domain enums (BusinessType, UserRole, ContractStatus, etc.)
        │   │   ├── integration/             # WhatsAppClientService, AmazonSesEmailService
        │   │   ├── model/                   # Request DTOs, Response DTOs, Entities (AmcContract, etc.)
        │   │   ├── repository/              # Domain DAOs extending CompanyBasedMongoAbstractDao
        │   │   ├── scheduler/               # ReminderJobScheduler (atomic claim & recovery)
        │   │   ├── security/                # Session auth, AmcRequestContext, FilterChain
        │   │   ├── service/                 # Domain business services (Amc, Customer, Dashboard, etc.)
        │   │   └── util/                    # DTO mappers, UserInfoFactory, PaginatedResponseUtil
        │   └── resources/
        │       ├── application.yml          # Core config (profiles, undertow, session)
        │       ├── application-dev.yml      # Local dev configuration
        │       ├── application-prod.yml     # Production configuration
        │       └── logback.xml              # Structured JSON logging
        └── test/
            ├── java/in/amcreminder/         # 20 Automated Tests across all modules
            └── resources/                   # application-test.yml
│   ├── auth/
│   │   ├── AmcAuthenticationSuccessHandler.java # JSON response + Session init
│   │   └── AmcUserDetailsServiceImpl.java      # Spring UserDetails loader
│   ├── config/
│   │   └── SecurityConfig.java      # FilterChain, CSRF, SessionManagement
│   ├── context/
│   │   ├── AmcRequestContext.java   # ThreadLocal tenant storage
│   │   ├── AmcRequestContextFacade.java # Safe request context accessor
│   │   └── IAmcRequestContextFacade.java
│   └── filter/
│       └── AmcRequestContextFilter.java # Tenant context extraction filter
├── service/                         # Business Domain Logic
│   ├── AmcService.java
│   ├── AuthService.java
│   ├── CustomerExcelImportService.java
│   ├── CustomerService.java
│   ├── DashboardService.java
│   ├── EquipmentService.java
│   ├── FollowUpService.java
│   └── ReminderService.java
└── util/                            # Shared Utilities & Mappers
    ├── CompanyDtoMapper.java
    ├── PaginatedResponseUtil.java
    ├── UserDtoMapper.java
    └── UserInfoFactory.java
```

---

## 4. Environment Variables Reference

Configure these variables in your deployment environment or systemd unit:

### Server & Runtime
| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | Port for Undertow HTTP server |
| `SPRING_PROFILES_ACTIVE` | `dev` | Profile to load (`dev`, `prod`, `test`) |

### MongoDB Atlas Connection
| Variable | Default | Description |
|---|---|---|
| `MONGO_NODES` | `localhost:27017` | MongoDB Atlas cluster hostname or node list |
| `MONGO_DATABASE` | `amc_reminder` | Target database name |
| `MONGO_USERNAME` | *(empty)* | Atlas authentication username |
| `MONGO_PASSWORD` | *(empty)* | Atlas authentication password |
| `MONGO_AUTH_SOURCE` | `admin` | Authentication database |

### Meta WhatsApp Cloud API
| Variable | Default | Description |
|---|---|---|
| `META_WHATSAPP_TOKEN` | *(empty)* | System User Permanent Access Token from Meta Developer Portal |
| `META_PHONE_NUMBER_ID` | *(empty)* | Registered Business Phone Number ID |
| `META_WEBHOOK_VERIFY_TOKEN` | `amc_webhook_token_secure` | Custom verification token configured in Meta Webhook settings |
| `META_APP_SECRET` | *(empty)* | App Secret used for incoming HMAC-SHA256 signature verification |

### Amazon SES (Email)
| Variable | Default | Description |
|---|---|---|
| `AWS_SES_REGION` | `ap-south-1` | AWS Region (default Mumbai) |
| `AWS_SES_FROM_EMAIL` | `no-reply@amcreminder.in` | Verified SES Sender Email address |
| `AWS_ACCESS_KEY_ID` | *(empty)* | IAM Access Key with `ses:SendEmail` permission |
| `AWS_SECRET_ACCESS_KEY` | *(empty)* | IAM Secret Key |

### Background Scheduler
| Variable | Default | Description |
|---|---|---|
| `REMINDER_SCHEDULER_CRON` | `0 0 9 * * ?` | Cron schedule for reminder dispatcher (Default: 9:00 AM daily) |
| `ABANDONED_JOB_RECOVERY_CRON` | `0 */15 * * * ?` | Cron schedule for lock recovery (Default: Every 15 minutes) |

---

## 5. API Reference Table

All business endpoints require an active session (`JSESSIONID` cookie) unless marked as Public.

### Authentication (`/v1/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/v1/auth/register` | Public | Register new servicing company & create OWNER account |
| `POST` | `/v1/auth/login` | Public | Authenticate with username/password (Form URL-encoded) |
| `POST` | `/v1/auth/logout` | Authenticated | Invalidate active session |
| `GET` | `/v1/auth/me` | Authenticated | Fetch authenticated user and company profile |

### Customers (`/v1/customer`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/v1/customer` | Authenticated | Create new customer (auto-generates unique customerCode) |
| `PUT` | `/v1/customer/{id}` | Authenticated | Update customer details |
| `GET` | `/v1/customer/{id}` | Authenticated | Retrieve customer profile |
| `GET` | `/v1/customer` | Authenticated | Paginated customer listing (`page`, `pageSize`, `search`) |
| `DELETE` | `/v1/customer/{id}` | ADMIN, OWNER | Deactivate customer record |
| `POST` | `/v1/customer/import` | Authenticated | Bulk import customers via `.xlsx` spreadsheet |
| `GET` | `/v1/customer/template` | Authenticated | Download formatted Excel import template |

### Equipment (`/v1/equipment`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/v1/equipment` | Authenticated | Register equipment under a customer |
| `PUT` | `/v1/equipment/{id}` | Authenticated | Update equipment details |
| `GET` | `/v1/equipment/{id}` | Authenticated | Get equipment details |
| `GET` | `/v1/equipment/customer/{customerId}` | Authenticated | List all equipment owned by customer |
| `DELETE` | `/v1/equipment/{id}` | ADMIN, OWNER | Mark equipment inactive |

### AMC Contracts (`/v1/amc`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/v1/amc` | Authenticated | Create AMC contract & schedule automated reminder jobs |
| `GET` | `/v1/amc/{id}` | Authenticated | Get AMC contract with customer and equipment details |
| `GET` | `/v1/amc` | Authenticated | Paginated AMC list with status and customer filters |
| `GET` | `/v1/amc/expiring` | Authenticated | Get contracts expiring within N days (default 30 days) |
| `POST` | `/v1/amc/{id}/renew` | Authenticated | Non-destructively renew AMC contract (creates new linked record) |
| `POST` | `/v1/amc/{id}/cancel` | ADMIN, OWNER | Cancel contract and purge pending reminder jobs |
| `PUT` | `/v1/amc/{id}/renewal-status` | Authenticated | Update renewal pipeline status (`INTERESTED`, `LOST`, etc.) |

### Reminders & Notifications (`/v1/reminder`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/v1/reminder/config` | Authenticated | Get company reminder cadence configuration |
| `PUT` | `/v1/reminder/config` | ADMIN, OWNER | Update reminder days (e.g. 30, 15, 7, 1) and channels |
| `GET` | `/v1/reminder/jobs` | Authenticated | View scheduled reminder jobs with status filter |
| `POST` | `/v1/reminder/jobs/{jobId}/retry` | ADMIN, OWNER | Manually retry a failed reminder job |

### Follow-Ups (`/v1/follow-up`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/v1/follow-up` | Authenticated | Log call/visit follow-up notes for an AMC renewal |
| `GET` | `/v1/follow-up/amc/{amcId}` | Authenticated | Get follow-up history for a contract |
| `GET` | `/v1/follow-up/pending` | Authenticated | Get scheduled pending follow-ups for staff |
| `PUT` | `/v1/follow-up/{id}/status` | Authenticated | Update follow-up status (`COMPLETED`, `CANCELLED`) |

### Dashboard & Analytics (`/v1/dashboard`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/v1/dashboard/summary` | Authenticated | Comprehensive KPI summary: active AMCs, expiring, pipeline, revenue |

### Meta WhatsApp Webhook (`/v1/webhook/whatsapp`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/v1/webhook/whatsapp` | Public | Meta Webhook challenge verification |
| `POST` | `/v1/webhook/whatsapp` | Public (HMAC verified)| Inbound message and delivery status callbacks |

---

## 6. MongoDB Index Setup

To ensure ultra-fast multi-tenant query performance and strict uniqueness constraints, execute the included index creation script against your MongoDB database using `mongosh`:

```bash
mongosh "mongodb+srv://<cluster-url>/amc_reminder" --file mongodb_indexes.js
```

### Critical Compound Indexes Configured:
1. `customer`: `{ companyId: 1, phone: 1 }` (Unique), `{ companyId: 1, customerCode: 1 }` (Unique), `{ companyId: 1, name: 1 }`
2. `equipment`: `{ companyId: 1, customerId: 1 }`, `{ companyId: 1, serialNumber: 1 }`
3. `amc_contract`: `{ companyId: 1, status: 1, endDate: 1 }`, `{ companyId: 1, customerId: 1 }`, `{ companyId: 1, amcNumber: 1 }` (Unique)
4. `reminder_job`: `{ status: 1, scheduledAt: 1, lockedUntil: 1 }`, `{ amcId: 1, status: 1 }`, `{ companyId: 1, createdAt: -1 }`
5. `user`: `{ email: 1 }` (Unique), `{ companyId: 1, role: 1 }`

---

## 7. AWS EC2 & Nginx Deployment Guide

### A. Prerequisites on Ubuntu 24.04 LTS EC2 Instance
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y openjdk-25-jre-headless nginx curl git
```

### B. Deploy Application JAR
```bash
# Create application user and folder
sudo useradd -r -s /bin/false amcapp
sudo mkdir -p /opt/amc-reminder
sudo chown -R amcapp:amcapp /opt/amc-reminder

# Copy packaged jar from build artifact
sudo cp amc-service/target/amc-service-1.0.0.jar /opt/amc-reminder/amc-reminder.jar
sudo chown amcapp:amcapp /opt/amc-reminder/amc-reminder.jar
```

### C. Create Systemd Service (`/etc/systemd/system/amc-reminder.service`)
```ini
[Unit]
Description=AMC Reminder SaaS Backend
After=network.target

[Service]
User=amcapp
Group=amcapp
WorkingDirectory=/opt/amc-reminder
ExecStart=/usr/bin/java -Xms512m -Xmx1536m -jar /opt/amc-reminder/amc-reminder.jar
Restart=always
RestartSec=10
StandardOutput=syslog
StandardError=syslog
SyslogIdentifier=amc-reminder

# Environment variables
Environment="SPRING_PROFILES_ACTIVE=prod"
Environment="SERVER_PORT=8080"
Environment="MONGO_NODES=your-atlas-cluster.mongodb.net"
Environment="MONGO_DATABASE=amc_reminder"
Environment="MONGO_USERNAME=amc_app_user"
Environment="MONGO_PASSWORD=YourSecurePassword123"
Environment="META_WHATSAPP_TOKEN=EAAG..."
Environment="META_PHONE_NUMBER_ID=10987654321"
Environment="META_APP_SECRET=your_meta_app_secret"
Environment="AWS_SES_REGION=ap-south-1"
Environment="AWS_SES_FROM_EMAIL=notifications@amcreminder.in"

[Install]
WantedBy=multi-user.target
```

Enable and start the service:
```bash
sudo systemctl daemon-reload
sudo systemctl enable amc-reminder
sudo systemctl start amc-reminder
sudo systemctl status amc-reminder
```

### D. Configure Nginx Reverse Proxy
Copy the provided `nginx.conf` file to `/etc/nginx/sites-available/amc-reminder.conf`:
```bash
sudo cp nginx.conf /etc/nginx/sites-available/amc-reminder.conf
sudo ln -s /etc/nginx/sites-available/amc-reminder.conf /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### E. Install Free SSL with Let's Encrypt
```bash
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d api.amcreminder.in
```

---

## 8. Verification & Test Suite Execution

The codebase includes comprehensive integration and unit tests covering multi-tenant isolation, contract renewals, distributed scheduler atomic claiming, and Spring Security session authentication.

To run the complete test suite:
```bash
mvn clean test
```

### Test Suite Summary:
- **`MultiTenantIsolationTest`**: Verifies that queries for customers, equipment, and AMC contracts are strictly scoped by `companyId`, that cross-company data is inaccessible, and that cross-company entity referencing is rejected with 404/400.
- **`AmcContractServiceTest`**: Validates non-destructive contract renewal chaining (`previousContractId`), audit field preservation, date logic validation, and reminder job purge on cancellation.
- **`ReminderServiceTest`**: Tests dynamic reminder calculation (30, 15, 7, 1 days before expiry), suppression of past-due triggers, atomic job claiming, and channel dispatching.
- **`SecurityIntegrationTest`**: Verifies Spring Security session cookie issuance upon form login, session invalidation upon logout, 401 on unauthenticated access, and 401 on invalid credentials.
- **`CustomerExcelImportServiceTest`**: Validates Excel template generation, valid customer batch ingestion, row-level validation (empty names, invalid phone lengths, duplicate phone conflicts).

All 20 tests pass with zero failures and zero errors out of the box.
