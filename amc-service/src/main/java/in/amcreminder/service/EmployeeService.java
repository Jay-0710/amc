package in.amcreminder.service;

import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateEmployeeRequest;
import in.amcreminder.model.request.UpdateEmployeeRequest;
import in.amcreminder.model.response.UserDto;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.UserDtoMapper;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final UserDao userDao;
    private final BCryptPasswordEncoder passwordEncoder;
    private final IAmcRequestContextFacade contextFacade;

    public UserDto createEmployee(CreateEmployeeRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        if (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.OWNER && currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw AmcException.forbidden("Only Administrators can create employee accounts");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (userDao.existsByEmail(email)) {
            throw AmcException.conflict("User account already exists with email: " + email);
        }

        UserInfo audit = UserInfoFactory.create(currentUser);

        User employee = User.builder()
                .companyId(companyId)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName() != null ? request.getLastName().trim() : "")
                .phone(request.getPhone() != null ? request.getPhone().trim() : "")
                .role(UserRole.EMPLOYEE)
                .profileState(UserProfileState.ACTIVE)
                .active(true)
                .permissions(request.getPermissions() != null ? new HashSet<>(request.getPermissions()) : new HashSet<>())
                .build();

        employee = userDao.insert(employee, audit);
        log.info("Employee created successfully: id={}, email={}, companyId={}", employee.get_id(), employee.getEmail(), companyId);
        return UserDtoMapper.fromUser(employee);
    }

    public List<UserDto> listEmployees() {
        String companyId = contextFacade.getCompanyId();
        List<User> employees = userDao.findEmployeesByCompanyId(companyId);
        return employees.stream().map(UserDtoMapper::fromUser).collect(Collectors.toList());
    }

    public UserDto getEmployeeById(String id) {
        String companyId = contextFacade.getCompanyId();
        User employee = userDao.findEmployeeByIdForCompany(id, companyId);
        if (employee == null) {
            throw AmcException.notFound("Employee not found with id: " + id);
        }
        return UserDtoMapper.fromUser(employee);
    }

    public UserDto updateEmployee(String id, UpdateEmployeeRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        if (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.OWNER && currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw AmcException.forbidden("Only Administrators can modify employee accounts");
        }

        User employee = userDao.findEmployeeByIdForCompany(id, companyId);
        if (employee == null) {
            throw AmcException.notFound("Employee not found with id: " + id);
        }

        employee.setFirstName(request.getFirstName().trim());
        if (request.getLastName() != null) {
            employee.setLastName(request.getLastName().trim());
        }
        if (request.getPhone() != null) {
            employee.setPhone(request.getPhone().trim());
        }
        if (request.getActive() != null) {
            employee.setActive(request.getActive());
            employee.setProfileState(request.getActive() ? UserProfileState.ACTIVE : UserProfileState.INACTIVE);
        }
        if (request.getPermissions() != null) {
            employee.setPermissions(new HashSet<>(request.getPermissions()));
        }
        if (StringUtils.isNotBlank(request.getPassword())) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        employee = userDao.update(employee, UserInfoFactory.create(currentUser));
        log.info("Employee updated successfully: id={}, companyId={}", id, companyId);
        return UserDtoMapper.fromUser(employee);
    }

    public UserDto deactivateEmployee(String id) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        if (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.OWNER && currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw AmcException.forbidden("Only Administrators can deactivate employee accounts");
        }

        User employee = userDao.findEmployeeByIdForCompany(id, companyId);
        if (employee == null) {
            throw AmcException.notFound("Employee not found with id: " + id);
        }

        employee.setActive(false);
        employee.setProfileState(UserProfileState.INACTIVE);
        employee = userDao.update(employee, UserInfoFactory.create(currentUser));
        log.info("Employee deactivated: id={}, companyId={}", id, companyId);
        return UserDtoMapper.fromUser(employee);
    }
}
