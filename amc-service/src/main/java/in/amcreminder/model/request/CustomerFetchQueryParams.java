package in.amcreminder.model.request;

import in.amcreminder.enums.CustomerStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CustomerFetchQueryParams extends PaginationQueryParams {
    private String search;
    private CustomerStatus status;
}
