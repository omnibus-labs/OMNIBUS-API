package umonaz.omnibus.security.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
import umonaz.omnibus.security.AccessDeniedHandlerImpl;
import umonaz.omnibus.security.AuthenticationEntryPointHandler;
import umonaz.omnibus.security.NiceAuthenticationFilter;
import umonaz.omnibus.security.NiceAuthenticationProvider;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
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
                // 기본 구현이 HttpSessionRequestCache, HttpSession에 SavedRequest를 저장
                // 로그인 안 한 상태로 보호된 URL에 접근하는 순간 세션이 하나 생김
                .requestCache(RequestCacheConfigurer::disable)
                .addFilterAt(
                        new NiceAuthenticationFilter(securityContextRepository, providerManager),
                        UsernamePasswordAuthenticationFilter.class)
                // 401 과 403 을 모두 ApiEntity 형식으로 내보낸다. AccessDeniedHandlerImpl 은 만들어져 있었지만
                // 등록되지 않아, 인가 실패만 Spring 기본 HTML 응답으로 새고 있었다.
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
                        .anyRequest()
                        .authenticated())
                .build();
    }
}
