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

        @Bean
        NiceAuthenticationProvider niceAuthenticationProvider() {
            return new NiceAuthenticationProvider(null, null);
        }
    }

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
