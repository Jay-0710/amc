# LocalBiz SaaS Platform — Final Architecture Specification

## 1. System Overview

The **LocalBiz SaaS Platform** is a multi-tenant software-as-a-service application designed specifically for local service businesses and retail delivery operators. The platform provides two core business engines:

1. **Service & AMC Management Engine**: Equipment tracking, breakdown service requests, field technician dispatch, service visit reports, and annual maintenance contracts (AMC) with non-destructive renewal chains.
2. **Order & Delivery Management Engine**: Product and pricing catalog, walk-in laundry order processing, recurring water-can subscriptions, automated daily delivery run generation, and separate empty-can container ledger accounting.

Complementing these two engines are a **Shared Financial Customer Ledger** (accounts receivable, debits, credits, running balances), **Multi-Tenant Administration**, and a **Platform Super Admin Control Center**.

---

## 2. High-Level Architectural Diagram

```
+---------------------------------------------------------------------------------------+
|                                    CLIENT TIER                                        |
|   React 18 + Vite SPA | Responsive Tailwind UI | HttpOnly Cookie Session (JSESSIONID) |
+-------------------------------------------+-------------------------------------------+
                                            |
                                  HTTPS / REST APIs (v1)
                                            |
+-------------------------------------------v-------------------------------------------+
|                                  SECURITY & GATEWAY                                   |
|   CorsRequestFilter -> AmcRequestContextFilter -> Spring Security 6.x Filters          |
|   - Super Admin: GrantedAuthority("ROLE_SUPER_ADMIN"), companyId = null               |
|   - Business Admin: GrantedAuthority("ROLE_ADMIN"), companyId = <TENANT_ID>           |
|   - Employee: GrantedAuthority("ROLE_EMPLOYEE") + Authorities("PERM_*"), companyId   |
+-------------------------------------------+-------------------------------------------+
                                            |
+-------------------------------------------v-------------------------------------------+
|                           BUSINESS SERVICE APPLICATION LAYER                          |
|                                                                                       |
|   +----------------------------+   +-----------------------------+                    |
|   |   Platform Administration  |   |     Tenant & Staff Core     |                    |
|   |   - SuperAdminService      |   |     - AuthService           |                    |
|   |   - SubscriptionPlanDef    |   |     - EmployeeService       |                    |
|   +----------------------------+   +-----------------------------+                    |
|                                                                                       |
|   +----------------------------+   +------------------------------------------+       |
|   |  Engine 1: Service & AMC   |   |        Engine 2: Order & Delivery        |       |
|   |  - EquipmentService        |   |   - OrderDeliveryBusinessTypeService     |       |
|   |  - ServiceRequestService   |   |   - GenericPricingService (BigDecimal)   |       |
|   |  - ServiceVisitService     |   |   - ProductService                       |       |
|   |  - AmcService              |   |   - OrderService                         |       |
|   |  - ServiceMasterDataService|   |   - GenericOrderFulfillmentService       |       |
|   |                            |   |   - GenericOrderSubscriptionService      |       |
|   |                            |   |   - ReturnableItemTrackingService        |       |
|   |                            |   |   - WaterDeliveryService (Backward Compat|       |
|   +----------------------------+   +------------------------------------------+       |
|                                                                                       |
|   +--------------------------------------------------------------+                    |
|   |              Shared Finance: BillingLedgerService            |                    |
|   |              Dashboards: DashboardService                    |                    |
|   +--------------------------------------------------------------+                    |
+-------------------------------------------+-------------------------------------------+
                                            |
+-------------------------------------------v-------------------------------------------+
|                              DATA PERSISTENCE TIER (MONGODB)                          |
|   All tenant documents partitioned by `companyId` compound indexes:                   |
|   { companyId: 1, _id: 1 }, { companyId: 1, customerId: 1 }, etc.                      |
+---------------------------------------------------------------------------------------+
```

---

## 3. Multi-Tenancy & Data Isolation Model

### 3.1 Partitioning Strategy
- **Shared Database, Shared Schema, Scoped Queries**: Every business tenant entity contains an indexed, immutable `companyId` attribute.
- **Context Injection**: `AmcRequestContextFilter` extracts the authenticated `User` from the Spring `SecurityContextHolder`. The tenant `companyId` is stored in the thread-local context `CompanyContext`.
- **Zero Frontend Trust**: Frontend API requests NEVER provide `companyId` in request bodies or query parameters. The backend derives `companyId` exclusively from `CompanyContext.getCompanyId()`.
- **Super Admin Platform Bypass**: Super Admin users have `companyId = null`. Platform queries in `SuperAdminService` are explicitly unscoped to view aggregate metrics across all tenants.

### 3.2 Tenant Lifecycle States
1. `ACTIVE`: Full read/write access to all entitled modules.
2. `SUSPENDED`: Logins rejected with `401 Unauthorized` / "Company account is suspended"; active sessions blocked by filter.
3. `PENDING`: Initial state during business registration before email confirmation or plan activation.

---

## 4. Role-Based Access Control (RBAC)

The system maintains exactly three primary roles stored in a **single `User` collection**:

```java
public enum UserRole {
    SUPER_ADMIN,
    ADMIN,
    EMPLOYEE
}
```

### 4.1 Permissions Matrix

| Permission | SUPER_ADMIN | ADMIN | EMPLOYEE |
|---|:---:|:---:|:---:|
| Platform Dashboard & MRR | YES | NO | NO |
| Tenant Lifecycle (Activate/Suspend) | YES | NO | NO |
| Subscription Plan Configuration | YES | NO | NO |
| Business Settings & Profile | YES | YES | NO |
| Employee Account Creation & Permissions | NO | YES | NO |
| Customer View / Create / Edit | YES | YES | Configurable (`CUSTOMER_*`) |
| Equipment View / Create / Edit | YES | YES | Configurable (`EQUIPMENT_*`) |
| Service Request View / Create / Edit | YES | YES | Configurable (`SERVICE_REQUEST_*`) |
| Service Visit Logging | YES | YES | YES |
| AMC Contract Creation & Renewal | YES | YES | Configurable (`AMC_*`) |
| Products & Catalog Management | YES | YES | NO |
| Laundry Order Creation & Status | YES | YES | Configurable (`ORDER_*`) |
| Water Delivery Subscriptions | YES | YES | Configurable (`DELIVERY_*`) |
| Daily Delivery Execution & Can Return | YES | YES | Configurable (`DELIVERY_EXECUTE`) |
| Financial Ledger & Payment Posting | YES | YES | Configurable (`CUSTOMER_UPDATE`) |

---

## 5. Module Entitlement Architecture

Businesses register for one or both modules:
- `SERVICE_AMC`: Activates equipment tracking, breakdown tickets, visits, AMC agreements, and service master data.
- `ORDER_DELIVERY`: Activates catalog, laundry counter orders, water subscriptions, daily deliveries, and empty-can ledger.

Both the UI navigation and backend endpoints are guarded by module entitlements:
- UI hides links and prevents route entry if `company.enabledModules` does not contain the required module.
- Backend services verify module enablement on sensitive operational calls.

---

## 6. Non-Destructive AMC Renewal Pattern

When an AMC contract expires or is renewed:
1. The existing `AmcContract` document status transitions to `EXPIRED` or `RENEWED`.
2. A new `AmcContract` document is inserted with:
   - `previousContractId` referencing the old contract.
   - `numberOfVisits` set to the new agreement allowance.
   - `completedVisits = 0`.
   - New `startDate` and `endDate`.
3. The old contract's `renewedContractId` is updated to point to the new contract.
4. Complete historical audit trails remain immutable for dispute resolution.

---

## 7. Decoupled Dual Ledger Architecture

The system strictly decouples **Reusable Container/Asset Inventory Accounting** from **Financial Accounting**:

1. **Universal Returnable Item Ledger (`ReturnableItemLedger`)**:
   - Accounts for physical reusable assets across any business type:
     - 20-liter water cans (`20L_WATER_CAN`)
     - Glass milk bottles / crates (`GLASS_MILK_BOTTLE`)
     - Stainless steel meal carriers (`TIFFIN_BOX_3_TIER`)
     - Commercial laundry hampers (`LAUNDRY_HAMPER`)
   - `ISSUED`: Delivery or order fulfillment increases customer holding.
   - `RETURNED`: Field pickup or depot collection decreases customer holding.
   - Running container balance: `balance = previous_balance + issued - returned`.
   - **Zero financial side effects**: Physical container accounting is completely independent of customer credit/debit balances.

2. **Customer Financial Ledger (`CustomerLedgerEntry`)**:
   - Accounts for monetary balances (Rupees, formatted using `BigDecimal`).
   - `DEBIT`: Invoice creation, AMC contract fee, service visit charges, retail orders.
   - `CREDIT`: Cash payments, UPI transfers, bank deposits, refunds.
   - Running financial balance: `balance = previous_balance + debit - credit`.

---

## 8. Generic Order & Delivery Architecture (50+ Business Categories Support)

Rather than implementing fragmented, separate architectures for Laundry, Water Delivery, Milk Delivery, Tiffin, Newspaper, etc., the platform provides **ONE Generic Order & Delivery Engine**:

1. **Exactly Two Primary Business Engine Types**:
   - `SERVICE_AMC` (Service & AMC Management)
   - `ORDER_DELIVERY` (Generic Order & Delivery Management)
2. **Configurable Business Type Master (`order_delivery_business_types`)**:
   - Business categories are configured dynamically at runtime without backend code changes.
   - Pre-seeded with: `LAUNDRY`, `WATER_DELIVERY`, `MILK_DELIVERY`, `TIFFIN_DELIVERY`, `NEWSPAPER_DELIVERY`, `GROCERY_DELIVERY`, `OTHER`.
   - Admins can define custom fulfillment modes (`CUSTOMER_COLLECTION`, `DELIVERY`, `CUSTOMER_PICKUP`), container tracking flags, and subscription capabilities.
3. **High-Precision BigDecimal Pricing**:
   - Handled exclusively by `GenericPricingService` with `scale=2` and `RoundingMode.HALF_UP`.
   - Guaranteed consistency across subtotal, discounts, tax, and pending balances.
4. **Idempotent Recurring Generation**:
   - `GenericOrderSubscriptionService` generates daily/weekly delivery orders, auto-creates fulfillment dispatch records, and charges customer ledgers with idempotency keys preventing double-billing.
