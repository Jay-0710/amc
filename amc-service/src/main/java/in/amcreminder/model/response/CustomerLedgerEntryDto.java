package in.amcreminder.model.response;

import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLedgerEntryDto {
    private String id;
    private String companyId;
    private String entryNumber;
    private String customerId;
    private TransactionType transactionType;
    private String referenceType;
    private String referenceId;
    private String referenceNumber;
    private String description;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private BigDecimal runningBalance;
    private PaymentMethod paymentMethod;
    private String paymentReference;
    private Date transactionDate;
}
