package in.amcreminder.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.AuthResponse;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.CompanyDtoMapper;
import in.amcreminder.util.UserDtoMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import java.io.IOException;
import java.io.PrintWriter;

@RequiredArgsConstructor
@Slf4j
public class AmcAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserDao userDao;
    private final CompanyDao companyDao;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userDao.findByEmail(userDetails.getUsername());
        if (user == null) {
            throw new ServletException("User not found after successful authentication");
        }

        Company company = user.getCompanyId() != null ? companyDao.findById(user.getCompanyId()) : null;
        AuthResponse authResponse = AuthResponse.builder()
                .user(UserDtoMapper.fromUser(user))
                .company(CompanyDtoMapper.fromCompany(company))
                .message("Authentication successful")
                .build();

        try (PrintWriter writer = response.getWriter()) {
            writer.write(objectMapper.writeValueAsString(authResponse));
            writer.flush();
        }
    }
}
