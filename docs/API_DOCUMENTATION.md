# LocalBiz SaaS Platform — REST API Documentation

Base URL: `http://localhost:8080/v1`  
Authentication: Session Cookie (`JSESSIONID`) with `withCredentials: true`.

---

## 1. Authentication Endpoints

### 1.1 Register Business Tenant
- **URL**: `POST /v1/auth/register`
- **Access**: Public
- **Request Body**:
```json
{
  "businessName": "Apex Services & Water",
  "businessType": "MULTI_CATEGORY",
  "ownerName": "John Doe",
  "email": "owner@apexservices.com",
  "password": "StrongPassword123!",
  "phone": "+919876543210",
  "address": "123 High Street",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pincode": "400001"
}
```
- **Response**: `201 Created`
```json
{
  "user": {
    "id": "USR-...",
    "email": "owner@apexservices.com",
    "name": "John Doe",
    "role": "ADMIN",
    "active": true
  },
  "company": {
    "id": "COMP-...",
    "name": "Apex Services & Water",
    "enabledModules": ["SERVICE_AMC", "ORDER_DELIVERY"]
  },
  "message": "Registration successful"
}
```

### 1.2 User Login
- **URL**: `POST /v1/auth/login`
- **Access**: Public
- **Content-Type**: `application/x-www-form-urlencoded`
- **Body**: `username=owner%40apexservices.com&password=StrongPassword123%21`
- **Response**: `200 OK` (Sets `Set-Cookie: JSESSIONID=...; Path=/; HttpOnly; SameSite=Lax`)

### 1.3 Current User Info
- **URL**: `GET /v1/auth/me`
- **Access**: Authenticated

### 1.4 Logout
- **URL**: `POST /v1/auth/logout`
- **Access**: Authenticated (Invalidates session, removes cookie)

---

## 2. Super Admin Endpoints (Platform Administrator)

### 2.1 Platform KPI Metrics
- **URL**: `GET /v1/super-admin/dashboard`
- **Access**: `ROLE_SUPER_ADMIN`
- **Response**:
```json
{
  "totalTenants": 12,
  "activeTenants": 11,
  "suspendedTenants": 1,
  "totalMonthlyRecurringRevenue": 29990.0,
  "tenantsByPlan": {
    "SERVICE_PRO": 5,
    "ORDER_DELIVERY_PRO": 4,
    "LOCALBIZ_ALL_IN_ONE": 3
  }
}
```

### 2.2 List All Tenants
- **URL**: `GET /v1/super-admin/tenants?page=0&size=20`
- **Access**: `ROLE_SUPER_ADMIN`

### 2.3 Suspend / Activate Tenant
- **URL**: `PATCH /v1/super-admin/tenants/{companyId}/state?state=SUSPENDED`
- **Access**: `ROLE_SUPER_ADMIN`

### 2.4 Update Tenant Modules
- **URL**: `PATCH /v1/super-admin/tenants/{companyId}/modules`
- **Access**: `ROLE_SUPER_ADMIN`
- **Body**:
```json
{
  "enabledModules": ["SERVICE_AMC", "ORDER_DELIVERY"]
}
```

### 2.5 Assign Subscription Plan
- **URL**: `PATCH /v1/super-admin/tenants/{companyId}/plan`
- **Access**: `ROLE_SUPER_ADMIN`
- **Body**:
```json
{
  "subscriptionPlanId": "LOCALBIZ_ALL_IN_ONE"
}
```

---

## 3. Employee & Staff Management Endpoints

### 3.1 List Company Employees
- **URL**: `GET /v1/employees`
- **Access**: `ROLE_ADMIN`

### 3.2 Create Employee
- **URL**: `POST /v1/employees`
- **Access**: `ROLE_ADMIN`
- **Body**:
```json
{
  "firstName": "Rahul",
  "lastName": "Verma",
  "email": "rahul.technician@business.com",
  "phone": "9811223344",
  "password": "EmpPassword123!",
  "permissions": [
    "CUSTOMER_VIEW",
    "EQUIPMENT_VIEW",
    "SERVICE_REQUEST_VIEW",
    "SERVICE_REQUEST_UPDATE",
    "DELIVERY_VIEW",
    "DELIVERY_EXECUTE"
  ]
}
```

### 3.3 Update Employee Permissions
- **URL**: `PATCH /v1/employees/{employeeId}/permissions`
- **Access**: `ROLE_ADMIN`
- **Body**:
```json
{
  "permissions": ["CUSTOMER_VIEW", "SERVICE_REQUEST_VIEW", "SERVICE_REQUEST_UPDATE"]
}
```

---

## 4. Engine 1: Service & AMC Endpoints

### 4.1 Equipment Endpoints
- `GET /v1/equipment?page=0&size=50`
- `POST /v1/equipment`:
```json
{
  "customerId": "CUST-001",
  "category": "AC",
  "brand": "Daikin",
  "model": "FTKP50TV",
  "serialNumber": "SN-DK-88992",
  "installationDate": "2025-05-15T00:00:00.000Z",
  "location": "Living Room"
}
```

### 4.2 Service Requests
- `GET /v1/service-requests?page=0&size=50`
- `POST /v1/service-requests`:
```json
{
  "customerId": "CUST-001",
  "equipmentId": "EQ-001",
  "serviceType": "Breakdown Repair",
  "issueDescription": "Outdoor unit fan not spinning, blowing warm air",
  "servicePriority": "HIGH",
  "preferredVisitDate": "2026-11-04T10:00:00.000Z",
  "estimatedCost": 600.00
}
```
- `PATCH /v1/service-requests/{id}/assign?employeeId=EMP-001`
- `PATCH /v1/service-requests/{id}/status?status=RESOLVED&resolutionCode=CAPACITOR_REPLACED&notes=Swapped+dual+run+capacitor`

### 4.3 Log Service Visit
- `POST /v1/service-visits`:
```json
{
  "serviceRequestId": "SR-001",
  "customerId": "CUST-001",
  "assignedUserId": "EMP-001",
  "scheduledDate": "2026-11-04T11:00:00.000Z",
  "visitType": "BREAKDOWN",
  "technicianNotes": "Replaced run capacitor and cleaned condenser coil",
  "partsReplaced": ["Dual Run Capacitor 35uF"],
  "laborCost": 350.00,
  "partsCost": 450.00
}
```

### 4.4 Annual Maintenance Contracts (AMC)
- `GET /v1/amc?page=0&size=50`
- `POST /v1/amc`:
```json
{
  "customerId": "CUST-001",
  "equipmentId": "EQ-001",
  "contractType": "COMPREHENSIVE",
  "startDate": "2026-11-01T00:00:00.000Z",
  "endDate": "2027-10-31T00:00:00.000Z",
  "amount": 3500.00,
  "numberOfVisits": 4,
  "coverageDetails": "All gas charges and compressor repairs included"
}
```
- `POST /v1/amc/{id}/renew` (Non-destructive renewal):
```json
{
  "startDate": "2027-11-01T00:00:00.000Z",
  "endDate": "2028-10-31T00:00:00.000Z",
  "amount": 3800.00,
  "contractType": "COMPREHENSIVE",
  "notes": "Year 2 Renewal Agreement"
}
```
- `GET /v1/amc/{id}/renewals` (Retrieves full audit chain of renewals)

---

## 5. Engine 2: Order & Delivery Endpoints

### 5.1 Product Catalog
- `GET /v1/products?page=0&size=100`
- `POST /v1/products`:
```json
{
  "productName": "Dry Clean - Suit 2 Pcs",
  "productCategory": "LAUNDRY",
  "unit": "PIECE",
  "sellingPrice": 350.00
}
```

### 5.2 Laundry Walk-In Orders
- `GET /v1/orders?page=0&size=50`
- `POST /v1/orders`:
```json
{
  "customerId": "CUST-001",
  "orderType": "LAUNDRY",
  "items": [
    { "itemName": "Dry Clean - Suit 2 Pcs", "quantity": 2, "unitPrice": 350.00 },
    { "itemName": "Steam Iron - Shirt", "quantity": 5, "unitPrice": 30.00 }
  ],
  "discount": 50.00,
  "tax": 0.00,
  "paidAmount": 400.00,
  "paymentMethod": "UPI"
}
```
- `PATCH /v1/orders/{id}/status?status=READY_FOR_PICKUP&notes=Packaged+in+bag+%2312`

### 5.3 Water Delivery Subscriptions & Daily Runs
- `POST /v1/water-delivery/subscriptions`:
```json
{
  "customerId": "CUST-001",
  "productId": "PROD-20L-CAN",
  "quantity": 2,
  "unitPrice": 60.00,
  "frequency": "DAILY",
  "startDate": "2026-11-01T00:00:00.000Z"
}
```
- `GET /v1/water-delivery/daily?deliveryDate=2026-11-04`
- `PATCH /v1/water-delivery/daily/{id}/status?status=DELIVERED`
- `POST /v1/water-delivery/daily/{id}/can-return?emptyCansCollected=2`
- `GET /v1/water-delivery/can-ledger/{customerId}`
- `GET /v1/water-delivery/can-ledger/{customerId}/transactions`

### 5.4 Generic Business Types Master (Dynamic Engine Configuration)
- `GET /v1/business-types`: List all active business types (e.g. LAUNDRY, WATER_DELIVERY, MILK_DELIVERY, TIFFIN_DELIVERY, NEWSPAPER_DELIVERY, GROCERY_DELIVERY, OTHER).
- `GET /v1/business-types/{code}`: Get details and capability configuration of a specific business type.
- `POST /v1/business-types`:
```json
{
  "code": "TIFFIN_DELIVERY",
  "displayName": "Daily Meal & Tiffin Delivery",
  "description": "Subscription meal service with 3-tier stainless steel containers",
  "defaultFulfillmentMode": "DELIVERY",
  "supportsReturnableContainers": true,
  "supportsRecurringSubscription": true
}
```

### 5.5 Generic Order Fulfillments & Delivery Runs
- `GET /v1/fulfillments?businessTypeCode=WATER_DELIVERY&status=SCHEDULED&page=0&size=50`
- `PATCH /v1/fulfillments/{id}/status`:
  - `status`: Target fulfillment status (`SCHEDULED`, `OUT_FOR_DELIVERY`, `READY_FOR_PICKUP`, `COMPLETED`, `FAILED`, `CANCELLED`)
  - `returnableItemsCollected`: Number of reusable containers/assets collected during fulfillment (automatically credited to container ledger)
  - `failureReason`: Failure description if marked FAILED
  - `notes`: Operational notes
- `PATCH /v1/fulfillments/{id}/assign?employeeId=EMP-001`: Assign driver/technician to fulfillment

### 5.6 Generic Order Subscriptions (Recurring Generation)
- `GET /v1/order-subscriptions?businessTypeCode=MILK_DELIVERY&page=0&size=50`
- `POST /v1/order-subscriptions`:
```json
{
  "customerId": "CUST-001",
  "productId": "PROD-MILK-01",
  "businessTypeCode": "MILK_DELIVERY",
  "frequency": "DAILY",
  "quantity": 2,
  "unitPrice": 45.00,
  "deliveryAddress": "Flat 204, Green Valley",
  "startDate": "2026-11-01"
}
```
- `PATCH /v1/order-subscriptions/{id}/status?status=PAUSED`: Pause or resume recurring schedule
- `POST /v1/order-subscriptions/generate?targetDate=2026-11-05`: Idempotently generates orders, fulfillment tasks, and ledger charges for all active subscriptions across the tenant

### 5.7 Generic Returnable Containers & Asset Ledger
- `GET /v1/returnables/balance/{customerId}?assetType=20L_WATER_CAN`: Returns the customer's net holding balance of returnable assets
- `GET /v1/returnables/ledger/{customerId}?assetType=TIFFIN_BOX_3_TIER&page=0&size=50`: Complete audit trail of asset issues and returns
- `POST /v1/returnables/return?customerId=CUST-001&assetType=20L_WATER_CAN&quantity=2&notes=Returned+at+depot`: Records counter return and updates balance

---

## 6. Shared Financial Customer Ledger

### 6.1 Statement & Balance
- `GET /v1/ledger/customer/{customerId}?page=0&size=50`
- `GET /v1/ledger/customer/{customerId}/balance` (Returns net balance in INR)

### 6.2 Record Customer Payment
- `POST /v1/ledger/customer/{customerId}/payment?amount=1000.00&paymentMethod=UPI&referenceNumber=UPI/99882211&notes=Account+settlement`
