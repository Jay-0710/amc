package in.amcreminder.security;

import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmcUserDetailsServiceImpl implements UserDetailsService {

    private final UserDao userDao;
    private final CompanyDao companyDao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userDao.findByEmail(username);
        if (user == null) {
            log.warn("User not found for email: {}", username);
            throw new UsernameNotFoundException("User not found for email: " + username);
        }

        if (user.getProfileState() == UserProfileState.EXPIRED) {
            throw new AccountExpiredException("User profile is expired, please contact administrator");
        }

        if (user.getProfileState() == UserProfileState.INACTIVE || !user.isActive()) {
            throw new DisabledException("User account is inactive");
        }

        // SUPER_ADMIN is a platform-level user with no tenant scoping
        if (user.getRole() == UserRole.SUPER_ADMIN) {
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword() != null ? user.getPassword() : "",
                    authorities
            );
        }

        Company company = companyDao.findById(user.getCompanyId());
        if (company == null) {
            throw new AccessDeniedException("Tenant company not found");
        }

        if (company.getProfileState() == CompanyProfileState.TERMINATED || !company.isActive()) {
            throw new AccessDeniedException("Your Company account is terminated or inactive");
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        if (user.getPermissions() != null) {
            for (String perm : user.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(perm));
            }
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword() != null ? user.getPassword() : "",
                authorities
        );
    }
}
