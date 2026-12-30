package in.amcreminder.model.entity;

import in.amcreminder.enums.VisitStatus;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "service_visit")
@CompoundIndexes({
        @CompoundIndex(name = "visit_company_sr_idx", def = "{'companyId': 1, 'serviceRequestId': 1}"),
        @CompoundIndex(name = "visit_company_employee_idx", def = "{'companyId': 1, 'employeeUserId': 1, 'visitDate': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceVisit extends BaseMongoEntity {
    private String companyId;
    private String serviceRequestId;
    private String employeeUserId;
    private String employeeName;

    @Builder.Default
    private int visitNumber = 1;

    private Date visitDate;
    private String diagnosis;
    private String workDescription;
    private String actionTaken;

    @Builder.Default
    private List<String> partsUsed = new ArrayList<>();

    @Builder.Default
    private BigDecimal serviceCharge = BigDecimal.ZERO;

    private Date nextServiceDueDate;
    private String customerRemarks;
    private String internalRemarks;

    @Builder.Default
    private VisitStatus visitStatus = VisitStatus.COMPLETED;
}
