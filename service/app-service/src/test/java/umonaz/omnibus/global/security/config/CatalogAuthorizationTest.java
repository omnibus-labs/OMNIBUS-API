package umonaz.omnibus.global.security.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.global.security.NiceAuthenticationProvider;

/**
 * 꾸미기 카탈로그 쓰기가 관리자에게만 열리는지 검증한다.
 *
 * <p>{@code DoorDecorationController}·{@code InteriorController} 는 {@code @LoginToken} 을 아예 받지 않아
 * 호출자가 누구인지 묻지 않는다. 그동안 {@code .anyRequest().authenticated()} 가 유일한 경계였으므로,
 * 가입한 아무나 {@code GET} 으로 id 를 훑어 전 사용자의 꾸미기 목록을 {@code deleteById} 로 지울 수 있었다.
 *
 * <p>인가 규칙은 선언형이라 단위 테스트로는 잡히지 않는다. 실제 필터 체인을 태워야 「{@code hasRole} 로
 * 잘못 쓰면 아무도 통과하지 못한다」 같은 실수가 드러난다.
 */
@SpringBootTest(classes = CatalogAuthorizationTest.TestApp.class)
@AutoConfigureMockMvc
@DisplayName("SecurityConfig — 꾸미기 카탈로그 인가")
class CatalogAuthorizationTest {

    private static final String DECORATION = "/api/doors/decoration";
    private static final String INTERIOR = "/api/interior";

    @Autowired
    private MockMvc mockMvc;

    private static Authentication userOf(final String authority) {
        final List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(authority));
        return NiceAuthenticationToken.of(authorities, UUID.randomUUID(), "refresh-token");
    }

    @Test
    @DisplayName("일반 사용자는 카탈로그를 조회할 수 있다")
    void userCanReadCatalog() throws Exception {
        mockMvc.perform(get(DECORATION).with(authentication(userOf("USER")))).andExpect(status().isOk());
        mockMvc.perform(get(INTERIOR).with(authentication(userOf("USER")))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("일반 사용자는 꾸미기 항목을 지울 수 없다")
    void userCannotDeleteDecoration() throws Exception {
        mockMvc.perform(delete(DECORATION + "/" + UUID.randomUUID()).with(authentication(userOf("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("일반 사용자는 꾸미기 항목을 만들거나 고칠 수 없다")
    void userCannotWriteDecoration() throws Exception {
        mockMvc.perform(post(DECORATION).with(authentication(userOf("USER")))).andExpect(status().isForbidden());
        mockMvc.perform(patch(DECORATION + "/" + UUID.randomUUID()).with(authentication(userOf("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("일반 사용자는 인테리어 카탈로그를 만들거나 고칠 수 없다")
    void userCannotWriteInterior() throws Exception {
        mockMvc.perform(post(INTERIOR).with(authentication(userOf("USER")))).andExpect(status().isForbidden());
        mockMvc.perform(post(INTERIOR + "/option/" + UUID.randomUUID()).with(authentication(userOf("USER"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch(INTERIOR + "/" + UUID.randomUUID()).with(authentication(userOf("USER"))))
                .andExpect(status().isForbidden());
    }

    /**
     * {@code Role.getAuthorities()} 는 {@code ROLE_} 접두사 없이 {@code "ADMIN"} 을 낸다.
     *
     * <p>이 검증이 없으면 {@code hasAuthority} 를 {@code hasRole} 로 바꿔 써도 「일반 사용자가 막힌다」는
     * 위 테스트들은 그대로 통과한다. 관리자까지 막혀 카탈로그를 아무도 고칠 수 없게 되는 것은 여기서만
     * 드러난다.
     */
    @Test
    @DisplayName("관리자는 꾸미기 항목을 지울 수 있다")
    void adminCanDeleteDecoration() throws Exception {
        mockMvc.perform(delete(DECORATION + "/" + UUID.randomUUID()).with(authentication(userOf("ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("관리자는 인테리어 카탈로그를 만들 수 있다")
    void adminCanWriteInterior() throws Exception {
        mockMvc.perform(post(INTERIOR).with(authentication(userOf("ADMIN")))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("로그인하지 않으면 조회도 막힌다")
    void anonymousCannotRead() throws Exception {
        mockMvc.perform(get(DECORATION)).andExpect(status().isUnauthorized());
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
    @Import({SecurityConfig.class, CatalogStubController.class})
    static class TestApp {

        /** {@code SecurityConfig.authenticationManager} 가 요구하는 협력자. 이 테스트는 인가만 본다. */
        @Bean
        NiceAuthenticationProvider niceAuthenticationProvider() {
            return new NiceAuthenticationProvider(null, null);
        }
    }

    /** 인가 규칙만 보는 스텁. 규칙을 통과하면 200, 막히면 401/403 이다. */
    @RestController
    static class CatalogStubController {

        @GetMapping({DECORATION, INTERIOR})
        void read() {}

        @PostMapping({DECORATION, INTERIOR, INTERIOR + "/option/{id}"})
        void create() {}

        @PatchMapping({DECORATION + "/{id}", INTERIOR + "/{id}"})
        void patch() {}

        @DeleteMapping(DECORATION + "/{id}")
        void remove() {}
    }
}
