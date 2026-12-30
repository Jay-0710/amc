# LocalBiz SaaS Platform — Employee & Technician User Guide

## 1. Overview

The **Employee** role (`EMPLOYEE`) is assigned to staff members, office operators, and field service technicians. Employees are strictly isolated to their assigned business (`companyId`). Their access to pages and capabilities is governed by individual permission flags configured by their Business Admin.

---

## 2. Technician Workflow: Service & AMC Requests

1. **Viewing Assigned Tasks**:
   - Navigate to `/app/service-requests`.
   - Filter by status `ASSIGNED` or `IN_PROGRESS`.
2. **Reviewing Appliance Details**:
   - Check equipment brand, model, serial number, and customer notes for the reported issue.
3. **Updating Status On-Site**:
   - Click the checkmark icon to update ticket status to `IN_PROGRESS` upon arrival.
4. **Recording Visit Completion**:
   - Click the clock icon on the service request to open **Log Service Visit**.
   - Input date/time, visit type (`ROUTINE`, `BREAKDOWN`, or `AMC_SERVICE`).
   - List parts replaced (e.g. `Run Capacitor 35uF`).
   - Enter labor and parts charges.
   - Enter closing remarks and resolution code.
   - If the equipment is under an active AMC contract, saving the visit automatically increments the AMC completed visits counter.

---

## 3. Delivery Agent Workflow: Water Deliveries

1. **Morning Delivery Schedule**:
   - Navigate to `/app/water/deliveries`.
   - The system displays all active drops scheduled for today.
2. **Executing Drops**:
   - Deliver water cans to customer doorstep.
   - Click **Mark Delivered** to confirm drop.
3. **Collecting Empty Bottles**:
   - Click the **Return Cans** icon on the delivery row.
   - Enter the count of empty jars collected.
   - The system immediately credits the customer's jar ledger and updates total bottles outstanding.
