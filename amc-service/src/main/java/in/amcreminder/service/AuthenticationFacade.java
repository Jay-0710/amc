package in.amcreminder.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFacade implements IAuthenticationFacade {

    @Override
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public UserDetails getAuthenticationUserDetails() {
        Authentication auth = getAuthentication();
        return auth != null && auth.getPrincipal() instanceof UserDetails ud ? ud : null;
    }
}
