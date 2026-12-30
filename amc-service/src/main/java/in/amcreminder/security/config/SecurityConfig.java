package in.amcreminder.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.amcreminder.filter.AmcRequestContextFilter;
import in.amcreminder.filter.CorsRequestFilter;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.security.AmcAuthenticationSuccessHandler;
import in.amcreminder.security.AmcUserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private final UserDao userDao;
    private final CompanyDao companyDao;
    private final AmcUserDetailsServiceImpl userDetailsService;
    private final ObjectMapper objectMapper;

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
        return authBuilder.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AmcRequestContextFilter amcRequestContextFilter() {
        return new AmcRequestContextFilter(userDao, companyDao);
    }

    @Bean
    public CorsRequestFilter corsRequestFilter() {
        return new CorsRequestFilter();
    }

    @Bean
    public AmcAuthenticationSuccessHandler amcAuthenticationSuccessHandler() {
        return new AmcAuthenticationSuccessHandler(userDao, companyDao, objectMapper);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .formLogin(form -> form
                        .loginProcessingUrl("/v1/auth/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(amcAuthenticationSuccessHandler())
                        .failureHandler((req, res, ex) -> {
                            log.warn("Authentication failed: {}", ex.getMessage());
                            res.setStatus(HttpStatus.UNAUTHORIZED.value());
                            res.setContentType("application/json");
                            res.getWriter().write("""
                                    {
                                      "status": "UNAUTHORIZED",
                                      "message": "Invalid username or password"
                                    }
                                    """);
                        })
                )
                .sessionManagement(session -> session
                        .maximumSessions(-1)
                )
                .logout(logout -> logout
                        .logoutUrl("/v1/auth/logout")
                        .logoutSuccessHandler((req, res, auth) -> {
                            res.setStatus(HttpStatus.OK.value());
                            res.setContentType("application/json");
                            res.getWriter().write("""
                                    {
                                      "status": "OK",
                                      "message": "Logout successful"
                                    }
                                    """);
                        })
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/v1/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/auth/status").permitAll()
                        .requestMatchers("/v1/webhook/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/**", "/error").permitAll()
                        .requestMatchers("/v1/super-admin/**").hasRole("SUPER_ADMIN")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) -> {
                            log.warn("Unauthorized access attempt to: {}", req.getRequestURI());
                            res.setStatus(HttpStatus.UNAUTHORIZED.value());
                            res.setContentType("application/json");
                            res.getWriter().write("""
                                    {
                                      "status": "UNAUTHORIZED",
                                      "message": "Access denied. Please log in to continue."
                                    }
                                    """);
                        })
                        .accessDeniedHandler((req, res, accessDeniedEx) -> {
                            log.warn("Forbidden access attempt to: {}", req.getRequestURI());
                            res.setStatus(HttpStatus.FORBIDDEN.value());
                            res.setContentType("application/json");
                            res.getWriter().write("""
                                    {
                                      "status": "FORBIDDEN",
                                      "message": "Access forbidden: you do not have permission to access this resource."
                                    }
                                    """);
                        })
                )
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(corsRequestFilter(), CorsFilter.class)
                .addFilterAfter(amcRequestContextFilter(), AnonymousAuthenticationFilter.class)
                .build();
    }
}
