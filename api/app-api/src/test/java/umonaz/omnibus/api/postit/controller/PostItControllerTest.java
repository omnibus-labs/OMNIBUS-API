package umonaz.omnibus.api.postit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import postit.fixture.PostItFixture;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.postit.exception.PostItNotFoundException;
import umonaz.omnibus.postit.service.PostItService;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@WebMvcTest(value = PostItController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
@DisplayName("PostItController")
class PostItControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostItService postitService;

    // @WebMvcTest 는 LoginTokenResolver 를 자동 등록하지 않는다. 등록하지 않으면 @LoginToken 파라미터가 null 로 들어온다.
    @TestConfiguration
    static class LoginTokenResolverConfig implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new LoginTokenResolver());
        }
    }

    // 조회 API 가 @LoginToken 으로 조회자를 받으므로, 인증 컨텍스트가 있어야 LoginTokenResolver 가 동작한다.
    @BeforeEach
    void setUpAuthentication() {
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), UUID.randomUUID(), "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("GET /api/postIt/{postItId} — 포스트잇 단건 조회")
    class FindPostIt {

        @Test
        @DisplayName("hiddenRanges 있는 포스트잇 조회 시 hiddenRanges, position, doorOwnerId, createdAt 포함 응답")
        void findPostIt_withHiddenRanges_returnsAllFields() throws Exception {
            PostIt postIt = PostItFixture.포스트잇_응답_예시_1.getPostIt();
            given(postitService.findPostIt(anyString(), any(UUID.class))).willReturn(postIt);

            mockMvc.perform(get("/api/postIt/{id}", postIt.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(postIt.getId().toString()))
                    .andExpect(jsonPath("$.data.doorOwnerId")
                            .value(postIt.getOwnerDoor().getId().toString()))
                    .andExpect(jsonPath("$.data.senderUserId")
                            .value(postIt.getAuthorUser().getId().toString()))
                    .andExpect(jsonPath("$.data.senderUserName")
                            .value(postIt.getAuthorUser().getName()))
                    .andExpect(jsonPath("$.data.content").value(postIt.getMessage()))
                    .andExpect(jsonPath("$.data.color").value(postIt.getColor().getValue()))
                    .andExpect(jsonPath("$.data.hiddenRanges").isArray())
                    .andExpect(jsonPath("$.data.hiddenRanges.length()").value(2))
                    .andExpect(jsonPath("$.data.hiddenRanges[0].start").value(0))
                    .andExpect(jsonPath("$.data.hiddenRanges[0].end").value(3))
                    .andExpect(jsonPath("$.data.position.dx").value(0.3))
                    .andExpect(jsonPath("$.data.position.dy").value(0.5));
        }

        @Test
        @DisplayName("hiddenRanges 없는 포스트잇 조회 시 hiddenRanges 빈 배열로 응답")
        void findPostIt_noHiddenRanges_returnsEmptyArray() throws Exception {
            PostIt postIt =
                    buildPostIt(List.of(), Position.builder().dx(0.1).dy(0.2).build());
            given(postitService.findPostIt(anyString(), any(UUID.class))).willReturn(postIt);

            mockMvc.perform(get("/api/postIt/{id}", postIt.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.hiddenRanges").isArray())
                    .andExpect(jsonPath("$.data.hiddenRanges.length()").value(0));
        }

        @Test
        @DisplayName("작성자 프로필 이미지가 없는 경우 senderUserProfileImageUrl null 응답")
        void findPostIt_noAuthorImage_returnsNullProfileImageUrl() throws Exception {
            PostIt postIt = buildPostIt(List.of(), null);
            given(postitService.findPostIt(anyString(), any(UUID.class))).willReturn(postIt);

            mockMvc.perform(get("/api/postIt/{id}", postIt.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.senderUserProfileImageUrl").isEmpty());
        }

        @Test
        @DisplayName("존재하지 않는 포스트잇 조회 시 400 반환")
        void findPostIt_notFound_returns400() throws Exception {
            given(postitService.findPostIt(anyString(), any(UUID.class)))
                    .willThrow(new PostItNotFoundException("존재하지 않는 포스트잇입니다."));

            mockMvc.perform(get("/api/postIt/{id}", UUID.randomUUID()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-001"));
        }

        @Test
        @DisplayName("hiddenRanges 여러 구간 조회 시 모든 구간 응답")
        void findPostIt_multipleHiddenRanges_returnsAllRanges() throws Exception {
            List<HiddenRange> ranges = List.of(
                    HiddenRange.builder().start(0).end(3).build(),
                    HiddenRange.builder().start(10).end(15).build(),
                    HiddenRange.builder().start(20).end(25).build());
            PostIt postIt =
                    buildPostIt(ranges, Position.builder().dx(0.5).dy(0.5).build());
            given(postitService.findPostIt(anyString(), any(UUID.class))).willReturn(postIt);

            mockMvc.perform(get("/api/postIt/{id}", postIt.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.hiddenRanges.length()").value(3))
                    .andExpect(jsonPath("$.data.hiddenRanges[2].start").value(20))
                    .andExpect(jsonPath("$.data.hiddenRanges[2].end").value(25));
        }
    }

    private PostIt buildPostIt(List<HiddenRange> hiddenRanges, Position position) {
        Door ownerDoor = Door.builder()
                .id(UUID.randomUUID())
                .user(Users.builder().id(UUID.randomUUID()).name("문주인").build())
                .build();

        return PostIt.builder()
                .id(UUID.randomUUID())
                .ownerDoor(ownerDoor)
                .authorUser(Users.builder().id(UUID.randomUUID()).name("작성자").build())
                .message("테스트 내용")
                .color(Color.PINK)
                .hiddenRanges(hiddenRanges)
                .position(position)
                .build();
    }
}
