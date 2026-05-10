package umonaz.omnibus.security.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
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
import umonaz.omnibus.security.AuthenticationEntryPointHandler;
import umonaz.omnibus.security.NiceAuthenticationFilter;
import umonaz.omnibus.security.NiceAuthenticationProvider;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final NiceAuthenticationProvider niceAuthenticationProvider;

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
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                // 기본 구현이 HttpSessionRequestCache, HttpSession에 SavedRequest를 저장
                // 로그인 안 한 상태로 보호된 URL에 접근하는 순간 세션이 하나 생김
                .requestCache(RequestCacheConfigurer::disable)
                .addFilterAt(
                        new NiceAuthenticationFilter(
                                securityContextRepository(), authenticationManager(niceAuthenticationProvider)),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(
                        exception -> exception.authenticationEntryPoint(new AuthenticationEntryPointHandler()))
                .authorizeHttpRequests(requestMatcher -> requestMatcher
                        .requestMatchers(
                                "/account/sign-up/nice",
                                "/account/verified/sign-up/nice",
                                "/api/auth/reissue/token",
                                "/error")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(NiceAuthenticationProvider niceAuthenticationProvider) {
        return new ProviderManager(niceAuthenticationProvider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
