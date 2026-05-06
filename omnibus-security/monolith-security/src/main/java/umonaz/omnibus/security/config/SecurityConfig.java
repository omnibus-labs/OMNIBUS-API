package umonaz.omnibus.security.config;


import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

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
                                            "/swagger-ui/**",
                                            "/v3/api-docs/**",
                                            "/swagger-resources/**",
                                            "/webjars/**"
                                    );
    }

    @Bean
    SecurityFilterChain securityFilterChain( HttpSecurity http ) throws Exception {
        return http
                   .csrf(AbstractHttpConfigurer::disable)
                   .formLogin( formLoginConfigurer -> {
                        formLoginConfigurer.loginPage("/swagger").permitAll()
                        //nice 본인인증 서비스를 무조건 사용한다.
                        .loginProcessingUrl("/account/sign-up/nice").permitAll()
                                .defaultSuccessUrl("/api/auth/token", true).permitAll();

                    })
                    .sessionManagement( sessionManagement -> sessionManagement.sessionCreationPolicy( SessionCreationPolicy.NEVER ))
                    //기본 구현이 HttpSessionRequestCache, HttpSession에 SavedRequest를 저장
                    //로그인 안 한 상태로 보호된 URL에 접근하는 순간 세션이 하나 생김
                    .requestCache(RequestCacheConfigurer::disable)
                    .authorizeHttpRequests( requestMatcher -> requestMatcher.requestMatchers("/account/verified/sign-up/nice","/api/auth/reissue/token","/error")
                                                                                                          .permitAll()
                                                                                                          .anyRequest()
                                                                                                          .authenticated() )
                    .build();
    }
}
