package umonaz.omnibus.global.security.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import umonaz.omnibus.global.security.AccessDeniedHandlerImpl;
import umonaz.omnibus.global.security.AuthenticationEntryPointHandler;
import umonaz.omnibus.global.security.NiceAuthenticationFilter;
import umonaz.omnibus.global.security.NiceAuthenticationProvider;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ACTUATOR_HEALTH = "/actuator/health";

    private static final String ACTUATOR_ALL = "/actuator/**";

    private static final String ADMOB_SSV = "/api/admob/rewarded/ssv";

    private static final String ADMIN = "ADMIN";

    private static final String[] CATALOG_PATHS = {
        "/api/doors/decoration", "/api/doors/decoration/**", "/api/interior", "/api/interior/**"
    };

    private static final String ADMIN_PATHS = "/api/admin/**";

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.debug(false)
                .ignoring()
                .requestMatchers(
                        "/images/**",
                        "/css/**",
                        "/js/**",
                        "/favicon.ico",
                        "/swagger-ui.html",
                        "/swagger/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/webjars/**");
    }

    @Bean
    public ProviderManager authenticationManager(NiceAuthenticationProvider niceAuthenticationProvider) {
        return new ProviderManager(niceAuthenticationProvider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ProviderManager providerManager, // 직접 호출 대신 주입
            SecurityContextRepository securityContextRepository)
            throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .requestCache(RequestCacheConfigurer::disable)
                .addFilterAt(
                        new NiceAuthenticationFilter(securityContextRepository, providerManager),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new AuthenticationEntryPointHandler())
                        .accessDeniedHandler(new AccessDeniedHandlerImpl()))
                .authorizeHttpRequests(requestMatcher -> requestMatcher
                        .requestMatchers(
                                "/account/sign-up/nice",
                                "/account/verified/sign-up/nice",
                                "/api/auth/reissue/token",
                                "/error")
                        .permitAll()
                        .requestMatchers(ACTUATOR_HEALTH)
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, ADMOB_SSV)
                        .permitAll()
                        .requestMatchers(ACTUATOR_ALL)
                        .denyAll()
                        .requestMatchers(ADMIN_PATHS)
                        .hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.GET, CATALOG_PATHS)
                        .authenticated()
                        .requestMatchers(CATALOG_PATHS)
                        .hasAuthority(ADMIN)
                        .anyRequest()
                        .authenticated())
                .build();
    }
}
