package in.amcreminder.controller;

import in.amcreminder.model.request.CreateCustomerRequest;
import in.amcreminder.model.request.CustomerFetchQueryParams;
import in.amcreminder.model.request.UpdateCustomerRequest;
import in.amcreminder.model.response.CustomerDto;
import in.amcreminder.model.response.CustomerImportResultDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.CustomerExcelImportService;
import in.amcreminder.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping({"/v1/customers", "/v1/customer"})
@RequiredArgsConstructor
public class CustomerControllerV1 {

    private final CustomerService customerService;
    private final CustomerExcelImportService excelImportService;

    @PostMapping
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerDto dto = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public CustomerDto updateCustomer(@PathVariable String id, @Valid @RequestBody UpdateCustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @GetMapping("/{id}")
    public CustomerDto getCustomerById(@PathVariable String id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping
    public PaginatedResponse<CustomerDto> searchCustomers(CustomerFetchQueryParams queryParams) {
        return customerService.searchCustomers(queryParams);
    }

    @PatchMapping("/{id}/deactivate")
    public CustomerDto deactivateCustomer(@PathVariable String id) {
        return customerService.deactivateCustomer(id);
    }

    @GetMapping("/{id}/history")
    public Map<String, Object> getCustomerEquipmentHistory(@PathVariable String id) {
        return customerService.getCustomerEquipmentHistory(id);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomerImportResultDto> importCustomers(@RequestParam("file") MultipartFile file) {
        CustomerImportResultDto result = excelImportService.importCustomers(file);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/import/template")
    public ResponseEntity<Resource> downloadImportTemplate() {
        byte[] bytes = excelImportService.generateTemplate();
        ByteArrayResource resource = new ByteArrayResource(bytes);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"customers_template.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(bytes.length)
                .body(resource);
    }
}
