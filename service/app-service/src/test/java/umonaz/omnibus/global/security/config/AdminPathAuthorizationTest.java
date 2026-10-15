package umonaz.omnibus.global.security.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.global.security.NiceAuthenticationProvider;

/**
 * {@code /api/admin/**} 이 관리자에게만 열리는지 검증한다.
 *
 * <p>운영 조작 경로를 컨트롤러 애노테이션이 아니라 경로 규칙 하나로 묶었다. 그 선택의 값어치는 「새 엔드포인트를
 * 더해도 규칙이 자동으로 덮는다」인데, 규칙 자체가 잘못 적히면 그 값어치가 통째로 사라진다. 인가 규칙은 선언형이라
 * 단위 테스트로는 잡히지 않고 실제 필터 체인을 태워야 드러난다.
 *
 * <p>여기서 막지 못하면 소식 관리 API 가 그대로 열린다 — 가입한 아무나 게시 전 공지를 읽고, 고치고, 앱 알림
 * 페이지에 임의의 웹뷰 링크를 배포할 수 있게 된다.
 *
 * <p>스텁 경로가 실제 컨트롤러와 다른 것을 일부러 섞어 둔다. 규칙이 {@code /api/admin} 아래를 <b>전부</b>
 * 덮는지 보는 것이지 지금 있는 엔드포인트 목록을 보는 것이 아니다.
 */
@SpringBootTest(classes = AdminPathAuthorizationTest.TestApp.class)
@AutoConfigureMockMvc
@DisplayName("SecurityConfig — 운영 조작 경로 인가")
class AdminPathAuthorizationTest {

    private static final String ADMIN_NEWS = "/api/admin/news";

    /** 아직 만들지 않은 운영 엔드포인트. 경로 규칙이라면 이것도 이미 막혀 있어야 한다. */
    private static final String ADMIN_FUTURE = "/api/admin/anything/else";

    @Autowired
    private MockMvc mockMvc;

    private static Authentication userOf(final String authority) {
        final List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(authority));
        return NiceAuthenticationToken.of(authorities, UUID.randomUUID(), "refresh-token");
    }

    @Test
    @DisplayName("일반 사용자는 게시 전 소식을 읽을 수 없다")
    void userCannotReadAdminNews() throws Exception {
        mockMvc.perform(get(ADMIN_NEWS).with(authentication(userOf("USER")))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("일반 사용자는 소식을 등록하거나 고칠 수 없다")
    void userCannotWriteAdminNews() throws Exception {
        mockMvc.perform(post(ADMIN_NEWS).with(authentication(userOf("USER")))).andExpect(status().isForbidden());
        mockMvc.perform(patch(ADMIN_NEWS + "/" + UUID.randomUUID()).with(authentication(userOf("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("아직 만들지 않은 운영 엔드포인트도 이미 막혀 있다 — 경로로 묶는 이유다")
    void userCannotReachFutureAdminEndpoint() throws Exception {
        mockMvc.perform(get(ADMIN_FUTURE).with(authentication(userOf("USER")))).andExpect(status().isForbidden());
    }

    /**
     * {@code Role.getAuthorities()} 는 {@code ROLE_} 접두사 없이 {@code "ADMIN"} 을 낸다.
     *
     * <p>이 검증이 없으면 {@code hasAuthority} 를 {@code hasRole} 로 바꿔 써도 「일반 사용자가 막힌다」는 위
     * 테스트들은 그대로 통과한다. 관리자까지 막혀 소식을 아무도 올릴 수 없게 되는 것은 여기서만 드러난다.
     */
    @Test
    @DisplayName("관리자는 소식을 등록할 수 있다")
    void adminCanWriteAdminNews() throws Exception {
        mockMvc.perform(post(ADMIN_NEWS).with(authentication(userOf("ADMIN")))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("로그인하지 않으면 401 이다")
    void anonymousIsUnauthorized() throws Exception {
        mockMvc.perform(get(ADMIN_NEWS)).andExpect(status().isUnauthorized());
    }

    /**
     * 컴포넌트 스캔을 켜지 않는다.
     *
     * <p>{@code SecurityConfig} 와 같은 패키지에 {@code RedisSessionConfig} 가 있어, 스캔을 켜면 이 테스트가
     * Redis 를 요구하게 된다. 인가 규칙만 보는 테스트에 저장소를 끌어들일 이유가 없다.
     */
    @SpringBootConfiguration
    @EnableAutoConfiguration(
            exclude = {
                RedisAutoConfiguration.class,
                RedisRepositoriesAutoConfiguration.class,
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JpaRepositoriesAutoConfiguration.class,
                FlywayAutoConfiguration.class
            })
    @Import({SecurityConfig.class, AdminStubController.class})
    static class TestApp {

        /** {@code SecurityConfig.authenticationManager} 가 요구하는 협력자. 이 테스트는 인가만 본다. */
        @Bean
        NiceAuthenticationProvider niceAuthenticationProvider() {
            return new NiceAuthenticationProvider(null, null);
        }
    }

    /** 인가 규칙만 보는 스텁. 규칙을 통과하면 200, 막히면 401/403 이다. */
    @RestController
    static class AdminStubController {

        @GetMapping({ADMIN_NEWS, ADMIN_FUTURE})
        void read() {}

        @PostMapping(ADMIN_NEWS)
        void create() {}

        @PatchMapping(ADMIN_NEWS + "/{id}")
        void patch() {}
    }
}
