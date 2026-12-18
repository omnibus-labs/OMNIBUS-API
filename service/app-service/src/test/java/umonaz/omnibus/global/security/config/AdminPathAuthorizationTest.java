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

@SpringBootTest(classes = AdminPathAuthorizationTest.TestApp.class)
@AutoConfigureMockMvc
@DisplayName("SecurityConfig — 운영 조작 경로 인가")
class AdminPathAuthorizationTest {

    private static final String ADMIN_NEWS = "/api/admin/news";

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

        @Bean
        NiceAuthenticationProvider niceAuthenticationProvider() {
            return new NiceAuthenticationProvider(null, null);
        }
    }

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
