# LocalBiz SaaS Platform — Local Setup & Developer Guide

## 1. Prerequisites

Ensure the following tools are installed:
- **Java Development Kit (JDK)**: Version 17, 21, or 25.
- **Apache Maven**: Version 3.8+ (verify with `mvn -version`).
- **Node.js**: Version 18+ (verify with `node -v` and `npm -v`).
- **MongoDB**: Version 6.0+ running locally on port `27017` (or Docker).

---

## 2. Starting MongoDB (Local or Docker)

Using Docker:
```bash
docker run -d -p 27017:27017 --name localbiz-mongo mongo:7.0
```

Using Native MongoDB Service on Windows:
```powershell
net start MongoDB
```

---

## 3. Building & Starting the Backend

From the project root (`c:\AMC\amc-reminder`):

1. **Install shared libraries and build project**:
```powershell
mvn clean install -DskipTests
```

2. **Run the automated test suite**:
```powershell
mvn test
```

3. **Start the Spring Boot Application**:
```powershell
cd amc-service
mvn spring-boot:run
```
The backend starts on `http://localhost:8080`.
On boot, `SuperAdminBootstrap` automatically creates:
- Super Admin: `superadmin@localbiz.io` / `SuperAdmin123!`
- Plans: `SERVICE_PRO`, `ORDER_DELIVERY_PRO`, `LOCALBIZ_ALL_IN_ONE`

---

## 4. Starting the React Frontend

Open a new terminal session in `c:\AMC\amc-reminder\frontend`:

1. **Install dependencies**:
```powershell
npm install
```

2. **Start the development server**:
```powershell
npm run dev
```
The React SPA opens at `http://localhost:3000`.

3. **Build for production**:
```powershell
npm run build
```
Compiled production assets are output to `frontend/dist/`.

---

## 5. Ready-to-Test Accounts

| Role | Username | Password | Purpose |
|---|---|---|---|
| **Super Admin** | `superadmin@localbiz.io` | `SuperAdmin123!` | Platform dashboard, manage all businesses, toggle modules, manage plans |
| **New Business Admin** | *(Create via Register)* | *(Your choice)* | Full business management, equipment, AMC, orders, deliveries, staff |
| **Technician / Staff** | *(Create via Employees)* | *(Your choice)* | Task execution, log visits, confirm deliveries |
