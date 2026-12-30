package in.amcreminder.service;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.ServiceRequestStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.ServiceRequest;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.AssignServiceRequest;
import in.amcreminder.model.request.CompleteServiceRequest;
import in.amcreminder.model.request.CreateServiceRequest;
import in.amcreminder.model.request.UpdateServiceRequest;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.ServiceRequestDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceRequestService {

    private final ServiceRequestDao serviceRequestDao;
    private final CustomerDao customerDao;
    private final EquipmentDao equipmentDao;
    private final UserDao userDao;
    private final AmcContractDao amcContractDao;
    private final IAmcRequestContextFacade contextFacade;

    public ServiceRequestDto createServiceRequest(CreateServiceRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        // 1. Validate Customer
        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Referenced customer does not exist in your company: " + request.getCustomerId());
        }

        // 2. Validate Equipment
        Equipment equipment = equipmentDao.findByIdForCompany(request.getEquipmentId(), companyId);
        if (equipment == null) {
            throw AmcException.notFound("Referenced equipment does not exist in your company: " + request.getEquipmentId());
        }
        if (!equipment.getCustomerId().equals(customer.get_id())) {
            throw AmcException.badRequest("Equipment does not belong to the specified customer");
        }

        // 3. Optional Technician Validation
        String assignedUserName = null;
        ServiceRequestStatus initialStatus = ServiceRequestStatus.OPEN;
        if (StringUtils.isNotBlank(request.getAssignedUserId())) {
            User technician = userDao.findEmployeeByIdForCompany(request.getAssignedUserId(), companyId);
            if (technician == null) {
                throw AmcException.notFound("Referenced employee/technician does not exist in your company: " + request.getAssignedUserId());
            }
            assignedUserName = technician.getFullName();
            initialStatus = ServiceRequestStatus.ASSIGNED;
        }

        // 4. Generate SR Number
        String srNumber = serviceRequestDao.generateServiceRequestNumber(companyId);

        ServiceRequest sr = ServiceRequest.builder()
                .companyId(companyId)
                .serviceRequestNumber(srNumber)
                .customerId(request.getCustomerId())
                .equipmentId(request.getEquipmentId())
                .serviceType(request.getServiceType())
                .issueDescription(request.getIssueDescription())
                .servicePriority(request.getServicePriority())
                .requestedDate(new Date())
                .preferredVisitDate(request.getPreferredVisitDate())
                .assignedUserId(request.getAssignedUserId())
                .assignedUserName(assignedUserName)
                .serviceStatus(initialStatus)
                .estimatedCost(request.getEstimatedCost() != null ? request.getEstimatedCost() : BigDecimal.ZERO)
                .actualCost(BigDecimal.ZERO)
                .amcContractId(request.getAmcContractId())
                .customerNotes(request.getCustomerNotes())
                .internalNotes(request.getInternalNotes())
                .build();

        sr = serviceRequestDao.insert(sr, userInfo);
        log.info("Service request created: id={}, srNumber={}, companyId={}", sr.get_id(), sr.getServiceRequestNumber(), companyId);
        return mapToDto(sr, customer, equipment);
    }

    public ServiceRequestDto assignTechnician(String id, AssignServiceRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }

        if (sr.getServiceStatus() == ServiceRequestStatus.COMPLETED || sr.getServiceStatus() == ServiceRequestStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot assign technician to a " + sr.getServiceStatus() + " request");
        }

        User technician = userDao.findEmployeeByIdForCompany(request.getAssignedUserId(), companyId);
        if (technician == null) {
            throw AmcException.notFound("Employee/technician not found in your company: " + request.getAssignedUserId());
        }

        sr.setAssignedUserId(technician.get_id());
        sr.setAssignedUserName(technician.getFullName());
        if (sr.getServiceStatus() == ServiceRequestStatus.OPEN) {
            sr.setServiceStatus(ServiceRequestStatus.ASSIGNED);
        }

        sr = serviceRequestDao.update(sr, UserInfoFactory.create(currentUser));
        log.info("Service request assigned: id={}, technician={}", id, technician.getFullName());
        return mapToDto(sr);
    }

    public ServiceRequestDto updateStatus(String id, ServiceRequestStatus status) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }

        if (sr.getServiceStatus() == ServiceRequestStatus.COMPLETED || sr.getServiceStatus() == ServiceRequestStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot change status of an already " + sr.getServiceStatus() + " request");
        }

        sr.setServiceStatus(status);
        if (status == ServiceRequestStatus.COMPLETED) {
            sr.setCompletedAt(new Date());
        }

        sr = serviceRequestDao.update(sr, UserInfoFactory.create(currentUser));
        return mapToDto(sr);
    }

    public ServiceRequestDto completeServiceRequest(String id, CompleteServiceRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }

        if (sr.getServiceStatus() == ServiceRequestStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot complete a cancelled service request");
        }

        sr.setServiceStatus(ServiceRequestStatus.COMPLETED);
        sr.setCompletedAt(new Date());
        if (request != null) {
            if (request.getResolutionNotes() != null) sr.setResolutionNotes(request.getResolutionNotes());
            if (request.getActualCost() != null) sr.setActualCost(request.getActualCost());
        }

        sr = serviceRequestDao.update(sr, UserInfoFactory.create(currentUser));

        // If service is linked to an AMC, increment completed visits on AMC contract
        if (StringUtils.isNotBlank(sr.getAmcContractId())) {
            AmcContract amc = amcContractDao.findByIdForCompany(sr.getAmcContractId(), companyId);
            if (amc != null) {
                amc.setCompletedVisits(amc.getCompletedVisits() + 1);
                amc.setRemainingVisits(Math.max(0, amc.getNumberOfVisits() - amc.getCompletedVisits()));
                amcContractDao.update(amc, UserInfoFactory.create(currentUser));
                log.info("Incremented AMC completed visits for amcId={}, newCompleted={}", amc.get_id(), amc.getCompletedVisits());
            }
        }

        return mapToDto(sr);
    }

    public ServiceRequestDto getServiceRequestById(String id) {
        String companyId = contextFacade.getCompanyId();
        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }
        return mapToDto(sr);
    }

    public PaginatedResponse<ServiceRequestDto> searchServiceRequests(ServiceRequestStatus status, String customerId,
                                                                      String equipmentId, String assignedUserId,
                                                                      String search, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<ServiceRequest> list = serviceRequestDao.searchServiceRequests(companyId, status, customerId, equipmentId, assignedUserId, search, page, size);
        long total = serviceRequestDao.countServiceRequests(companyId, status, customerId, equipmentId, assignedUserId, search);

        List<ServiceRequestDto> dtos = list.stream().map(this::mapToDto).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public ServiceRequestDto updateServiceRequest(String id, UpdateServiceRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }

        if (sr.getServiceStatus() == ServiceRequestStatus.COMPLETED || sr.getServiceStatus() == ServiceRequestStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot update a completed or cancelled request");
        }

        if (request.getServiceType() != null) sr.setServiceType(request.getServiceType());
        if (request.getIssueDescription() != null) sr.setIssueDescription(request.getIssueDescription());
        if (request.getServicePriority() != null) sr.setServicePriority(request.getServicePriority());
        if (request.getPreferredVisitDate() != null) sr.setPreferredVisitDate(request.getPreferredVisitDate());
        if (request.getEstimatedCost() != null) sr.setEstimatedCost(request.getEstimatedCost());
        if (request.getActualCost() != null) sr.setActualCost(request.getActualCost());
        if (request.getCustomerNotes() != null) sr.setCustomerNotes(request.getCustomerNotes());
        if (request.getInternalNotes() != null) sr.setInternalNotes(request.getInternalNotes());
        if (request.getResolutionNotes() != null) sr.setResolutionNotes(request.getResolutionNotes());
        if (request.getServiceStatus() != null) sr.setServiceStatus(request.getServiceStatus());

        if (StringUtils.isNotBlank(request.getAssignedUserId()) && !request.getAssignedUserId().equals(sr.getAssignedUserId())) {
            User tech = userDao.findEmployeeByIdForCompany(request.getAssignedUserId(), companyId);
            if (tech != null) {
                sr.setAssignedUserId(tech.get_id());
                sr.setAssignedUserName(tech.getFullName());
            }
        }

        sr = serviceRequestDao.update(sr, UserInfoFactory.create(currentUser));
        return mapToDto(sr);
    }

    public ServiceRequestDto cancelServiceRequest(String id, String reason) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        ServiceRequest sr = serviceRequestDao.findByIdForCompany(id, companyId);
        if (sr == null) {
            throw AmcException.notFound("Service request not found: " + id);
        }

        if (sr.getServiceStatus() == ServiceRequestStatus.COMPLETED) {
            throw AmcException.badRequest("Cannot cancel a completed service request");
        }

        sr.setServiceStatus(ServiceRequestStatus.CANCELLED);
        if (StringUtils.isNotBlank(reason)) {
            sr.setInternalNotes(sr.getInternalNotes() != null ? sr.getInternalNotes() + " [Cancelled: " + reason + "]" : "[Cancelled: " + reason + "]");
        }

        sr = serviceRequestDao.update(sr, UserInfoFactory.create(currentUser));
        return mapToDto(sr);
    }

    private ServiceRequestDto mapToDto(ServiceRequest sr) {
        String companyId = sr.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(sr.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(sr.getEquipmentId(), companyId);
        return mapToDto(sr, customer, equipment);
    }

    private ServiceRequestDto mapToDto(ServiceRequest sr, Customer customer, Equipment equipment) {
        String eqDetails = equipment != null ? (equipment.getBrand() != null ? equipment.getBrand() + " " : "") +
                (equipment.getModel() != null ? equipment.getModel() : (equipment.getCategory() != null ? equipment.getCategory().name() : "")) : "N/A";

        return ServiceRequestDto.builder()
                .id(sr.get_id())
                .companyId(sr.getCompanyId())
                .serviceRequestNumber(sr.getServiceRequestNumber())
                .customerId(sr.getCustomerId())
                .customerName(customer != null ? customer.getName() : "Unknown")
                .customerPhone(customer != null ? customer.getPhone() : "")
                .equipmentId(sr.getEquipmentId())
                .equipmentDetails(eqDetails)
                .serviceType(sr.getServiceType())
                .issueDescription(sr.getIssueDescription())
                .servicePriority(sr.getServicePriority())
                .requestedDate(sr.getRequestedDate())
                .preferredVisitDate(sr.getPreferredVisitDate())
                .assignedUserId(sr.getAssignedUserId())
                .assignedUserName(sr.getAssignedUserName())
                .serviceStatus(sr.getServiceStatus())
                .estimatedCost(sr.getEstimatedCost())
                .actualCost(sr.getActualCost())
                .amcContractId(sr.getAmcContractId())
                .customerNotes(sr.getCustomerNotes())
                .internalNotes(sr.getInternalNotes())
                .resolutionNotes(sr.getResolutionNotes())
                .completedAt(sr.getCompletedAt())
                .visitCount(sr.getVisitCount())
                .createdAt(sr.getCreatedAt())
                .updatedAt(sr.getUpdatedAt())
                .build();
    }
}
