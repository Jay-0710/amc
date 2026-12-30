package in.amcreminder.service;

import in.amcreminder.enums.CustomerStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.common.WhatsAppConsentInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.ServiceRequest;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateCustomerRequest;
import in.amcreminder.model.request.CustomerFetchQueryParams;
import in.amcreminder.model.request.UpdateCustomerRequest;
import in.amcreminder.model.response.AmcContractDto;
import in.amcreminder.model.response.CustomerDto;
import in.amcreminder.model.response.EquipmentDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerDao customerDao;
    private final EquipmentDao equipmentDao;
    private final AmcContractDao amcContractDao;
    private final ServiceRequestDao serviceRequestDao;
    private final IAmcRequestContextFacade contextFacade;

    public CustomerDto createCustomer(CreateCustomerRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        String cleanPhone = request.getPhone().replaceAll("[^0-9]", "");
        Customer existing = customerDao.findByPhone(cleanPhone, companyId);
        if (existing != null) {
            throw AmcException.conflict("Customer already exists with phone: " + cleanPhone);
        }

        String customerCode = customerDao.generateCustomerCode(companyId);

        Customer customer = Customer.builder()
                .companyId(companyId)
                .customerCode(customerCode)
                .name(request.getName().trim())
                .phone(cleanPhone)
                .alternatePhone(request.getAlternatePhone())
                .email(request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null)
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .notes(request.getNotes())
                .source(request.getSource() != null ? request.getSource() : "MANUAL")
                .status(CustomerStatus.ACTIVE)
                .whatsAppConsent(WhatsAppConsentInfo.builder()
                        .consented(request.isWhatsAppConsented())
                        .consentDate(new Date())
                        .source("MANUAL_CREATE")
                        .build())
                .build();

        customer = customerDao.insert(customer, userInfo);
        log.info("Customer created: id={}, code={}, companyId={}", customer.get_id(), customer.getCustomerCode(), companyId);
        return mapToDto(customer);
    }

    public CustomerDto updateCustomer(String id, UpdateCustomerRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(id, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found with id: " + id);
        }

        if (request.getName() != null) customer.setName(request.getName().trim());
        if (request.getPhone() != null) customer.setPhone(request.getPhone().replaceAll("[^0-9]", ""));
        if (request.getAlternatePhone() != null) customer.setAlternatePhone(request.getAlternatePhone());
        if (request.getEmail() != null) customer.setEmail(request.getEmail().trim().toLowerCase());
        if (request.getAddress() != null) customer.setAddress(request.getAddress());
        if (request.getCity() != null) customer.setCity(request.getCity());
        if (request.getState() != null) customer.setState(request.getState());
        if (request.getPincode() != null) customer.setPincode(request.getPincode());
        if (request.getNotes() != null) customer.setNotes(request.getNotes());
        if (request.getStatus() != null) customer.setStatus(request.getStatus());

        if (request.getWhatsAppConsented() != null) {
            WhatsAppConsentInfo consent = customer.getWhatsAppConsent() != null
                    ? customer.getWhatsAppConsent()
                    : new WhatsAppConsentInfo();
            consent.setConsented(request.getWhatsAppConsented());
            if (request.getWhatsAppConsented()) {
                consent.setConsentDate(new Date());
            } else {
                consent.setOptOutDate(new Date());
            }
            customer.setWhatsAppConsent(consent);
        }

        customer = customerDao.update(customer, userInfo);
        return mapToDto(customer);
    }

    public CustomerDto getCustomerById(String id) {
        String companyId = contextFacade.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(id, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found with id: " + id);
        }
        return mapToDto(customer);
    }

    public PaginatedResponse<CustomerDto> searchCustomers(CustomerFetchQueryParams queryParams) {
        String companyId = contextFacade.getCompanyId();
        int page = queryParams.getPage();
        int size = queryParams.getSize();

        List<Customer> customers = customerDao.searchCustomers(companyId, queryParams.getSearch(), queryParams.getStatus(), page, size);
        long totalItems = customerDao.countSearchCustomers(companyId, queryParams.getSearch(), queryParams.getStatus());

        List<CustomerDto> dtos = customers.stream().map(this::mapToDto).toList();
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, totalItems);
    }

    public CustomerDto deactivateCustomer(String id) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(id, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found with id: " + id);
        }
        customer.setStatus(CustomerStatus.INACTIVE);
        customer = customerDao.update(customer, userInfo);
        return mapToDto(customer);
    }

    public Map<String, Object> getCustomerEquipmentHistory(String id) {
        String companyId = contextFacade.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(id, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found with id: " + id);
        }

        List<Equipment> equipmentList = equipmentDao.findByCustomerId(id, companyId);
        List<AmcContract> amcContracts = amcContractDao.findByCustomerId(id, companyId);
        List<ServiceRequest> serviceRequests = serviceRequestDao.findByCustomerId(id, companyId);

        Map<String, Object> history = new HashMap<>();
        history.put("customer", mapToDto(customer));
        history.put("equipment", equipmentList);
        history.put("contracts", amcContracts);
        history.put("serviceRequests", serviceRequests);
        return history;
    }

    public CustomerDto mapToDto(Customer customer) {
        if (customer == null) return null;
        return CustomerDto.builder()
                .id(customer.get_id())
                .companyId(customer.getCompanyId())
                .customerCode(customer.getCustomerCode())
                .name(customer.getName())
                .phone(customer.getPhone())
                .alternatePhone(customer.getAlternatePhone())
                .email(customer.getEmail())
                .address(customer.getAddress())
                .city(customer.getCity())
                .state(customer.getState())
                .pincode(customer.getPincode())
                .notes(customer.getNotes())
                .source(customer.getSource())
                .status(customer.getStatus())
                .whatsAppConsent(customer.getWhatsAppConsent())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
