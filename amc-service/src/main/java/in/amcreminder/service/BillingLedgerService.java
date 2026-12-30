package in.amcreminder.service;

import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.TransactionType;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.CustomerLedgerEntry;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.RecordPaymentRequest;
import in.amcreminder.model.response.CustomerFinancialSummaryDto;
import in.amcreminder.model.response.CustomerLedgerEntryDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.CustomerLedgerDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillingLedgerService {

    private final CustomerLedgerDao ledgerDao;
    private final CustomerDao customerDao;
    private final IAmcRequestContextFacade contextFacade;

    public CustomerLedgerEntryDto recordCharge(String customerId, String referenceType, String referenceId,
                                               String referenceNumber, BigDecimal amount, String description) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(customerId, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found: " + customerId);
        }

        CustomerLedgerEntry latest = ledgerDao.findLatestByCustomer(customerId, companyId);
        BigDecimal currentBalance = latest != null ? latest.getRunningBalance() : BigDecimal.ZERO;
        BigDecimal newBalance = currentBalance.add(amount);

        String entryNumber = ledgerDao.generateEntryNumber(companyId);

        CustomerLedgerEntry entry = CustomerLedgerEntry.builder()
                .companyId(companyId)
                .entryNumber(entryNumber)
                .customerId(customerId)
                .transactionType(TransactionType.CHARGE)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .referenceNumber(referenceNumber)
                .description(description)
                .debitAmount(amount)
                .creditAmount(BigDecimal.ZERO)
                .runningBalance(newBalance)
                .transactionDate(new Date())
                .build();

        entry = ledgerDao.insert(entry, userInfo);
        log.info("Ledger charge recorded for customer {}: +{} debit, new balance={}", customerId, amount, newBalance);
        return mapToDto(entry);
    }

    public CustomerLedgerEntryDto recordPayment(RecordPaymentRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found: " + request.getCustomerId());
        }

        CustomerLedgerEntry latest = ledgerDao.findLatestByCustomer(request.getCustomerId(), companyId);
        BigDecimal currentBalance = latest != null ? latest.getRunningBalance() : BigDecimal.ZERO;
        BigDecimal newBalance = currentBalance.subtract(request.getAmount());

        String entryNumber = ledgerDao.generateEntryNumber(companyId);

        CustomerLedgerEntry entry = CustomerLedgerEntry.builder()
                .companyId(companyId)
                .entryNumber(entryNumber)
                .customerId(request.getCustomerId())
                .transactionType(TransactionType.PAYMENT)
                .referenceType(request.getReferenceType() != null ? request.getReferenceType() : "MANUAL")
                .referenceId(request.getReferenceId())
                .description(request.getDescription() != null ? request.getDescription() : "Payment received via " + request.getPaymentMethod())
                .debitAmount(BigDecimal.ZERO)
                .creditAmount(request.getAmount())
                .runningBalance(newBalance)
                .paymentMethod(request.getPaymentMethod())
                .paymentReference(request.getPaymentReference())
                .transactionDate(new Date())
                .build();

        entry = ledgerDao.insert(entry, userInfo);
        log.info("Ledger payment recorded for customer {}: -{} credit, new balance={}", request.getCustomerId(), request.getAmount(), newBalance);
        return mapToDto(entry);
    }

    public PaginatedResponse<CustomerLedgerEntryDto> getCustomerLedgerHistory(String customerId, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<CustomerLedgerEntry> list = ledgerDao.findHistoryByCustomer(customerId, companyId, page, size);
        long total = ledgerDao.countHistoryByCustomer(customerId, companyId);

        List<CustomerLedgerEntryDto> dtos = list.stream().map(this::mapToDto).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public CustomerFinancialSummaryDto getCustomerFinancialSummary(String customerId) {
        String companyId = contextFacade.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(customerId, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found: " + customerId);
        }

        List<CustomerLedgerEntry> all = ledgerDao.findHistoryByCustomer(customerId, companyId, 0, 1000);
        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        Date lastPayment = null;

        for (CustomerLedgerEntry e : all) {
            totalBilled = totalBilled.add(e.getDebitAmount() != null ? e.getDebitAmount() : BigDecimal.ZERO);
            totalPaid = totalPaid.add(e.getCreditAmount() != null ? e.getCreditAmount() : BigDecimal.ZERO);
            if (e.getTransactionType() == TransactionType.PAYMENT && lastPayment == null) {
                lastPayment = e.getTransactionDate();
            }
        }

        BigDecimal outstanding = totalBilled.subtract(totalPaid);

        return CustomerFinancialSummaryDto.builder()
                .customerId(customerId)
                .customerName(customer.getName())
                .totalBilled(totalBilled)
                .totalPaid(totalPaid)
                .outstandingBalance(outstanding)
                .lastPaymentDate(lastPayment)
                .build();
    }

    private CustomerLedgerEntryDto mapToDto(CustomerLedgerEntry entry) {
        return CustomerLedgerEntryDto.builder()
                .id(entry.get_id())
                .companyId(entry.getCompanyId())
                .entryNumber(entry.getEntryNumber())
                .customerId(entry.getCustomerId())
                .transactionType(entry.getTransactionType())
                .referenceType(entry.getReferenceType())
                .referenceId(entry.getReferenceId())
                .referenceNumber(entry.getReferenceNumber())
                .description(entry.getDescription())
                .debitAmount(entry.getDebitAmount())
                .creditAmount(entry.getCreditAmount())
                .runningBalance(entry.getRunningBalance())
                .paymentMethod(entry.getPaymentMethod())
                .paymentReference(entry.getPaymentReference())
                .transactionDate(entry.getTransactionDate())
                .build();
    }
}
