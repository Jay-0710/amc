package in.amcreminder.service;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.RenewalStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateAmcRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.RenewAmcRequest;
import in.amcreminder.model.request.UpdateAmcRequest;
import in.amcreminder.model.request.UpdateRenewalStatusRequest;
import in.amcreminder.model.response.AmcContractDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmcService {

    private final AmcContractDao amcContractDao;
    private final CustomerDao customerDao;
    private final EquipmentDao equipmentDao;
    private final ReminderService reminderService;
    private final IAmcRequestContextFacade contextFacade;

    public AmcContractDto createAmc(CreateAmcRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        // 1. Validate Customer ownership
        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Referenced customer does not exist in your company: " + request.getCustomerId());
        }

        // 2. Validate Equipment ownership and association with customer
        Equipment equipment = equipmentDao.findByIdForCompany(request.getEquipmentId(), companyId);
        if (equipment == null) {
            throw AmcException.notFound("Referenced equipment does not exist in your company: " + request.getEquipmentId());
        }
        if (!equipment.getCustomerId().equals(customer.get_id())) {
            throw AmcException.badRequest("Equipment does not belong to the specified customer");
        }

        // 3. Validate dates
        if (request.getStartDate().after(request.getEndDate()) || request.getStartDate().equals(request.getEndDate())) {
            throw AmcException.badRequest("Start date must be strictly before end date");
        }

        // 4. Generate unique AMC number per company
        String amcNumber = amcContractDao.generateAmcNumber(companyId);

        int totalVisits = request.getNumberOfVisits() > 0 ? request.getNumberOfVisits() : 4;
        AmcContract amc = AmcContract.builder()
                .companyId(companyId)
                .amcNumber(amcNumber)
                .customerId(request.getCustomerId())
                .equipmentId(request.getEquipmentId())
                .contractType(request.getContractType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
                .numberOfVisits(totalVisits)
                .completedVisits(0)
                .remainingVisits(totalVisits)
                .coverageDetails(request.getCoverageDetails())
                .exclusions(request.getExclusions())
                .status(ContractStatus.ACTIVE)
                .renewalStatus(RenewalStatus.NOT_CONTACTED)
                .reminderEnabled(request.isReminderEnabled())
                .notes(request.getNotes())
                .build();

        amc = amcContractDao.insert(amc, userInfo);
        log.info("AMC created successfully: id={}, amcNumber={}, companyId={}", amc.get_id(), amc.getAmcNumber(), companyId);

        // 5. Generate Reminder Jobs if enabled and active
        if (amc.isReminderEnabled()) {
            reminderService.generateReminderJobsForAmc(amc);
        }

        return mapToDto(amc, customer, equipment);
    }

    public AmcContractDto updateAmc(String id, UpdateAmcRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        AmcContract amc = amcContractDao.findByIdForCompany(id, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found with id: " + id);
        }

        if (amc.getStatus() == ContractStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot modify a cancelled AMC contract");
        }

        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getStartDate().after(request.getEndDate())) {
                throw AmcException.badRequest("Start date must be strictly before end date");
            }
            amc.setStartDate(request.getStartDate());
            amc.setEndDate(request.getEndDate());
        }

        if (request.getContractType() != null) amc.setContractType(request.getContractType());
        if (request.getAmount() != null) amc.setAmount(request.getAmount());
        if (request.getCurrency() != null) amc.setCurrency(request.getCurrency());
        if (request.getNotes() != null) amc.setNotes(request.getNotes());
        if (request.getNumberOfVisits() != null) {
            amc.setNumberOfVisits(request.getNumberOfVisits());
            amc.setRemainingVisits(Math.max(0, request.getNumberOfVisits() - amc.getCompletedVisits()));
        }
        if (request.getCompletedVisits() != null) {
            amc.setCompletedVisits(request.getCompletedVisits());
            amc.setRemainingVisits(Math.max(0, amc.getNumberOfVisits() - request.getCompletedVisits()));
        }
        if (request.getCoverageDetails() != null) amc.setCoverageDetails(request.getCoverageDetails());
        if (request.getExclusions() != null) amc.setExclusions(request.getExclusions());

        if (request.getReminderEnabled() != null) {
            amc.setReminderEnabled(request.getReminderEnabled());
            if (!request.getReminderEnabled()) {
                reminderService.cancelPendingJobsForContract(amc.get_id(), companyId);
            } else if (amc.getStatus() == ContractStatus.ACTIVE) {
                reminderService.generateReminderJobsForAmc(amc);
            }
        }

        amc = amcContractDao.update(amc, userInfo);
        Customer customer = customerDao.findByIdForCompany(amc.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(amc.getEquipmentId(), companyId);
        return mapToDto(amc, customer, equipment);
    }

    public AmcContractDto getAmcById(String id) {
        String companyId = contextFacade.getCompanyId();
        AmcContract amc = amcContractDao.findByIdForCompany(id, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found with id: " + id);
        }

        Customer customer = customerDao.findByIdForCompany(amc.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(amc.getEquipmentId(), companyId);
        return mapToDto(amc, customer, equipment);
    }

    public PaginatedResponse<AmcContractDto> searchAmcs(String customerId, ContractStatus status,
                                                        RenewalStatus renewalStatus, String searchNumber,
                                                        PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<AmcContract> contracts = amcContractDao.searchAmcs(companyId, customerId, status, renewalStatus, searchNumber, page, size);
        long totalItems = amcContractDao.countSearchAmcs(companyId, customerId, status, renewalStatus, searchNumber);

        List<AmcContractDto> dtos = contracts.stream().map(c -> {
            Customer cust = customerDao.findByIdForCompany(c.getCustomerId(), companyId);
            Equipment equip = equipmentDao.findByIdForCompany(c.getEquipmentId(), companyId);
            return mapToDto(c, cust, equip);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, totalItems);
    }

    public PaginatedResponse<AmcContractDto> getExpiringAmcs(int withinDays, PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        Date now = new Date();
        Date futureDate = Date.from(Instant.now().plus(withinDays > 0 ? withinDays : 30, ChronoUnit.DAYS));

        List<AmcContract> contracts = amcContractDao.findExpiringAmcs(companyId, now, futureDate, page, size);
        long total = amcContractDao.countExpiringAmcs(companyId, now, futureDate);

        List<AmcContractDto> dtos = contracts.stream().map(c -> {
            Customer cust = customerDao.findByIdForCompany(c.getCustomerId(), companyId);
            Equipment equip = equipmentDao.findByIdForCompany(c.getEquipmentId(), companyId);
            return mapToDto(c, cust, equip);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public PaginatedResponse<AmcContractDto> getExpiredAmcs(PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        Date now = new Date();
        List<AmcContract> contracts = amcContractDao.findExpiredAmcs(companyId, now, page, size);
        long total = amcContractDao.countExpiredAmcs(companyId, now);

        List<AmcContractDto> dtos = contracts.stream().map(c -> {
            Customer cust = customerDao.findByIdForCompany(c.getCustomerId(), companyId);
            Equipment equip = equipmentDao.findByIdForCompany(c.getEquipmentId(), companyId);
            return mapToDto(c, cust, equip);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public AmcContractDto renewAmc(String id, RenewAmcRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        // Fetch old contract
        AmcContract oldContract = amcContractDao.findByIdForCompany(id, companyId);
        if (oldContract == null) {
            throw AmcException.notFound("Original AMC contract not found with id: " + id);
        }

        if (oldContract.getStatus() == ContractStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot renew a cancelled contract");
        }

        if (oldContract.getRenewedContractId() != null) {
            throw AmcException.conflict("This contract has already been renewed as: " + oldContract.getRenewedContractId());
        }

        if (request.getStartDate().after(request.getEndDate()) || request.getStartDate().equals(request.getEndDate())) {
            throw AmcException.badRequest("New start date must be strictly before new end date");
        }

        // Business Rule 1 & 2: A renewal must create a NEW AMC document! Never overwrite old contract dates or amount!
        String newAmcNumber = amcContractDao.generateAmcNumber(companyId);

        AmcContract newContract = AmcContract.builder()
                .companyId(companyId)
                .amcNumber(newAmcNumber)
                .customerId(oldContract.getCustomerId())
                .equipmentId(oldContract.getEquipmentId())
                .contractType(request.getContractType() != null ? request.getContractType() : oldContract.getContractType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .amount(request.getAmount())
                .currency(oldContract.getCurrency())
                .status(ContractStatus.ACTIVE)
                .renewalStatus(RenewalStatus.NOT_CONTACTED)
                .previousContractId(oldContract.get_id()) // Link to previous contract
                .reminderEnabled(true)
                .notes(request.getNotes())
                .build();

        newContract = amcContractDao.insert(newContract, userInfo);

        // Business Rule 3: Maintain renewedContractId on old contract and update status
        oldContract.setRenewedContractId(newContract.get_id());
        oldContract.setRenewalStatus(RenewalStatus.RENEWED);
        oldContract.setStatus(ContractStatus.EXPIRED);
        amcContractDao.update(oldContract, userInfo);

        // Cancel any pending reminder jobs for old contract
        reminderService.cancelPendingJobsForContract(oldContract.get_id(), companyId);

        // Generate reminder jobs for the new contract
        reminderService.generateReminderJobsForAmc(newContract);

        log.info("AMC renewed successfully: oldContractId={}, newContractId={}, newAmcNumber={}",
                oldContract.get_id(), newContract.get_id(), newAmcNumber);

        Customer customer = customerDao.findByIdForCompany(newContract.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(newContract.getEquipmentId(), companyId);
        return mapToDto(newContract, customer, equipment);
    }

    public AmcContractDto cancelAmc(String id) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        AmcContract amc = amcContractDao.findByIdForCompany(id, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found with id: " + id);
        }

        // Business Rule 8: Cancelled contracts must have their pending reminders cancelled.
        amc.setStatus(ContractStatus.CANCELLED);
        amc = amcContractDao.update(amc, userInfo);

        reminderService.cancelPendingJobsForContract(id, companyId);
        log.info("AMC cancelled: id={}, amcNumber={}", id, amc.getAmcNumber());

        Customer customer = customerDao.findByIdForCompany(amc.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(amc.getEquipmentId(), companyId);
        return mapToDto(amc, customer, equipment);
    }

    public AmcContractDto updateRenewalStatus(String id, UpdateRenewalStatusRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        AmcContract amc = amcContractDao.findByIdForCompany(id, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found with id: " + id);
        }

        amc.setRenewalStatus(request.getRenewalStatus());
        if (request.getNotes() != null) {
            amc.setNotes(request.getNotes());
        }

        amc = amcContractDao.update(amc, userInfo);
        Customer customer = customerDao.findByIdForCompany(amc.getCustomerId(), companyId);
        Equipment equipment = equipmentDao.findByIdForCompany(amc.getEquipmentId(), companyId);
        return mapToDto(amc, customer, equipment);
    }

    public Map<String, Object> getAmcHistory(String id) {
        String companyId = contextFacade.getCompanyId();
        AmcContract amc = amcContractDao.findByIdForCompany(id, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found with id: " + id);
        }

        List<AmcContract> chain = new ArrayList<>();
        chain.add(amc);

        // Trace backward
        String prevId = amc.getPreviousContractId();
        while (prevId != null) {
            AmcContract prev = amcContractDao.findByIdForCompany(prevId, companyId);
            if (prev != null) {
                chain.add(0, prev);
                prevId = prev.getPreviousContractId();
            } else {
                break;
            }
        }

        // Trace forward
        String nextId = amc.getRenewedContractId();
        while (nextId != null) {
            AmcContract next = amcContractDao.findByIdForCompany(nextId, companyId);
            if (next != null) {
                chain.add(next);
                nextId = next.getRenewedContractId();
            } else {
                break;
            }
        }

        Map<String, Object> history = new HashMap<>();
        history.put("currentContractId", id);
        history.put("contractChain", chain);
        return history;
    }

    public AmcContractDto mapToDto(AmcContract amc, Customer customer, Equipment equipment) {
        if (amc == null) return null;
        return AmcContractDto.builder()
                .id(amc.get_id())
                .companyId(amc.getCompanyId())
                .amcNumber(amc.getAmcNumber())
                .customerId(amc.getCustomerId())
                .customerName(customer != null ? customer.getName() : null)
                .customerPhone(customer != null ? customer.getPhone() : null)
                .equipmentId(amc.getEquipmentId())
                .equipmentCategory(equipment != null && equipment.getCategory() != null ? equipment.getCategory().name() : null)
                .equipmentBrand(equipment != null ? equipment.getBrand() : null)
                .equipmentModel(equipment != null ? equipment.getModel() : null)
                .contractType(amc.getContractType())
                .startDate(amc.getStartDate())
                .endDate(amc.getEndDate())
                .amount(amc.getAmount())
                .currency(amc.getCurrency())
                .status(amc.getStatus())
                .renewalStatus(amc.getRenewalStatus())
                .numberOfVisits(amc.getNumberOfVisits())
                .completedVisits(amc.getCompletedVisits())
                .remainingVisits(amc.getRemainingVisits())
                .coverageDetails(amc.getCoverageDetails())
                .exclusions(amc.getExclusions())
                .previousContractId(amc.getPreviousContractId())
                .renewedContractId(amc.getRenewedContractId())
                .reminderEnabled(amc.isReminderEnabled())
                .notes(amc.getNotes())
                .createdAt(amc.getCreatedAt())
                .updatedAt(amc.getUpdatedAt())
                .build();
    }
}
