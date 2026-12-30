// ============================================================================
// MongoDB Index Optimization Script for AMC Reminder SaaS Backend
// ============================================================================

const dbName = "amc_reminder";
const targetDb = db.getSiblingDB(dbName);

print("Creating indexes for database: " + dbName);

// ----------------------------------------------------------------------------
// 1. COMPANY COLLECTION
// ----------------------------------------------------------------------------
targetDb.company.createIndex({ "email": 1 }, { unique: true });
targetDb.company.createIndex({ "phone": 1 });
targetDb.company.createIndex({ "businessType": 1, "active": 1 });
print("Indexed company collection");

// ----------------------------------------------------------------------------
// 2. USER COLLECTION
// ----------------------------------------------------------------------------
targetDb.user.createIndex({ "email": 1 }, { unique: true });
targetDb.user.createIndex({ "companyId": 1, "role": 1, "profileState": 1 });
targetDb.user.createIndex({ "companyId": 1, "active": 1 });
print("Indexed user collection");

// ----------------------------------------------------------------------------
// 3. CUSTOMER COLLECTION
// ----------------------------------------------------------------------------
targetDb.customer.createIndex({ "companyId": 1, "phone": 1 });
targetDb.customer.createIndex({ "companyId": 1, "name": 1 });
targetDb.customer.createIndex({ "companyId": 1, "customerCode": 1 }, { unique: true });
targetDb.customer.createIndex({ "companyId": 1, "status": 1 });
print("Indexed customer collection");

// ----------------------------------------------------------------------------
// 4. EQUIPMENT COLLECTION
// ----------------------------------------------------------------------------
targetDb.equipment.createIndex({ "companyId": 1, "customerId": 1 });
targetDb.equipment.createIndex({ "companyId": 1, "serialNumber": 1 });
targetDb.equipment.createIndex({ "companyId": 1, "category": 1, "status": 1 });
print("Indexed equipment collection");

// ----------------------------------------------------------------------------
// 5. AMC CONTRACT COLLECTION
// ----------------------------------------------------------------------------
targetDb.amc_contract.createIndex({ "companyId": 1, "status": 1, "endDate": 1 });
targetDb.amc_contract.createIndex({ "companyId": 1, "customerId": 1 });
targetDb.amc_contract.createIndex({ "companyId": 1, "equipmentId": 1 });
targetDb.amc_contract.createIndex({ "companyId": 1, "amcNumber": 1 }, { unique: true });
targetDb.amc_contract.createIndex({ "companyId": 1, "renewalStatus": 1 });
targetDb.amc_contract.createIndex({ "previousContractId": 1 }, { sparse: true });
targetDb.amc_contract.createIndex({ "renewedContractId": 1 }, { sparse: true });
print("Indexed amc_contract collection");

// ----------------------------------------------------------------------------
// 6. REMINDER CONFIG COLLECTION
// ----------------------------------------------------------------------------
targetDb.reminder_config.createIndex({ "companyId": 1 }, { unique: true });
print("Indexed reminder_config collection");

// ----------------------------------------------------------------------------
// 7. REMINDER JOB COLLECTION
// ----------------------------------------------------------------------------
targetDb.reminder_job.createIndex({ "status": 1, "scheduledAt": 1 });
targetDb.reminder_job.createIndex({ "companyId": 1, "amcContractId": 1, "offsetDays": 1 }, { unique: true });
targetDb.reminder_job.createIndex({ "companyId": 1, "status": 1 });
targetDb.reminder_job.createIndex({ "status": 1, "lockedUntil": 1 });
print("Indexed reminder_job collection");

// ----------------------------------------------------------------------------
// 8. NOTIFICATION LOG COLLECTION
// ----------------------------------------------------------------------------
targetDb.notification_log.createIndex({ "companyId": 1, "reminderJobId": 1 });
targetDb.notification_log.createIndex({ "companyId": 1, "customerId": 1 });
targetDb.notification_log.createIndex({ "providerMessageId": 1 }, { sparse: true });
targetDb.notification_log.createIndex({ "companyId": 1, "status": 1, "sentAt": -1 });
print("Indexed notification_log collection");

// ----------------------------------------------------------------------------
// 9. FOLLOW UP COLLECTION
// ----------------------------------------------------------------------------
targetDb.follow_up.createIndex({ "companyId": 1, "status": 1, "nextFollowUpAt": 1 });
targetDb.follow_up.createIndex({ "companyId": 1, "amcContractId": 1 });
targetDb.follow_up.createIndex({ "companyId": 1, "customerId": 1 });
print("Indexed follow_up collection");

// ----------------------------------------------------------------------------
// 10. SEQUENCES ID COLLECTION
// ----------------------------------------------------------------------------
targetDb.sequences_id.createIndex({ "_id": 1 });
print("Indexed sequences_id collection");

print("All AMC Reminder indexes applied successfully!");
