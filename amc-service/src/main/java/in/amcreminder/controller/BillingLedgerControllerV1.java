package in.amcreminder.controller;

import in.amcreminder.model.request.RecordPaymentRequest;
import in.amcreminder.model.response.CustomerFinancialSummaryDto;
import in.amcreminder.model.response.CustomerLedgerEntryDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.BillingLedgerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/billing", "/v1/ledger"})
@RequiredArgsConstructor
public class BillingLedgerControllerV1 {

    private final BillingLedgerService billingLedgerService;

    @PostMapping("/payment")
    public ResponseEntity<CustomerLedgerEntryDto> recordPayment(@Valid @RequestBody RecordPaymentRequest request) {
        CustomerLedgerEntryDto dto = billingLedgerService.recordPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CustomerFinancialSummaryDto> getCustomerFinancialSummary(@PathVariable String customerId) {
        return ResponseEntity.ok(billingLedgerService.getCustomerFinancialSummary(customerId));
    }

    @GetMapping("/customer/{customerId}/history")
    public ResponseEntity<PaginatedResponse<CustomerLedgerEntryDto>> getCustomerLedgerHistory(
            @PathVariable String customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(billingLedgerService.getCustomerLedgerHistory(customerId, page, size));
    }
}
