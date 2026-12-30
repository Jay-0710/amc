package in.amcreminder.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCanBalanceDto {
    private String customerId;
    private String customerName;
    private int currentHolding;
    private Date lastTransactionDate;
}
