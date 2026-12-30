# LocalBiz SaaS Platform — MongoDB Collections & Schema Reference

All tenant collections are hosted in a single MongoDB database and strictly segregated using the indexed `companyId` attribute.

---

## 1. Core Platform & User Collections

### `users`
Stores all platform actors: Super Admins, Business Admins, and Employees.
- **Indexes**:
  - `{ email: 1 }` (unique)
  - `{ companyId: 1, role: 1 }`
  - `{ companyId: 1, active: 1 }`
- **Fields**:
  - `_id`: ObjectId / String
  - `companyId`: String (null for Super Admin, mandatory for Admin/Employee)
  - `email`: String (unique)
  - `password`: String (BCrypt hash)
  - `firstName`, `lastName`, `phone`: String
  - `role`: Enum (`SUPER_ADMIN`, `ADMIN`, `EMPLOYEE`)
  - `permissions`: Set of Strings (`CUSTOMER_VIEW`, `EQUIPMENT_VIEW`, etc.)
  - `active`: Boolean
  - `createdAt`, `updatedAt`: Date

### `companies`
Stores business tenant accounts.
- **Indexes**:
  - `{ _id: 1 }` (unique)
  - `{ state: 1 }`
  - `{ subscriptionPlanId: 1 }`
- **Fields**:
  - `_id`: String (e.g. `COMP-123456`)
  - `name`: String
  - `businessType`: Enum (`AC`, `RO`, `CCTV`, `MULTI_CATEGORY`, `OTHER`)
  - `state`: Enum (`ACTIVE`, `SUSPENDED`, `PENDING`)
  - `enabledModules`: Set of Enums (`SERVICE_AMC`, `ORDER_DELIVERY`)
  - `subscriptionPlanId`: String
  - `address`, `city`, `stateAddress`, `pincode`: String
  - `phone`, `email`: String
  - `createdAt`, `updatedAt`: Date

### `subscription_plans`
Stores available SaaS pricing tiers and quotas.
- **Indexes**:
  - `{ code: 1 }` (unique)
- **Fields**:
  - `_id`: String
  - `code`: String (e.g. `SERVICE_PRO`, `ORDER_DELIVERY_PRO`)
  - `name`: String
  - `description`: String
  - `monthlyPrice`, `annualPrice`: Double
  - `maxUsers`, `maxCustomers`: Integer
  - `supportedModules`: Set of Enums
  - `features`: List of Strings
  - `active`: Boolean

---

## 2. Customer Directory Collection

### `customers`
Stores client records belonging to each business tenant.
- **Indexes**:
  - `{ companyId: 1, phone: 1 }`
  - `{ companyId: 1, name: 1 }`
  - `{ companyId: 1, createdAt: -1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `name`: String
  - `phone`, `alternatePhone`, `email`: String
  - `address`, `city`, `state`, `pincode`: String
  - `notes`, `source`: String
  - `whatsAppConsented`: Boolean
  - `createdAt`, `updatedAt`: Date

---

## 3. Engine 1: Service & AMC Collections

### `equipment`
Customer appliances under service or AMC contract.
- **Indexes**:
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, serialNumber: 1 }`
  - `{ companyId: 1, category: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `category`: Enum (`AC`, `RO`, `CCTV`, `WASHING_MACHINE`, `REFRIGERATOR`, `OTHER`)
  - `brand`, `model`, `serialNumber`: String
  - `installationDate`, `warrantyExpiryDate`: Date
  - `location`, `notes`: String

### `service_requests`
Breakdown repair tickets and on-demand maintenance requests.
- **Indexes**:
  - `{ companyId: 1, ticketNumber: 1 }`
  - `{ companyId: 1, status: 1 }`
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, assignedUserId: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`, `equipmentId`: String
  - `ticketNumber`: String (e.g. `SR-202611-0001`)
  - `serviceType`: String
  - `issueDescription`: String
  - `servicePriority`: Enum (`LOW`, `MEDIUM`, `HIGH`, `URGENT`)
  - `status`: Enum (`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `ON_HOLD`, `RESOLVED`, `CANCELLED`)
  - `assignedUserId`: String
  - `estimatedCost`: BigDecimal
  - `preferredVisitDate`, `resolvedDate`: Date
  - `resolutionCode`, `technicianNotes`: String

### `service_visits`
Field technician visits logged against service requests or AMC intervals.
- **Indexes**:
  - `{ companyId: 1, serviceRequestId: 1 }`
  - `{ companyId: 1, assignedUserId: 1, scheduledDate: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `serviceRequestId`, `customerId`, `assignedUserId`: String
  - `scheduledDate`, `completedDate`: Date
  - `visitStatus`: Enum (`SCHEDULED`, `COMPLETED`, `CANCELLED`)
  - `visitType`: String (`ROUTINE`, `BREAKDOWN`, `AMC_SERVICE`)
  - `technicianNotes`: String
  - `partsReplaced`: List of Strings
  - `laborCost`, `partsCost`: BigDecimal

### `amc_contracts`
Annual Maintenance Contracts supporting non-destructive renewals.
- **Indexes**:
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, contractNumber: 1 }`
  - `{ companyId: 1, status: 1 }`
  - `{ companyId: 1, endDate: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`, `equipmentId`: String
  - `contractNumber`: String (e.g. `AMC-202611-0042`)
  - `contractType`: Enum (`COMPREHENSIVE`, `NON_COMPREHENSIVE`, `LABOR_ONLY`)
  - `startDate`, `endDate`: Date
  - `amount`: BigDecimal
  - `numberOfVisits`, `completedVisits`: Integer
  - `coverageDetails`, `exclusions`: String
  - `status`: Enum (`ACTIVE`, `EXPIRED`, `CANCELLED`, `RENEWED`)
  - `previousContractId`: String (references superseded contract)
  - `renewedContractId`: String (references successor contract)

### `service_master_data`
Configurable lookup items for service categories.
- **Indexes**:
  - `{ companyId: 1, type: 1, code: 1 }` (unique compound)
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `type`: Enum (`ISSUE_TYPE`, `RESOLUTION_CODE`, `CHECKLIST_ITEM`)
  - `code`, `name`, `description`: String
  - `active`: Boolean

---

## 4. Engine 2: Order & Delivery Collections

### `products`
Product catalog for retail, laundry items, and water cans.
- **Indexes**:
  - `{ companyId: 1, active: 1 }`
  - `{ companyId: 1, productCategory: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `productName`, `productCategory`: String
  - `description`, `unit`: String
  - `sellingPrice`: BigDecimal
  - `active`: Boolean

### `orders`
Laundry walk-in counter orders and retail item invoices.
- **Indexes**:
  - `{ companyId: 1, orderNumber: 1 }`
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, orderStatus: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `orderNumber`: String (e.g. `ORD-202611-0099`)
  - `orderType`: Enum (`LAUNDRY`, `WATER_BOTTLE`, `RETAIL`)
  - `orderDate`: Date
  - `items`: List of `{ productId, itemName, quantity, unitPrice, notes }`
  - `subtotal`, `discount`, `tax`, `totalAmount`, `paidAmount`: BigDecimal
  - `paymentStatus`: Enum (`UNPAID`, `PARTIAL`, `PAID`)
  - `orderStatus`: Enum (`RECEIVED`, `PROCESSING`, `READY_FOR_PICKUP`, `DELIVERED`, `CANCELLED`)

### `water_subscriptions`
Recurring schedules for water jar delivery.
- **Indexes**:
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, status: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`, `productId`: String
  - `quantity`: Integer
  - `unitPrice`: BigDecimal
  - `frequency`: Enum (`DAILY`, `ALTERNATE_DAYS`, `WEEKLY`)
  - `selectedDays`: Set of Strings
  - `startDate`, `endDate`: Date
  - `status`: Enum (`ACTIVE`, `PAUSED`, `CANCELLED`)
  - `deliveryAddress`: String

### `delivery_orders`
Scheduled daily run stops generated from active subscriptions.
- **Indexes**:
  - `{ companyId: 1, deliveryDate: 1 }`
  - `{ companyId: 1, customerId: 1 }`
  - `{ companyId: 1, status: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `subscriptionId`, `customerId`: String
  - `deliveryDate`: String (YYYY-MM-DD)
  - `quantity`: Integer
  - `unitPrice`, `totalAmount`: BigDecimal
  - `emptyCansCollected`: Integer
  - `status`: Enum (`SCHEDULED`, `OUT_FOR_DELIVERY`, `DELIVERED`, `FAILED`, `CANCELLED`)
  - `assignedUserId`: String

### `can_inventory_ledger`
Empty bottle asset ledger (independent of monetary balance).
- **Indexes**:
  - `{ companyId: 1, customerId: 1, transactionDate: -1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `deliveryOrderId`: String
  - `transactionDate`: Date
  - `transactionType`: Enum (`DELIVERY`, `RETURN`, `ADJUSTMENT`)
  - `cansDelivered`: Integer
  - `cansReturned`: Integer
  - `runningBalance`: Integer

### `order_delivery_business_types`
Configurable business type master supporting 50+ business models under Engine 2 without code modifications.
- **Indexes**:
  - `{ code: 1 }` (unique)
  - `{ active: 1 }`
- **Fields**:
  - `_id`: String
  - `code`: String (`LAUNDRY`, `WATER_DELIVERY`, `MILK_DELIVERY`, `TIFFIN_DELIVERY`, `NEWSPAPER_DELIVERY`, `GROCERY_DELIVERY`, etc.)
  - `displayName`: String
  - `description`: String
  - `defaultFulfillmentMode`: Enum (`DELIVERY`, `CUSTOMER_COLLECTION`, `CUSTOMER_PICKUP`)
  - `supportsReturnableContainers`: Boolean
  - `supportsRecurringSubscription`: Boolean
  - `active`: Boolean

### `order_fulfillments`
Unified fulfillment entity tracking dispatch, walk-in collection, and delivery routes across all business categories.
- **Indexes**:
  - `{ companyId: 1, status: 1, scheduledDate: 1 }`
  - `{ companyId: 1, assignedUserId: 1 }`
  - `{ orderId: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `orderId`, `orderNumber`: String
  - `customerId`: String
  - `businessTypeCode`: String
  - `fulfillmentMode`: Enum (`DELIVERY`, `CUSTOMER_COLLECTION`, `CUSTOMER_PICKUP`)
  - `assignedUserId`: String
  - `scheduledDate`, `completedDate`: Date
  - `status`: Enum (`SCHEDULED`, `OUT_FOR_DELIVERY`, `READY_FOR_PICKUP`, `COMPLETED`, `FAILED`, `CANCELLED`)
  - `deliveryAddress`: String
  - `returnableItemsCollected`: Integer
  - `failureReason`, `notes`: String

### `order_subscriptions`
Generic recurring subscription entity for automated scheduled order generation.
- **Indexes**:
  - `{ companyId: 1, status: 1 }`
  - `{ companyId: 1, businessTypeCode: 1 }`
  - `{ customerId: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `productId`, `productName`: String
  - `businessTypeCode`: String
  - `frequency`: Enum (`DAILY`, `ALTERNATE_DAYS`, `WEEKLY`, `MONTHLY`)
  - `quantity`: BigDecimal
  - `unitPrice`: BigDecimal
  - `deliveryAddress`: String
  - `status`: String (`ACTIVE`, `PAUSED`, `CANCELLED`)
  - `assignedUserId`: String
  - `startDate`, `endDate`: Date

### `returnable_item_ledger`
Universal reusable asset ledger tracking field holdings across containers (water cans, crates, glass milk bottles, tiffin carriers, laundry hampers).
- **Indexes**:
  - `{ companyId: 1, customerId: 1, assetType: 1, transactionDate: -1 }`
  - `{ orderId: 1 }`
  - `{ fulfillmentId: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `assetType`: String (e.g. `20L_WATER_CAN`, `GLASS_MILK_BOTTLE`, `TIFFIN_BOX_3_TIER`, `LAUNDRY_HAMPER`)
  - `orderId`, `fulfillmentId`: String
  - `transactionDate`: Date
  - `transactionType`: Enum (`ISSUED`, `RETURNED`, `ADJUSTMENT`)
  - `quantityIssued`: Integer
  - `quantityReturned`: Integer
  - `runningBalance`: Integer
  - `notes`: String
  - `recordedBy`: String

---

## 5. Financial Ledger Collection

### `customer_ledger`
Unified customer statement recording debits, credits, and running monetary balances.
- **Indexes**:
  - `{ companyId: 1, customerId: 1, entryDate: -1 }`
  - `{ companyId: 1, sourceId: 1 }`
- **Fields**:
  - `_id`: String
  - `companyId`: String
  - `customerId`: String
  - `sourceId`: String (orderId, amcId, visitId, or paymentId)
  - `sourceType`: String (`ORDER`, `AMC_CONTRACT`, `SERVICE_VISIT`, `PAYMENT`, `MANUAL_ADJUSTMENT`)
  - `transactionType`: Enum (`DEBIT`, `CREDIT`)
  - `amount`: BigDecimal
  - `runningBalance`: BigDecimal
  - `entryDate`: Date
  - `paymentMethod`: Enum (`CASH`, `UPI`, `CARD`, `BANK_TRANSFER`, `CHEQUE`)
  - `referenceNumber`, `description`: String
