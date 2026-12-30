package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerImportResultDto {
    private int totalRows;
    private int successCount;
    private int failedCount;

    @Builder.Default
    private List<ImportErrorDetail> errors = new ArrayList<>();

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class ImportErrorDetail {
        private int rowNumber;
        private String customerName;
        private String phone;
        private String reason;
    }
}
