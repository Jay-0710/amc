package in.amcreminder.filter;

import in.amcreminder.context.AmcRequestContext;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.UserDao;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class AmcRequestContextFilter extends OncePerRequestFilter {

    private final UserDao userDao;
    private final CompanyDao companyDao;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
                Object principal = authentication.getPrincipal();
                String username = principal instanceof UserDetails ud ? ud.getUsername() : authentication.getName();

                User user = userDao.findByEmail(username);
                if (user != null && user.getProfileState() != UserProfileState.EXPIRED && user.isActive()) {
                    if (user.getRole() == UserRole.SUPER_ADMIN) {
                        AmcRequestContext.init(user, null);
                    } else if (user.getCompanyId() != null) {
                        Company company = companyDao.findById(user.getCompanyId());
                        if (company != null && company.isActive()) {
                            AmcRequestContext.init(user, company);
                        }
                    }
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            AmcRequestContext.destroy();
        }
    }
}
