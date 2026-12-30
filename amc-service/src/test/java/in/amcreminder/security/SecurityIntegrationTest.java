package in.amcreminder.security;

import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserDao userDao;

    @MockBean
    private CompanyDao companyDao;

    @MockBean
    private MongoTemplate mongoTemplate;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private User testUser;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        testCompany = Company.builder()
                .businessName("CoolCare Services")
                .email("admin@coolcare.in")
                .phone("9876543210")
                .active(true)
                .profileState(CompanyProfileState.ACTIVE)
                .build();
        testCompany.set_id("comp-101");

        testUser = User.builder()
                .companyId("comp-101")
                .email("admin@coolcare.in")
                .password(passwordEncoder.encode("Password123!"))
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.OWNER)
                .active(true)
                .profileState(UserProfileState.ACTIVE)
                .build();
        testUser.set_id("user-101");

        when(userDao.findByEmail("admin@coolcare.in")).thenReturn(testUser);
        when(companyDao.findById("comp-101")).thenReturn(testCompany);
    }

    @Test
    @DisplayName("Unauthenticated request to protected endpoint is rejected with 401")
    void testUnauthenticatedAccessRejected() throws Exception {
        mockMvc.perform(get("/v1/customer"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Access denied. Please log in to continue."));
    }

    @Test
    @DisplayName("Valid credentials create active session and return user profile JSON")
    void testValidLoginCreatesSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "admin@coolcare.in")
                        .param("password", "Password123!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("admin@coolcare.in"))
                .andExpect(jsonPath("$.user.companyId").value("comp-101"))
                .andExpect(jsonPath("$.company.id").value("comp-101"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assert session != null;
    }

    @Test
    @DisplayName("Invalid credentials are rejected with 401")
    void testInvalidLoginRejected() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "admin@coolcare.in")
                        .param("password", "WrongPassword!"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    @DisplayName("Logout invalidates active session")
    void testLogoutInvalidatesSession() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "admin@coolcare.in")
                        .param("password", "Password123!"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(post("/v1/auth/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));

        assert session.isInvalid();
    }
}
