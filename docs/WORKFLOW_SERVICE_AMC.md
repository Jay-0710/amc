# LocalBiz SaaS Platform — Workflow Specification: Service & AMC Engine

## 1. End-to-End Service & AMC Lifecycle

```
+-----------------------------------------------------------------------------------+
| 1. CUSTOMER & APPLIANCE INTAKE                                                    |
|    - Register Customer record in Customer collection                              |
|    - Register Equipment record linked to customer (Brand, Serial No, Warranty)    |
+-----------------------------------------+-----------------------------------------+
                                          |
                      +-------------------+-------------------+
                      |                                       |
                      v                                       v
+-------------------------------------+   +-------------------------------------+
| 2A. AMC CONTRACT ISSUANCE           |   | 2B. BREAKDOWN SERVICE TICKET        |
| - Comprehensive or Non-Compr.       |   | - Issue reported by customer        |
| - Total scheduled visits (e.g. 4)   |   | - Ticket generated (e.g. SR-001)    |
| - Upfront fee posted to Fin. Ledger |   | - Priority set (LOW..URGENT)        |
+------------------+------------------+   +-------------------+-----------------+
                   |                                          |
                   |      +-----------------------------------+
                   |      |
                   v      v
+-----------------------------------------------------------------------------------+
| 3. TECHNICIAN DISPATCH & STATUS PROGRESSION                                       |
|    - Admin assigns ticket to field employee (`assignedUserId`)                    |
|    - Status moves from `OPEN` -> `ASSIGNED` -> `IN_PROGRESS`                      |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 4. VISIT EXECUTION & REPORT LOGGING                                               |
|    - Technician completes work on site                                            |
|    - ServiceVisit document logged with parts used, labor cost, notes              |
|    - ServiceRequest status updated to `RESOLVED`                                  |
|    - If linked to active AMC contract: `completedVisits` incremented              |
|    - Visit invoice charges posted to customer financial ledger                    |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 5. NON-DESTRUCTIVE AMC RENEWAL CHAIN                                              |
|    - Prior contract reaches expiration or visit quota exhaustion                  |
|    - Admin triggers Renewal action                                                |
|    - Original contract marked `RENEWED` with `renewedContractId` pointer          |
|    - New contract created with `previousContractId` pointer and fresh visits      |
|    - Full audit lineage preserved permanently                                     |
+-----------------------------------------------------------------------------------+
```

---

## 2. Key Data Integrity Rules

1. **Strict Customer and Equipment Scoping**:
   - Equipment cannot exist without a valid customer in the same tenant.
   - A service request cannot reference an equipment belonging to another customer or another tenant.
2. **Automated Visit Quota Accounting**:
   - Each logged `AMC_SERVICE` visit associated with an AMC increments `completedVisits`.
   - Remaining visits are computed dynamically: `remainingVisits = max(0, numberOfVisits - completedVisits)`.
3. **Audit Immutability**:
   - Never delete old AMC contracts upon renewal. Always link via `previousContractId` / `renewedContractId`.
