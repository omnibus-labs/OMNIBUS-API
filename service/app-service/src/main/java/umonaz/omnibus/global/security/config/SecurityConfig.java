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

    /** 로드밸런서가 부르는 생존 확인. 인증을 걸 수 없는 유일한 actuator 경로다. */
    private static final String ACTUATOR_HEALTH = "/actuator/health";

    /** 그 외 actuator 전부. 설정값·힙덤프·스레드덤프가 여기 걸린다. */
    private static final String ACTUATOR_ALL = "/actuator/**";

    /**
     * AdMob 보상형 광고 서버 사이드 검증(SSV) 콜백.
     *
     * <p>Google 서버가 부르는 경로라 로그인 토큰을 붙일 수 없다. 인증은 요청에 실린 서명이 대신한다 —
     * 컨트롤러가 Google 공개키로 ECDSA 검증을 하고, 통과하지 못한 요청은 아무것도 하지 않는다.
     *
     * <p>여기서 열어 주는 것은 <b>이 경로 하나뿐</b>이고, 그 뒤에서 일어나는 일은 「Google 이 서명한 사실을
     * 기록한다」가 전부다. 기록은 전단지 삭제를 <i>허용</i>하는 쪽으로만 쓰이며, 검증에 실패한 요청은 행조차
     * 남기지 않는다. 인증 없이 열린 경로가 남길 수 있는 흔적을 그렇게 묶어 둔다.
     */
    private static final String ADMOB_SSV = "/api/admob/rewarded/ssv";

    /**
     * 관리자 권한 문자열.
     *
     * <p>{@code Role.getAuthorities()} 가 {@code ROLE_} 접두사 없이 {@code "ADMIN"} 을 그대로 내므로
     * {@code hasRole} 이 아니라 {@code hasAuthority} 로 비교한다. {@code hasRole("ADMIN")} 은
     * {@code ROLE_ADMIN} 을 찾으므로 여기서는 아무에게도 맞지 않는다.
     */
    private static final String ADMIN = "ADMIN";

    /**
     * 꾸미기 카탈로그 경로.
     *
     * <p>문 장식과 인테리어는 시더가 넣는 서비스 공용 자산이다. 사용자가 고르는 목록이지 사용자가 만드는
     * 데이터가 아니라, 쓰기는 운영 조작이고 읽기만 일반 사용자의 것이다.
     */
    private static final String[] CATALOG_PATHS = {
        "/api/doors/decoration", "/api/doors/decoration/**", "/api/interior", "/api/interior/**"
    };

    /**
     * 운영 조작 경로.
     *
     * <p>경로 하나로 묶는 것은 컨트롤러마다 애노테이션을 다는 방식이 「빠뜨리면 조용히 열린다」이기 때문이다.
     * 여기서 묶어 두면 {@code /api/admin} 아래에 엔드포인트가 하나 더 생겨도 규칙이 자동으로 덮는다.
     * 꾸미기 카탈로그 쓰기({@link #CATALOG_PATHS})와 같은 판단이다.
     */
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
                        // 살아 있는지만 답한다. show-details 기본값이 never 라 본문은 {"status":"UP"} 뿐이다.
                        // 로드밸런서·헬스체크는 세션을 들고 오지 않으므로 인증을 걸 수 없다.
                        .requestMatchers(ACTUATOR_HEALTH)
                        .permitAll()
                        // Google 서버가 부르는 SSV 콜백. 토큰을 붙일 수 없어 서명이 인증을 대신한다.
                        .requestMatchers(HttpMethod.GET, ADMOB_SSV)
                        .permitAll()
                        // 나머지 actuator 는 HTTP 로 열지 않는다.
                        //
                        // authenticated() 로 두면 「로그인한 사용자」가 곧 「전 설정값 열람 권한」이 된다.
                        // 이 서비스는 누구나 본인인증만 하면 가입되고 코드베이스에 권한 등급이 없어,
                        // /actuator/env 와 /actuator/heapdump 로 DB 비밀번호·NICE client-secret·
                        // CI/DI pepper 키가 그대로 나간다.
                        //
                        // 노출 목록(management.endpoints.web.exposure.include)으로 막지 않는 이유는
                        // 그 값이 배포 시 주입되는 application.yml 에 있어 이 저장소가 보증할 수 없기
                        // 때문이다. 여기서 닫으면 그 파일이 무엇이든 결과가 같다.
                        //
                        // 운영 중 지표가 필요하면 컨테이너 안에서 보거나 management.server.port 로
                        // 외부에 뜨지 않는 별도 포트에 올린다. 그때 이 규칙은 그대로 두면 된다.
                        .requestMatchers(ACTUATOR_ALL)
                        .denyAll()
                        // 꾸미기 카탈로그는 읽기만 열어 둔다.
                        //
                        // 조회는 앱이 「무엇을 고를 수 있는가」를 그리는 데 필요하므로 로그인한 사용자면 볼 수 있다.
                        // 쓰기는 다르다. DoorDecorationController·InteriorController 는 @LoginToken 을 아예
                        // 받지 않아 호출자가 누구인지 묻지 않고, 삭제는 deleteById 하드 딜리트다. 즉 지금까지는
                        // 가입한 아무나 GET 으로 id 를 훑어 전 사용자의 꾸미기 목록을 지울 수 있었다.
                        //
                        // 컨트롤러마다 애노테이션을 다는 대신 여기서 경로로 묶는다. 두 컨트롤러에 쓰기
                        // 엔드포인트가 하나 더 생겨도 규칙이 자동으로 덮으므로, 새 메서드에 애노테이션을
                        // 빠뜨려 조용히 열리는 일이 없다.
                        // 운영 조작은 경로째로 ADMIN 에게만 연다. 소식(news) 관리가 여기 걸린다.
                        //
                        // 게시 전 공지를 읽고 고치고 올리는 조작이라, 가입한 아무나 부를 수 있으면 아직 공개하지
                        // 않은 공지가 새고 앱 알림 페이지에 임의의 웹뷰 링크를 배포할 수 있게 된다.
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
