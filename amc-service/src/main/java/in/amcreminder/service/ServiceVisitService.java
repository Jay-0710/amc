package in.amcreminder.service;

import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.ServiceRequest;
import in.amcreminder.model.entity.ServiceVisit;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateServiceVisitRequest;
import in.amcreminder.model.response.ServiceVisitDto;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.repository.ServiceVisitDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceVisitService {

    private final ServiceVisitDao serviceVisitDao;
    private final ServiceRequestDao serviceRequestDao;
    private final UserDao userDao;
    private final IAmcRequestContextFacade contextFacade;

    public ServiceVisitDto createVisit(CreateServiceVisitRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(request.getServiceRequestId(), companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found in your company: " + request.getServiceRequestId());
        }

        String employeeId = request.getEmployeeUserId();
        String employeeName = null;
        if (StringUtils.isBlank(employeeId)) {
            employeeId = currentUser.get_id();
            employeeName = currentUser.getFullName();
        } else {
            User tech = userDao.findEmployeeByIdForCompany(employeeId, companyId);
            if (tech != null) {
                employeeName = tech.getFullName();
            } else {
                employeeName = "Staff";
            }
        }

        long existingCount = serviceVisitDao.countVisitsForRequest(sr.get_id(), companyId);
        int visitNumber = (int) (existingCount + 1);

        ServiceVisit visit = ServiceVisit.builder()
                .companyId(companyId)
                .serviceRequestId(sr.get_id())
                .employeeUserId(employeeId)
                .employeeName(employeeName)
                .visitNumber(visitNumber)
                .visitDate(request.getVisitDate() != null ? request.getVisitDate() : new Date())
                .diagnosis(request.getDiagnosis())
                .workDescription(request.getWorkDescription())
                .actionTaken(request.getActionTaken())
                .partsUsed(request.getPartsUsed())
                .serviceCharge(request.getServiceCharge() != null ? request.getServiceCharge() : BigDecimal.ZERO)
                .nextServiceDueDate(request.getNextServiceDueDate())
                .customerRemarks(request.getCustomerRemarks())
                .internalRemarks(request.getInternalRemarks())
                .visitStatus(request.getVisitStatus())
                .build();

        visit = serviceVisitDao.insert(visit, userInfo);

        // Update SR visit count and accumulate actual cost if provided
        sr.setVisitCount(visitNumber);
        if (request.getServiceCharge() != null && request.getServiceCharge().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal currentActual = sr.getActualCost() != null ? sr.getActualCost() : BigDecimal.ZERO;
            sr.setActualCost(currentActual.add(request.getServiceCharge()));
        }
        serviceRequestDao.update(sr, userInfo);

        log.info("Service visit created: visitId={}, srId={}, visitNum={}", visit.get_id(), sr.get_id(), visitNumber);
        return mapToDto(visit);
    }

    public List<ServiceVisitDto> listVisitsForRequest(String serviceRequestId) {
        String companyId = contextFacade.getCompanyId();
        return serviceVisitDao.findByServiceRequestId(serviceRequestId, companyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ServiceVisitDto> listVisitsByEmployee(String employeeUserId) {
        String companyId = contextFacade.getCompanyId();
        return serviceVisitDao.findByEmployee(employeeUserId, companyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ServiceVisitDto mapToDto(ServiceVisit visit) {
        return ServiceVisitDto.builder()
                .id(visit.get_id())
                .companyId(visit.getCompanyId())
                .serviceRequestId(visit.getServiceRequestId())
                .employeeUserId(visit.getEmployeeUserId())
                .employeeName(visit.getEmployeeName())
                .visitNumber(visit.getVisitNumber())
                .visitDate(visit.getVisitDate())
                .diagnosis(visit.getDiagnosis())
                .workDescription(visit.getWorkDescription())
                .actionTaken(visit.getActionTaken())
                .partsUsed(visit.getPartsUsed())
                .serviceCharge(visit.getServiceCharge())
                .nextServiceDueDate(visit.getNextServiceDueDate())
                .customerRemarks(visit.getCustomerRemarks())
                .internalRemarks(visit.getInternalRemarks())
                .visitStatus(visit.getVisitStatus())
                .createdAt(visit.getCreatedAt())
                .build();
    }
}
