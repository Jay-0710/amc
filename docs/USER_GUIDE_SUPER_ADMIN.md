# LocalBiz SaaS Platform — Super Admin User Guide

## 1. Overview

The **Super Admin** role (`SUPER_ADMIN`) represents platform administrators who govern the SaaS infrastructure across all business tenants. Super Admin users do not belong to any individual tenant (`companyId = null`) and possess unrestricted cross-tenant governance powers.

---

## 2. Platform Dashboard

Navigate to `/super-admin`:
- **Total Businesses**: Real-time count of registered tenants.
- **Active Tenants**: Tenants in good standing whose users can log in and perform operations.
- **Suspended Tenants**: Tenants whose access is blocked due to non-payment or violations.
- **Platform MRR**: Aggregate monthly recurring revenue across all active subscriptions.
- **Plan Distribution**: Breakdown of businesses grouped by their active tier.

---

## 3. Managing Businesses (Tenants)

Navigate to `/super-admin/tenants`:

### 3.1 Activating / Suspending a Business
- Click the **Power** icon button on any tenant row.
- Suspending a tenant immediately blocks authentication for all users (Admin and Employees) under that business. Attempted logins receive `401 Unauthorized`.
- Reactivating restores immediate operational access.

### 3.2 Modifying Module Entitlements
- Click the **Sliders** icon button on a tenant row.
- Toggle:
  - `Service & AMC Engine`: Grants equipment tracking, breakdown requests, visits, AMC contracts, and service master data.
  - `Order & Delivery Engine`: Grants product catalog, laundry counter orders, water subscriptions, daily deliveries, and container ledgers.
- Disabling an engine hides navigation items on the tenant's workspace and denies access to corresponding endpoints.

### 3.3 Upgrading or Changing Subscription Plans
- Click the **Layers** icon button on a tenant row.
- Select the new tier (e.g. `LOCALBIZ_ALL_IN_ONE`).
- Click **Assign Plan** to update tenant quotas and platform billing tracking.

---

## 4. Subscription Plan Catalog

Navigate to `/super-admin/plans`:
- View all platform plans with pricing, quotas (Max Users, Max Customers), and supported engines.
- Click **Create Plan** to introduce new pricing tiers or promotional packages.
