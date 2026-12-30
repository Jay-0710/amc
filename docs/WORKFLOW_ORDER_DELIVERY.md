# LocalBiz SaaS Platform — Workflow Specification: Order & Delivery Engine

## 1. Walk-In Laundry & Counter Retail Workflow

```
+-----------------------------------------------------------------------------------+
| 1. COUNTER INTAKE                                                                 |
|    - Customer brings laundry garments to shop                                      |
|    - Operator selects customer and adds items from Product Catalog                |
|    - System calculates Item Total, applies Discounts, and computes Net Amount     |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 2. ORDER CREATION & FINANCIAL POSTING                                             |
|    - Order created with unique `orderNumber` (e.g. ORD-202611-0001)               |
|    - Status: `RECEIVED`                                                           |
|    - Total order amount posted as DEBIT to customer financial ledger              |
|    - Any immediate upfront advance posted as CREDIT to customer financial ledger  |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 3. PROCESSING & READY NOTIFICATION                                                |
|    - Laundry washed, dry cleaned, steam pressed                                   |
|    - Operator transitions status: `PROCESSING` -> `READY_FOR_PICKUP`              |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 4. PICKUP / DELIVERY & SETTLEMENT                                                 |
|    - Customer picks up garments                                                   |
|    - Final balance payment recorded; status moves to `DELIVERED`                  |
+-----------------------------------------------------------------------------------+
```

---

## 2. Recurring Water Delivery & Empty-Can Container Accounting

```
+-----------------------------------------------------------------------------------+
| 1. WATER SUBSCRIPTION SETUP                                                       |
|    - Customer signs up for water delivery                                         |
|    - Parameters: Bottles per drop (e.g. 2 cans), Unit price, Frequency (Daily...) |
|    - Initial bottle security deposit recorded in ledger                           |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 2. AUTOMATED DAILY DELIVERY SCHEDULING                                            |
|    - Scheduled job runs every morning at 00:05 AM (`DeliveryJobScheduler`)        |
|    - Checks active subscriptions matching day criteria                            |
|    - Inserts `DeliveryOrder` records for all matching stops with status `SCHEDULED`|
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 3. ROUTE DISPATCH & DROP CONFIRMATION                                             |
|    - Delivery boy delivers full 20L jars to customer doorstep                     |
|    - Marks status `DELIVERED`                                                     |
|    - System logs delivered cans into `CanInventoryLedger` (+N cans holding)       |
|    - Delivery price debited to customer financial ledger                          |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| 4. EMPTY CAN COLLECTION (CONTAINER ACCOUNTING)                                    |
|    - Delivery boy collects empty bottles from previous drops                      |
|    - Records `emptyCansCollected` via UI or API                                   |
|    - System logs return transaction into `CanInventoryLedger` (-M cans holding)   |
|    - Running bottle balance updated: `balance = prev_balance + delivered - return`|
|    - Completely decoupled from monetary rupee balance!                            |
+-----------------------------------------------------------------------------------+
```
