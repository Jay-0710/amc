package in.amcreminder.controller;

import in.amcreminder.model.request.CreateEmployeeRequest;
import in.amcreminder.model.request.UpdateEmployeeRequest;
import in.amcreminder.model.response.UserDto;
import in.amcreminder.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/v1/employees", "/v1/employee"})
@RequiredArgsConstructor
public class EmployeeControllerV1 {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<UserDto> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        UserDto employee = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(employee);
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> listEmployees() {
        return ResponseEntity.ok(employeeService.listEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateEmployee(@PathVariable String id, @Valid @RequestBody UpdateEmployeeRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<UserDto> deactivateEmployee(@PathVariable String id) {
        return ResponseEntity.ok(employeeService.deactivateEmployee(id));
    }
}
