package in.amcreminder.service;

import in.amcreminder.enums.FollowUpStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.FollowUp;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateFollowUpRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateFollowUpRequest;
import in.amcreminder.model.response.FollowUpDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.FollowUpDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FollowUpService {

    private final FollowUpDao followUpDao;
    private final CustomerDao customerDao;
    private final AmcContractDao amcContractDao;
    private final IAmcRequestContextFacade contextFacade;

    public FollowUpDto createFollowUp(CreateFollowUpRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        // Validate customer in tenant
        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found in company: " + request.getCustomerId());
        }

        // Validate AMC contract in tenant
        AmcContract amc = amcContractDao.findByIdForCompany(request.getAmcContractId(), companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found in company: " + request.getAmcContractId());
        }

        FollowUp followUp = FollowUp.builder()
                .companyId(companyId)
                .customerId(request.getCustomerId())
                .amcContractId(request.getAmcContractId())
                .status(FollowUpStatus.OPEN)
                .nextFollowUpAt(request.getNextFollowUpAt() != null ? request.getNextFollowUpAt() : new Date())
                .notes(request.getNotes())
                .createdBy(currentUser != null ? currentUser.getFullName() : "System")
                .build();

        followUp = followUpDao.insert(followUp, userInfo);
        log.info("Follow-up created: id={}, amcId={}, companyId={}", followUp.get_id(), request.getAmcContractId(), companyId);
        return mapToDto(followUp, customer, amc);
    }

    public FollowUpDto updateFollowUp(String id, UpdateFollowUpRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        FollowUp followUp = followUpDao.findByIdForCompany(id, companyId);
        if (followUp == null) {
            throw AmcException.notFound("Follow-up not found with id: " + id);
        }

        if (request.getStatus() != null) {
            followUp.setStatus(request.getStatus());
            if (request.getStatus() == FollowUpStatus.COMPLETED) {
                followUp.setCompletedAt(new Date());
            }
        }
        if (request.getNextFollowUpAt() != null) {
            followUp.setNextFollowUpAt(request.getNextFollowUpAt());
        }
        if (request.getNotes() != null) {
            followUp.setNotes(request.getNotes());
        }

        followUp = followUpDao.update(followUp, userInfo);
        Customer customer = customerDao.findByIdForCompany(followUp.getCustomerId(), companyId);
        AmcContract amc = amcContractDao.findByIdForCompany(followUp.getAmcContractId(), companyId);
        return mapToDto(followUp, customer, amc);
    }

    public FollowUpDto completeFollowUp(String id) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        FollowUp followUp = followUpDao.findByIdForCompany(id, companyId);
        if (followUp == null) {
            throw AmcException.notFound("Follow-up not found with id: " + id);
        }

        followUp.setStatus(FollowUpStatus.COMPLETED);
        followUp.setCompletedAt(new Date());

        followUp = followUpDao.update(followUp, userInfo);
        Customer customer = customerDao.findByIdForCompany(followUp.getCustomerId(), companyId);
        AmcContract amc = amcContractDao.findByIdForCompany(followUp.getAmcContractId(), companyId);
        return mapToDto(followUp, customer, amc);
    }

    public PaginatedResponse<FollowUpDto> getPendingFollowUps(PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<FollowUp> list = followUpDao.findPendingFollowUps(companyId, null, page, size);
        long total = followUpDao.countPendingFollowUps(companyId);

        List<FollowUpDto> dtos = list.stream().map(f -> {
            Customer cust = customerDao.findByIdForCompany(f.getCustomerId(), companyId);
            AmcContract contract = amcContractDao.findByIdForCompany(f.getAmcContractId(), companyId);
            return mapToDto(f, cust, contract);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public PaginatedResponse<FollowUpDto> searchFollowUps(FollowUpStatus status, PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<FollowUp> list = followUpDao.searchFollowUps(companyId, status, page, size);
        long total = followUpDao.countSearchFollowUps(companyId, status);

        List<FollowUpDto> dtos = list.stream().map(f -> {
            Customer cust = customerDao.findByIdForCompany(f.getCustomerId(), companyId);
            AmcContract contract = amcContractDao.findByIdForCompany(f.getAmcContractId(), companyId);
            return mapToDto(f, cust, contract);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public FollowUpDto mapToDto(FollowUp followUp, Customer customer, AmcContract amc) {
        if (followUp == null) return null;
        return FollowUpDto.builder()
                .id(followUp.get_id())
                .companyId(followUp.getCompanyId())
                .customerId(followUp.getCustomerId())
                .customerName(customer != null ? customer.getName() : null)
                .customerPhone(customer != null ? customer.getPhone() : null)
                .amcContractId(followUp.getAmcContractId())
                .amcNumber(amc != null ? amc.getAmcNumber() : null)
                .status(followUp.getStatus())
                .nextFollowUpAt(followUp.getNextFollowUpAt())
                .notes(followUp.getNotes())
                .createdBy(followUp.getCreatedBy())
                .completedAt(followUp.getCompletedAt())
                .createdAt(followUp.getCreatedAt())
                .updatedAt(followUp.getUpdatedAt())
                .build();
    }
}
