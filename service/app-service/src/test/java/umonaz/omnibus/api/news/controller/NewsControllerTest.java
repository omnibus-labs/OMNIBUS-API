package umonaz.omnibus.api.news.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.news.exception.NewsNotFoundException;
import umonaz.omnibus.news.facade.NewsFacade;
import umonaz.omnibus.news.projection.NewsDetail;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("NewsController")
class NewsControllerTest {

    private static final LocalDateTime PUBLISHED_AT = LocalDateTime.of(2026, 9, 17, 10, 0);

    private MockMvc mockMvc;
    private NewsFacade newsFacade;
    private UUID loginUserId;
    private UUID newsId;

    @BeforeEach
    void setUp() {
        newsFacade = mock(NewsFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(validated(new NewsController(newsFacade)))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        newsId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 컨트롤러 클래스의 {@code @Validated} 를 실제로 태운다.
     *
     * <p>{@code @Validated} 는 AOP 프록시로 동작한다. {@code standaloneSetup} 이 받는 맨 객체에는 프록시가 없어
     * {@code @RequestParam} 의 {@code @Min}·{@code @Max} 가 아예 실행되지 않는다. 프록시를 씌우지 않으면 검증
     * 애노테이션을 지워도 테스트가 통과해, 「검증이 있다」가 아니라 「없어도 된다」를 고정하게 된다.
     *
     * <p>{@code proxyTargetClass} 를 켜는 것은 JDK 프록시면 인터페이스만 남아 {@code @RequestMapping} 을 잃기
     * 때문이다.
     */
    private static NewsController validated(final NewsController controller) {
        final MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setProxyTargetClass(true);
        processor.afterPropertiesSet();
        return (NewsController) processor.postProcessAfterInitialization(controller, "newsController");
    }

    @Nested
    @DisplayName("소식 목록 조회")
    class FindNews {

        @Test
        @DisplayName("제목·게시 시각·읽음과 미읽음 수를 함께 내려준다")
        void respondsNews() throws Exception {
            given(newsFacade.findPublished(eq(loginUserId), any(Pageable.class)))
                    .willReturn(new PageImpl<>(
                            List.of(new NewsSummary(newsId, "9월 안내", NewsContentType.NATIVE, PUBLISHED_AT, null)),
                            PageRequest.of(0, 20),
                            1));
            given(newsFacade.countUnread(loginUserId)).willReturn(2L);

            mockMvc.perform(get("/api/news"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.news[0].newsId").value(newsId.toString()))
                    .andExpect(jsonPath("$.data.news[0].title").value("9월 안내"))
                    .andExpect(jsonPath("$.data.news[0].contentType").value("NATIVE"))
                    .andExpect(jsonPath("$.data.news[0].publishedAt").value("2026-09-17T10:00:00+09:00"))
                    .andExpect(jsonPath("$.data.news[0].read").value(false))
                    .andExpect(jsonPath("$.data.pagination.unreadCount").value(2));
        }

        @Test
        @DisplayName("목록에는 본문도 링크도 싣지 않는다 — 상세를 열지 않은 사용자에게 웹뷰 주소가 미리 나가지 않게")
        void omitsContentInList() throws Exception {
            given(newsFacade.findPublished(eq(loginUserId), any(Pageable.class)))
                    .willReturn(new PageImpl<>(
                            List.of(new NewsSummary(
                                    newsId, "9월 안내", NewsContentType.WEBVIEW, PUBLISHED_AT, PUBLISHED_AT)),
                            PageRequest.of(0, 20),
                            1));

            mockMvc.perform(get("/api/news"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.news[0].body").doesNotExist())
                    .andExpect(jsonPath("$.data.news[0].linkUrl").doesNotExist())
                    .andExpect(jsonPath("$.data.news[0].read").value(true));
        }

        @Test
        @DisplayName("한 번에 100건을 넘겨 달라는 요청은 조회하지 않는다")
        void rejectsOversizedPage() throws Exception {
            mockMvc.perform(get("/api/news").param("pageSize", "1000"));

            verify(newsFacade, never()).findPublished(any(), any());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/news"));

            verify(newsFacade, never()).findPublished(any(), any());
        }
    }

    @Nested
    @DisplayName("소식 상세 조회")
    class FindDetail {

        @Test
        @DisplayName("NATIVE 는 본문만 내려준다")
        void respondsNativeDetail() throws Exception {
            given(newsFacade.findPublishedDetail(newsId))
                    .willReturn(new NewsDetail(newsId, "9월 안내", NewsContentType.NATIVE, "본문입니다", null, PUBLISHED_AT));

            mockMvc.perform(get("/api/news/" + newsId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.body").value("본문입니다"))
                    .andExpect(jsonPath("$.data.linkUrl").doesNotExist());
        }

        @Test
        @DisplayName("WEBVIEW 는 링크만 내려준다")
        void respondsWebviewDetail() throws Exception {
            given(newsFacade.findPublishedDetail(newsId))
                    .willReturn(new NewsDetail(
                            newsId, "9월 안내", NewsContentType.WEBVIEW, null, "https://example.com/news", PUBLISHED_AT));

            mockMvc.perform(get("/api/news/" + newsId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.linkUrl").value("https://example.com/news"))
                    .andExpect(jsonPath("$.data.body").doesNotExist());
        }

        @Test
        @DisplayName("게시 전 소식은 없는 소식과 같은 NEWS-001 이다")
        void respondsNotFound() throws Exception {
            given(newsFacade.findPublishedDetail(any())).willThrow(new NewsNotFoundException());

            mockMvc.perform(get("/api/news/" + newsId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("NEWS-001"));
        }

        @Test
        @DisplayName("상세 조회 자체는 읽음 처리를 하지 않는다")
        void doesNotMarkRead() throws Exception {
            given(newsFacade.findPublishedDetail(newsId))
                    .willReturn(new NewsDetail(newsId, "9월 안내", NewsContentType.NATIVE, "본문", null, PUBLISHED_AT));

            mockMvc.perform(get("/api/news/" + newsId)).andExpect(status().isOk());

            verify(newsFacade, never()).markRead(any(), any());
        }
    }

    @Nested
    @DisplayName("읽음·삭제")
    class ReadAndDismiss {

        @Test
        @DisplayName("일괄 읽음은 로그인 사용자 기준으로 처리한다")
        void readsAll() throws Exception {
            mockMvc.perform(post("/api/news/read-all")).andExpect(status().isOk());

            verify(newsFacade).markAllRead(loginUserId);
        }

        @Test
        @DisplayName("개별 읽음은 로그인 사용자와 소식 ID 로 처리한다")
        void readsOne() throws Exception {
            mockMvc.perform(post("/api/news/" + newsId + "/read")).andExpect(status().isOk());

            verify(newsFacade).markRead(loginUserId, newsId);
        }

        @Test
        @DisplayName("삭제는 내 알림함에서만 지운다")
        void dismisses() throws Exception {
            mockMvc.perform(delete("/api/news/" + newsId + "/dismiss")).andExpect(status().isOk());

            verify(newsFacade).dismiss(loginUserId, newsId);
        }

        @Test
        @DisplayName("게시 전 소식은 읽음·삭제도 NEWS-001 이다")
        void rejectsUnpublished() throws Exception {
            willThrow(new NewsNotFoundException()).given(newsFacade).markRead(any(), any());

            mockMvc.perform(post("/api/news/" + newsId + "/read"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error.errorCode").value("NEWS-001"));
        }

        @Test
        @DisplayName("UUID 가 아닌 소식 ID 는 처리하지 않는다")
        void rejectsMalformedId() throws Exception {
            mockMvc.perform(post("/api/news/not-a-uuid/read"));

            verify(newsFacade, never()).markRead(any(), any());
        }
    }

    @Test
    @DisplayName("미읽음 수는 뱃지에 쓰는 값 하나를 내려준다")
    void respondsUnreadCount() throws Exception {
        given(newsFacade.countUnread(loginUserId)).willReturn(4L);

        mockMvc.perform(get("/api/news/unread-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(4));
    }
}
