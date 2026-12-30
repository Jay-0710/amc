# LocalBiz SaaS Platform — Business Admin User Guide

## 1. Overview

The **Business Admin** (`ADMIN`) is the owner or manager of a registered business. Admins have unrestricted access within their tenant scope (`companyId`), including employee management, customer management, operational workflows, and financial statements.

---

## 2. Managing Staff & Field Technicians

Navigate to `/app/employees`:
- **Add Employee**:
  - Enter name, email, phone, and initial temporary password.
  - Check the required operational permissions (e.g. `SERVICE_REQUEST_VIEW`, `DELIVERY_EXECUTE`).
- **Manage Permissions**:
  - Click the **Shield** icon on any employee row to grant or revoke specific features.
- **Deactivate / Activate**:
  - Click the **Power** icon to suspend an employee's access when they leave the organization.

---

## 3. Customer Directory & Statements

Navigate to `/app/customers`:
- Create new customer records with contact numbers, addresses, and installation notes.
- Click the **Credit Card** icon on any customer row to jump directly to their real-time **Financial Statement / Ledger** (`/app/billing?customerId=...`).

---

## 4. Service & AMC Engine Operations

*(Available when `SERVICE_AMC` is enabled)*

1. **Equipment Inventory (`/app/equipment`)**:
   - Register customer appliances: Category (AC, RO, CCTV, etc.), Brand, Model, Serial Number, Location, Warranty Date.
2. **Service Requests & Visits (`/app/service-requests`)**:
   - Log breakdown issues or routine maintenance tickets.
   - Assign tickets to field technicians.
   - Update lifecycle statuses (`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`).
   - Log service visits: enter technician notes, parts replaced, labor charges, and spare parts costs.
3. **Annual Maintenance Contracts (`/app/amc-contracts`)**:
   - Issue new comprehensive or non-comprehensive AMC agreements.
   - Track scheduled vs completed visits.
   - Perform **Non-destructive Renewals** with automated contract chain linking.
4. **Service Master Data (`/app/service-master`)**:
   - Configure company-wide catalogs for Issue Types, Resolution Codes, and Service Checklists.

---

## 5. Order & Delivery Engine Operations

*(Available when `ORDER_DELIVERY` is enabled)*

1. **Product Catalog (`/app/products`)**:
   - Configure sellable items, laundry garment categories, water cans, and spare parts.
2. **Laundry & Walk-In Orders (`/app/orders`)**:
   - Process counter orders with multi-item line breakdown, discounts, and taxes.
   - Track processing and pickup statuses (`RECEIVED` -> `PROCESSING` -> `READY_FOR_PICKUP` -> `DELIVERED`).
3. **Water Delivery Subscriptions (`/app/water/subscriptions`)**:
   - Set up recurring delivery rules (Daily, Alternate Days, Weekly).
   - Pause or resume customer schedules on demand.
4. **Daily Delivery Runs (`/app/water/deliveries`)**:
   - View automated morning delivery dispatch schedules.
   - Confirm deliveries, mark failures, and record collected empty cans.
5. **Can Container Ledger (`/app/water/can-ledger`)**:
   - Audit circulating 20L jars held by each customer.

---

## 6. Financial Ledger & Payments

Navigate to `/app/billing`:
- View complete customer transaction history: invoices, AMC charges, service fees, and cash/UPI receipts.
- Record payments: click **Record Payment** to enter amount, payment method (UPI, Cash, Card, Bank Transfer), reference code, and auto-settle balances.
