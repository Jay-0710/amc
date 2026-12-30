package in.amcreminder.model.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PaginationQueryParams {
    private Integer page = 0;
    private Integer size = 10;

    public int getPage() {
        return page != null ? Math.max(page, 0) : 0;
    }

    public int getSize() {
        return size != null ? Math.max(size, 1) : 10;
    }
}
