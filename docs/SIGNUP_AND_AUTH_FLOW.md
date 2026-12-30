# LocalBiz SaaS Platform — Signup & Authentication Flow

## 1. Business Registration Lifecycle

When a new business owner registers on the platform:
1. **Frontend Request**: Owner submits `businessName`, `businessType`, `ownerName`, `email`, `password`, `phone`, and location to `POST /v1/auth/register`.
2. **Account Policy Validation**:
   - Checks if email is already registered in the `User` collection.
   - Enforces password strength (minimum 6 characters).
3. **Company Creation**:
   - Generates a unique `companyId` (e.g. `COMP-xxxx`).
   - Sets tenant state to `ACTIVE`.
   - Initializes `enabledModules` with `SERVICE_AMC` (and `ORDER_DELIVERY` if `MULTI_CATEGORY`).
   - Assigns standard initial subscription plan.
4. **Admin User Creation**:
   - Enforces role `ADMIN`.
   - Hashes password using Spring Security's `BCryptPasswordEncoder`.
   - Associates user with the newly minted `companyId`.
5. **Auto-Login / Session Initialization**:
   - User receives `AuthResponse` containing serialized `UserDto` and `CompanyDto`.

---

## 2. Authentication & Session Management

### 2.1 HttpOnly Session Cookies
- The backend utilizes Spring Security's stateful session management backed by `JSESSIONID` cookies.
- Cookies are marked `HttpOnly` and configured with `SameSite=Lax`.
- All frontend Axios queries configure `withCredentials: true`.
- Cross-Origin Resource Sharing (CORS) is enabled with explicit allowed origins (`http://localhost:3000`, `http://localhost:5173`, etc.).

### 2.2 Security Filter Execution Sequence
1. `CorsRequestFilter`: Adds `Access-Control-Allow-Origin`, `Access-Control-Allow-Credentials: true`, and handles preflight `OPTIONS` requests.
2. `AmcRequestContextFilter`:
   - Inspects `SecurityContextHolder.getContext().getAuthentication()`.
   - For regular users (`ADMIN`, `EMPLOYEE`), loads `User` and `Company` records, sets `CompanyContext.setCompanyId(user.getCompanyId())`.
   - For `SUPER_ADMIN`, sets `CompanyContext.setCompanyId(null)`, granting platform-wide administrative scope.
3. Spring Security `filterChain`:
   - `/v1/auth/register`, `/v1/auth/login`, `/v1/auth/status` -> `permitAll()`
   - `/v1/super-admin/**` -> `hasRole('SUPER_ADMIN')`
   - All other `/v1/**` endpoints -> `authenticated()`

---

## 3. Super Admin Bootstrapping & Provisioning

- **Security Restriction**: Public registration NEVER allows provisioning of `SUPER_ADMIN`.
- **System Seeding**: `SuperAdminBootstrap.java` runs on application startup:
  - Checks if a user with role `SUPER_ADMIN` exists in the `User` collection.
  - If absent, provisions root platform administrator:
    - Email: `superadmin@localbiz.io`
    - Initial Password: `SuperAdmin123!`
    - Role: `SUPER_ADMIN`
    - `companyId`: `null`
  - Automatically seeds default platform tiers: `SERVICE_PRO`, `ORDER_DELIVERY_PRO`, and `LOCALBIZ_ALL_IN_ONE`.
