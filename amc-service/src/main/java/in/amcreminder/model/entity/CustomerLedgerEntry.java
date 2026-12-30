package in.amcreminder.model.entity;

import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.TransactionType;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;

@Document(collection = "customer_ledger")
@CompoundIndexes({
        @CompoundIndex(name = "ledger_company_customer_idx", def = "{'companyId': 1, 'customerId': 1, 'transactionDate': -1}"),
        @CompoundIndex(name = "ledger_company_ref_idx", def = "{'companyId': 1, 'referenceType': 1, 'referenceId': 1}"),
        @CompoundIndex(name = "ledger_company_entry_uidx", def = "{'companyId': 1, 'entryNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerLedgerEntry extends BaseMongoEntity {
    private String companyId;
    private String entryNumber;
    private String customerId;

    private TransactionType transactionType;
    private String referenceType; // AMC_CONTRACT, SERVICE_REQUEST, ORDER, DELIVERY_ORDER, MANUAL
    private String referenceId;
    private String referenceNumber;
    private String description;

    @Builder.Default
    private BigDecimal debitAmount = BigDecimal.ZERO; // Charge to customer

    @Builder.Default
    private BigDecimal creditAmount = BigDecimal.ZERO; // Payment received

    @Builder.Default
    private BigDecimal runningBalance = BigDecimal.ZERO; // Cumulative outstanding

    private PaymentMethod paymentMethod;
    private String paymentReference;
    private Date transactionDate;
}
