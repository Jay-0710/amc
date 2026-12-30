# Architecture Analysis Report — LocalBiz SaaS Platform

**Date**: 2026-11-03  
**Target Codebase**: `c:\AMC\amc-reminder`  
**Reference Architecture**: Enterprise On Demand (`C:\VendorSeparationProject\ondemand-backend`)  
**Status**: Comprehensive Baseline Analysis Completed

---

## 1. Existing Package Structure

The project is structured as a Maven multi-module aggregator rooted at `c:\AMC\amc-reminder\pom.xml` with parent module `amc-parent` (`in.amcreminder:amc-parent:1.0.0`):

```text
amc-reminder/ (root reactor)
├── pom.xml
├── amc-parent/
│   └── pom.xml (Parent BOM & plugin management, Spring Boot 3.5.2, Java 25 LTS)
├── library/
│   ├── lib-exception/ (Uniform RFC 7807 Exception handling library)
│   │   └── src/main/java/in/amcreminder/lib/exception/
│   │       ├── handler/AmcGlobalExceptionHandler.java
│   │       └── model/AmcErrorType.java, AmcException.java, AmcValidationException.java, ExceptionDetails.java
│   └── lib-mongo/ (Core Mongo persistence infrastructure)
│       └── src/main/java/in/amcreminder/lib/mongo/
│           ├── common/UserInfo.java
│           ├── config/MongoConfig.java
│           ├── model/BaseMongoEntity.java, MultiMongoProperties.java, SequenceId.java
│           └── repository/MongoAbstractDao.java, CompanyBasedMongoAbstractDao.java
└── amc-service/ (Primary B2B SaaS web application)
    └── src/
        ├── main/java/in/amcreminder/
        │   ├── AmcReminderApplication.java
        │   ├── config/ (CorsRequestFilter, WebMvcConfig, OpenApiConfig)
        │   ├── context/ (AmcRequestContext)
        │   ├── controller/ (AmcControllerV1, AuthControllerV1, CustomerControllerV1, DashboardControllerV1, EquipmentControllerV1, FollowUpControllerV1, ReminderControllerV1, WhatsAppWebhookControllerV1)
        │   ├── enums/ (BusinessType, CompanyProfileState, ContractStatus, ContractType, CustomerStatus, EquipmentCategory, EquipmentStatus, FollowUpStatus, NotificationProvider, NotificationStatus, ReminderChannel, ReminderJobStatus, RenewalStatus, SubscriptionPlan, SubscriptionStatus, UserProfileState, UserRole)
        │   ├── filter/ (AmcRequestContextFilter, CorsRequestFilter)
        │   ├── model/entity/ (AmcContract, Company, Customer, Equipment, FollowUp, NotificationLog, ReminderConfig, ReminderJob, User)
        │   ├── model/request/ (RegisterBusinessRequest, CreateCustomerRequest, CreateEquipmentRequest, CreateAmcRequest, RenewAmcRequest, etc.)
        │   ├── model/response/ (AuthResponse, CompanyDto, CustomerDto, EquipmentDto, AmcContractDto, DashboardSummaryDto, PaginatedResponse, etc.)
        │   ├── repository/ (AmcContractDao, CompanyDao, CustomerDao, EquipmentDao, FollowUpDao, NotificationLogDao, ReminderConfigDao, ReminderJobDao, UserDao)
        │   ├── scheduler/ (ReminderJobScheduler)
        │   ├── security/ (SecurityConfig, AmcUserDetailsServiceImpl, AmcAuthenticationSuccessHandler)
        │   ├── service/ (AuthService, CustomerService, EquipmentService, AmcService, DashboardService, ReminderService, FollowUpService, CustomerExcelImportService, WhatsAppClientService, AmazonSesEmailService, AmcRequestContextFacade)
        │   └── util/ (CompanyDtoMapper, UserDtoMapper, UserInfoFactory, PaginatedResponseUtil)
        └── test/java/in/amcreminder/ (SecurityIntegrationTest, MultiTenantIsolationTest, AmcContractServiceTest, ReminderServiceTest, CustomerExcelImportServiceTest)
```

---

## 2. Existing Authentication and Security Flow

- **Framework**: Spring Security 6.x integrated in `SecurityConfig.java`.
- **Session Authentication (Zero JWT)**: Stateful HTTP session using HttpOnly `JSESSIONID` cookies (`SameSite=Lax`, configurable max-age).
- **Authentication Flow**:
  - `POST /v1/auth/login` processed via Spring Security `.formLogin()` with parameters `username` and `password`.
  - `AmcUserDetailsServiceImpl.java` retrieves `User` by email via `UserDao.findByEmail()`.
  - BCrypt (`BCryptPasswordEncoder`) validates password hashes.
  - `AmcAuthenticationSuccessHandler.java` serializes `AuthResponse` (user and company DTOs) to JSON and sets HTTP 200.
  - Failure handler returns RFC JSON with HTTP 401.
  - `POST /v1/auth/logout` invalidates session and clears `JSESSIONID`.
- **Tenant Context Extraction Filter**:
  - `AmcRequestContextFilter.java` runs `OncePerRequestFilter` after `AnonymousAuthenticationFilter`.
  - Reads authenticated username from `SecurityContextHolder`, loads `User` and `Company`, and initializes `AmcRequestContext.init(user, company)` inside a `ThreadLocal`. Always destroyed in a `finally` block.
- **CSRF & CORS**:
  - CookieCsrfTokenRepository with HttpOnly=false; ignores public endpoints (`/v1/auth/**`, `/v1/webhook/**`, `/actuator/**`).
  - `CorsRequestFilter.java` supports credentials and dynamic origin echoing.

---

## 3. Existing Tenant Isolation Mechanism

- **Tenant Scoping**: All tenant-owned records inherit from `CompanyBasedMongoAbstractDao.java`.
- **Company ID Enforcement**:
  - `companyId` is derived strictly on the backend from `contextFacade.getCompanyId()` or `AmcRequestContext.getCompanyId()`.
  - Never trusted or accepted from request bodies or parameters.
  - Cross-tenant cross-referencing validation ensures referenced entities (customers, equipment, contracts) belong strictly to the same `companyId` (as verified in `MultiTenantIsolationTest.java`).
- **Sequence Generator**:
  - `getNextAutoGeneratedId(prefix, companyId)` generates tenant-scoped sequences (e.g. `CUST001`, `AMC001`) via atomic `findAndModify` on collection `sequences_id`.

---

## 4. Existing User and Company Entities

- `User.java`:
  - Collection: `user`
  - Fields: `_id`, `email` (unique index), `password` (`@JsonIgnore`), `companyId` (indexed), `firstName`, `lastName`, `phone`, `role` (`UserRole`), `profileState` (`UserProfileState`), `active` (boolean), `createdAt`, `updatedAt`, `createdByInfo`, `updatedByInfo`.
  - Compound Index: `{'companyId': 1, 'role': 1, 'profileState': 1}`.
- `Company.java`:
  - Collection: `company`
  - Fields: `_id`, `businessName`, `businessType`, `ownerName`, `email` (unique index), `phone`, `address`, `city`, `state`, `pincode`, `timezone`, `subscriptionPlan`, `subscriptionStatus`, `trialStartDate`, `trialEndDate`, `active`, `profileState`.

---

## 5. Existing MongoDB Configuration

- `MongoConfig.java`:
  - Spring Data Mongo auto-configuration excluded in `application.yml`.
  - `MongoConfig` explicitly configures connection pooling (`maxConnectionsPerHost=100`, `minConnectionsPerHost=2`, socket and connect timeouts) via `MultiMongoProperties.java`.
  - Supplies primary `MongoTemplate` and `MongoClient`.
- **Auditing**: `BaseMongoEntity` stores `createdAt`, `updatedAt`, `createdByInfo`, `updatedByInfo` (`UserInfo` with `userId`, `alias`, `name`). Handled automatically by `MongoAbstractDao.insert()` and `update()`.

---

## 6. Existing Exception Handling

- `AmcGlobalExceptionHandler.java`:
  - `@ControllerAdvice` extending `ResponseEntityExceptionHandler`.
  - Standard RFC error payload: `ExceptionDetails.java` containing `status` (HttpStatus), `message`, and `errors` (List<String>).
  - Translates `AmcException` via `AmcErrorType.java` (`AMC_400`, `AMC_401`, `AMC_403`, `AMC_404`, `AMC_409`, `AMC_500`).
  - Translates Jakarta bean validation (`MethodArgumentNotValidException`) into structured field error messages.

---

## 7. Existing API Response Conventions

- **Singular Entities**: Return typed DTO directly (e.g. `CustomerDto`, `EquipmentDto`, `AmcContractDto`, `AuthResponse`).
- **Paginated Lists**: Uniform envelope `PaginatedResponse.java`:
  ```json
  {
    "content": [...],
    "page": 0,
    "pageSize": 20,
    "totalElements": 150,
    "totalPages": 8,
    "isLast": false
  }
  ```
  Generated using `PaginatedResponseUtil.java`.

---

## 8. Existing Frontend Architecture

- **Status**: The workspace currently only has the Maven Spring Boot backend. No frontend code directory existed.
- **Frontend Target**: A production-grade React 18 + Vite SPA will be constructed in `c:\AMC\amc-reminder\frontend`:
  - **Tooling**: Vite, React 18, React Router v6, Tailwind CSS, Lucide React icons, Axios with `withCredentials: true`.
  - **State**: AuthContext providing user/company state, role (`SUPER_ADMIN`, `ADMIN`, `EMPLOYEE`), permissions, and enabled modules (`SERVICE_AMC`, `ORDER_DELIVERY`).
  - **Role & Module Navigation**: Role-based layouts, conditional module menu rendering, full protected routing.

---

## 9. Existing Libraries and Dependencies

- **Spring Boot 3.5.2** on **Java 25 LTS**.
- **Undertow Embedded Web Server** (high-throughput non-blocking I/O).
- **Spring Data MongoDB 4.x** with custom Atlas connection pooling.
- **Spring Security 6.x** (session-based authentication with BCrypt).
- **Apache POI 5.3.0** (Excel bulk import and formatted template generation).
- **AWS SDK v2 SES (2.29.51)** for transactional email.
- **SpringDoc OpenAPI 2.8.5** (`/swagger-ui.html` and `/v3/api-docs`).
- **Lombok 1.18.40**, **Apache Commons Lang3**, **HttpClient5**.

---

## 10. Functionality Already Implemented

1. Multi-tenant company registration (`POST /v1/auth/register`).
2. Spring Security form login (`POST /v1/auth/login`) with `JSESSIONID` session cookies.
3. User session retrieval (`GET /v1/auth/me`, `GET /v1/auth/status`).
4. Customer CRUD with auto-generated customer codes (`CUST001`), searching, filtering, and Excel batch import.
5. Customer equipment management (AC, RO, CCTV, etc.) linked to customers.
6. AMC contract lifecycle:
   - Creation with unique `amcNumber` (`AMC001`).
   - Contract duration and date validation.
   - Non-destructive AMC renewal chaining (`previousContractId` & `renewedContractId`).
   - Contract cancellation with automatic reminder job purging.
   - Expiry querying.
7. Cadence reminder engine:
   - Configurable reminder days (e.g. 30, 15, 7, 1 day before expiry).
   - Distributed atomic job claiming via MongoDB `findAndModify` (`lockedUntil`).
   - Abandoned lock recovery.
   - Omnichannel dispatching via Meta WhatsApp Cloud API and AWS SES (with dev mocks).
8. Customer call/visit follow-up logging (`/v1/follow-up`).
9. Dashboard summary KPI calculations for AMC contracts.

---

## 11. Functionality Missing

1. **Role Alignment & Platform Administration**:
   - `UserRole` needs exact roles: `SUPER_ADMIN`, `ADMIN`, `EMPLOYEE`.
   - Super Admin security access (platform-wide queries without tenant filtering).
   - Super Admin Controller & APIs: tenant listing, tenant activation/suspension, subscription plan management, tenant module entitlement assignment, platform metrics.
   - Prevention of public signup as `SUPER_ADMIN`.
2. **Employee Management**:
   - Admin APIs to invite/create, update, activate/deactivate employees under their `companyId`.
   - Simple permission mechanism (`CUSTOMER_VIEW`, `SERVICE_REQUEST_UPDATE`, `AMC_VIEW`, etc.) stored on `User`.
3. **Module Entitlement Architecture**:
   - Tenant-level entitlement for `SERVICE_AMC` and `ORDER_DELIVERY`.
   - Backend module access guards (`@PreAuthorize` / module entitlement validation).
4. **Engine 1 Extension — Complete Service & AMC Workflow**:
   - Configurable service master data (categories, service types, service charges).
   - Complete Service Request lifecycle: `OPEN` -> `ASSIGNED` -> `IN_PROGRESS` -> `COMPLETED` -> `CANCELLED`.
   - Employee assignment and re-assignment.
   - Service Visit management (inspection, spare parts, final verification, remarks, next service due date).
   - Equipment service history linking.
   - Configurable AMC visit tracking (numberOfVisits, completedVisits, remainingVisits).
5. **Engine 2 — Complete Order & Delivery Management**:
   - Product master data management with tenant-specific pricing.
   - Common Order infrastructure with itemized details.
   - Walk-in Laundry workflow: item-wise clothes entry, piece calculation, order receipt, status tracking (`RECEIVED`, `PROCESSING`, `READY`, `DELIVERED`, `CANCELLED`).
   - Water delivery workflow: 20-litre cans, recurring subscriptions (daily/weekly schedules), automated daily delivery order generation, employee delivery assignment, delivered quantity vs returned empty-can tracking.
6. **Common Finance & Customer Ledger**:
   - Financial ledger entries, customer balance calculation, payment tracking (CASH, UPI, CARD, BANK_TRANSFER), invoice generation.
   - Empty-can container ledger kept strictly separate from monetary accounting.
7. **Role-Based Dashboards**:
   - Super Admin Platform Dashboard (tenants, growth, module distribution, platform stats).
   - Admin Business Dashboard (filtered by enabled modules).
   - Employee Dashboard (assigned service requests, visits, orders, deliveries).
8. **Frontend Implementation**:
   - Full React 18 + Vite SPA with role-based layouts, forms, tables, dashboards, and responsive UI.

---

## 12. Proposed New Classes and Modules

### Backend Additions in `amc-service`:

#### Models / Entities:
- `enums/BusinessModule.java` (`SERVICE_AMC`, `ORDER_DELIVERY`)
- `enums/ServiceRequestStatus.java` (`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`)
- `enums/ServicePriority.java` (`LOW`, `MEDIUM`, `HIGH`, `URGENT`)
- `enums/VisitStatus.java` (`SCHEDULED`, `COMPLETED`, `CANCELLED`)
- `enums/OrderStatus.java` (`RECEIVED`, `PROCESSING`, `READY`, `DELIVERED`, `CANCELLED`)
- `enums/DeliveryStatus.java` (`PENDING`, `ASSIGNED`, `OUT_FOR_DELIVERY`, `DELIVERED`, `FAILED`, `CANCELLED`)
- `enums/DeliveryFrequency.java` (`DAILY`, `ALTERNATE_DAYS`, `WEEKLY_CUSTOM`)
- `enums/PaymentMethod.java` (`CASH`, `UPI`, `BANK_TRANSFER`, `CARD`, `OTHER`)
- `enums/PaymentStatus.java` (`UNPAID`, `PARTIALLY_PAID`, `PAID`, `REFUNDED`)
- `enums/TransactionType.java` (`CHARGE`, `PAYMENT`, `ADJUSTMENT`)
- `model/entity/ServiceMasterData.java` (categories, types, standard charges)
- `model/entity/ServiceRequest.java` (service request ticket)
- `model/entity/ServiceVisit.java` (visit logs, parts used, charges)
- `model/entity/Product.java` (laundry items, water cans, prices)
- `model/entity/Order.java` (common order header with items)
- `model/entity/WaterSubscription.java` (recurring delivery schedule)
- `model/entity/DeliveryOrder.java` (generated daily delivery ticket)
- `model/entity/CustomerLedgerEntry.java` (monetary debits/credits, balance)
- `model/entity/CanInventoryLedger.java` (cans delivered, returned, customer holding)
- `model/entity/SubscriptionPlanDefinition.java` (platform subscription plans)

#### DAOs in `repository/`:
- `ServiceMasterDataDao.java`
- `ServiceRequestDao.java`
- `ServiceVisitDao.java`
- `ProductDao.java`
- `OrderDao.java`
- `WaterSubscriptionDao.java`
- `DeliveryOrderDao.java`
- `CustomerLedgerDao.java`
- `CanInventoryLedgerDao.java`
- `SubscriptionPlanDao.java`

#### Services in `service/`:
- `SuperAdminService.java` (tenant management, plans, platform KPIs)
- `EmployeeService.java` (employee user creation, role assignment, permissions)
- `ServiceRequestService.java` (lifecycle, assignment, status flow)
- `ServiceVisitService.java` (visit logging, equipment service history)
- `ServiceMasterDataService.java` (configurable tenant master data)
- `ProductService.java` (product catalog)
- `OrderService.java` (order creation, laundry walk-in workflow, payments)
- `WaterDeliveryService.java` (subscriptions, daily generation, empty-can ledger)
- `BillingLedgerService.java` (customer invoices, payments, balances)
- `DeliveryJobScheduler.java` (automated daily recurring delivery generation)

#### Controllers in `controller/`:
- `SuperAdminControllerV1.java` (`/v1/super-admin/**`)
- `EmployeeControllerV1.java` (`/v1/employee/**`)
- `ServiceMasterDataControllerV1.java` (`/v1/service-master/**`)
- `ServiceRequestControllerV1.java` (`/v1/service-request/**`)
- `ServiceVisitControllerV1.java` (`/v1/service-visit/**`)
- `ProductControllerV1.java` (`/v1/product/**`)
- `OrderControllerV1.java` (`/v1/order/**`)
- `WaterDeliveryControllerV1.java` (`/v1/water-delivery/**`)
- `BillingLedgerControllerV1.java` (`/v1/billing/**`)

---

## 13. Existing Classes Requiring Modification

1. `UserRole.java`:
   Update to `SUPER_ADMIN`, `ADMIN`, `EMPLOYEE` (with `OWNER` / `STAFF` compatibility).
2. `User.java`:
   Add `permissions` (`Set<String>`).
3. `Company.java`:
   Add `enabledModules` (`Set<BusinessModule>`) and `subscriptionPlanId`.
4. `AmcUserDetailsServiceImpl.java`:
   Allow `SUPER_ADMIN` login without requiring a tenant `companyId`, grant `ROLE_SUPER_ADMIN` authority and user permissions as granted authorities.
5. `AmcRequestContextFilter.java`:
   Gracefully bypass tenant loading when user is `SUPER_ADMIN` (init user with null company).
6. `AmcAuthenticationSuccessHandler.java`:
   Gracefully serialize `AuthResponse` when company is null (for `SUPER_ADMIN`).
7. `AuthService.java`:
   Set default role to `ADMIN`, initialize default enabled module (`SERVICE_AMC`), allow `getCurrentUser()` for `SUPER_ADMIN`.
8. `AmcContract.java`:
   Add `numberOfVisits`, `completedVisits`, `remainingVisits`, `coverageDetails`.

---

## 14. Potential Architectural Risks & Mitigations

| Risk | Impact | Architectural Mitigation |
|---|---|---|
| **Super Admin Context Leakage** | Platform queries inadvertently scoped by tenant filter | Platform queries use `MongoAbstractDao` directly; `SUPER_ADMIN` role check bypasses tenant filter. |
| **Privilege Escalation** | Attacker assigns `SUPER_ADMIN` or arbitrary `companyId` | Public registration endpoint strictly sets role to `ADMIN` and creates a fresh company. Employee creation endpoint extracts `companyId` strictly from authenticated user. |
| **Duplicate Delivery Order Generation** | Scheduled job runs multiple times or across workers | Compound unique index on `{'companyId': 1, 'subscriptionId': 1, 'deliveryDate': 1}`. Atomic `upsert` or check-before-insert prevents duplicates. |
| **Financial vs Can Ledger Contamination** | Currency amounts mixed with container counts | Separate collections: `customer_ledger` (monetary transactions with BigDecimal) and `can_inventory_ledger` (empty-can counts with integers). |
| **AMC Contract History Destruction** | Renewal modifies original contract | Preserved existing non-destructive renewal: old contract status set to `RENEWED` with `renewedContractId`, new contract created with `previousContractId`. |
| **Frontend Session Cookie Mismatch** | Cross-origin requests lose `JSESSIONID` | Axios configured with `withCredentials: true`; Vite dev proxy routes `/v1/**` directly to backend `http://localhost:8080`. |
