package in.amcreminder.service;

import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.EquipmentStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateEquipmentRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateEquipmentRequest;
import in.amcreminder.model.response.EquipmentDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EquipmentService {

    private final EquipmentDao equipmentDao;
    private final CustomerDao customerDao;
    private final AmcContractDao amcContractDao;
    private final IAmcRequestContextFacade contextFacade;

    public EquipmentDto createEquipment(CreateEquipmentRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        // Verify customer belongs to this company
        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Referenced customer does not exist in your company: " + request.getCustomerId());
        }

        Equipment equipment = Equipment.builder()
                .companyId(companyId)
                .customerId(request.getCustomerId())
                .category(request.getCategory())
                .brand(request.getBrand())
                .model(request.getModel())
                .serialNumber(request.getSerialNumber())
                .installationDate(request.getInstallationDate())
                .warrantyExpiryDate(request.getWarrantyExpiryDate())
                .location(request.getLocation())
                .status(EquipmentStatus.ACTIVE)
                .notes(request.getNotes())
                .build();

        equipment = equipmentDao.insert(equipment, userInfo);
        log.info("Equipment created: id={}, customerId={}, companyId={}", equipment.get_id(), request.getCustomerId(), companyId);
        return mapToDto(equipment, customer.getName());
    }

    public EquipmentDto updateEquipment(String id, UpdateEquipmentRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Equipment equipment = equipmentDao.findByIdForCompany(id, companyId);
        if (equipment == null) {
            throw AmcException.notFound("Equipment not found with id: " + id);
        }

        if (request.getCategory() != null) equipment.setCategory(request.getCategory());
        if (request.getBrand() != null) equipment.setBrand(request.getBrand());
        if (request.getModel() != null) equipment.setModel(request.getModel());
        if (request.getSerialNumber() != null) equipment.setSerialNumber(request.getSerialNumber());
        if (request.getInstallationDate() != null) equipment.setInstallationDate(request.getInstallationDate());
        if (request.getWarrantyExpiryDate() != null) equipment.setWarrantyExpiryDate(request.getWarrantyExpiryDate());
        if (request.getLocation() != null) equipment.setLocation(request.getLocation());
        if (request.getStatus() != null) equipment.setStatus(request.getStatus());
        if (request.getNotes() != null) equipment.setNotes(request.getNotes());

        equipment = equipmentDao.update(equipment, userInfo);
        Customer customer = customerDao.findByIdForCompany(equipment.getCustomerId(), companyId);
        return mapToDto(equipment, customer != null ? customer.getName() : null);
    }

    public EquipmentDto getEquipmentById(String id) {
        String companyId = contextFacade.getCompanyId();
        Equipment equipment = equipmentDao.findByIdForCompany(id, companyId);
        if (equipment == null) {
            throw AmcException.notFound("Equipment not found with id: " + id);
        }
        Customer customer = customerDao.findByIdForCompany(equipment.getCustomerId(), companyId);
        return mapToDto(equipment, customer != null ? customer.getName() : null);
    }

    public List<EquipmentDto> listCustomerEquipment(String customerId) {
        String companyId = contextFacade.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(customerId, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found with id: " + customerId);
        }

        List<Equipment> list = equipmentDao.findByCustomerId(customerId, companyId);
        return list.stream().map(e -> mapToDto(e, customer.getName())).toList();
    }

    public PaginatedResponse<EquipmentDto> searchEquipment(String customerId, EquipmentCategory category,
                                                           EquipmentStatus status, PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<Equipment> equipmentList = equipmentDao.searchEquipment(companyId, customerId, category, status, page, size);
        long totalItems = equipmentDao.countEquipment(companyId, customerId, category, status);

        List<EquipmentDto> dtos = equipmentList.stream().map(e -> {
            Customer c = customerDao.findByIdForCompany(e.getCustomerId(), companyId);
            return mapToDto(e, c != null ? c.getName() : null);
        }).toList();

        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, totalItems);
    }

    public Map<String, Object> getEquipmentAmcHistory(String id) {
        String companyId = contextFacade.getCompanyId();
        Equipment equipment = equipmentDao.findByIdForCompany(id, companyId);
        if (equipment == null) {
            throw AmcException.notFound("Equipment not found with id: " + id);
        }

        Customer customer = customerDao.findByIdForCompany(equipment.getCustomerId(), companyId);
        List<AmcContract> contracts = amcContractDao.findByEquipmentId(id, companyId);

        Map<String, Object> history = new HashMap<>();
        history.put("equipment", mapToDto(equipment, customer != null ? customer.getName() : null));
        history.put("contracts", contracts);
        return history;
    }

    public EquipmentDto mapToDto(Equipment equipment, String customerName) {
        if (equipment == null) return null;
        return EquipmentDto.builder()
                .id(equipment.get_id())
                .companyId(equipment.getCompanyId())
                .customerId(equipment.getCustomerId())
                .customerName(customerName)
                .category(equipment.getCategory())
                .brand(equipment.getBrand())
                .model(equipment.getModel())
                .serialNumber(equipment.getSerialNumber())
                .installationDate(equipment.getInstallationDate())
                .warrantyExpiryDate(equipment.getWarrantyExpiryDate())
                .location(equipment.getLocation())
                .status(equipment.getStatus())
                .notes(equipment.getNotes())
                .createdAt(equipment.getCreatedAt())
                .updatedAt(equipment.getUpdatedAt())
                .build();
    }
}
