package umonaz.omnibus.api.news.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.news.exception.NewsInvalidLinkException;
import umonaz.omnibus.news.exception.NewsNotFoundException;
import umonaz.omnibus.news.facade.NewsAdminFacade;
import umonaz.omnibus.news.projection.NewsDetail;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.constant.NewsContentType;

/**
 * 운영자용 소식 관리 API.
 *
 * <p>권한 검사는 여기서 보지 않는다. {@code /api/admin/**} 경로 전체를 필터 체인에서 ADMIN 으로 묶었고,
 * 그 규칙은 {@code AdminPathAuthorizationTest} 가 실제 체인을 태워 검증한다. 이 테스트는 규칙을 통과한
 * 요청이 어떻게 처리되는지만 본다.
 */
@DisplayName("NewsAdminController")
class NewsAdminControllerTest {

    private static final LocalDateTime PUBLISHED_AT = LocalDateTime.of(2026, 9, 17, 10, 0);

    private MockMvc mockMvc;
    private NewsAdminFacade newsAdminFacade;
    private UUID newsId;

    @BeforeEach
    void setUp() {
        newsAdminFacade = mock(NewsAdminFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(validated(new NewsAdminController(newsAdminFacade)))
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        newsId = UUID.randomUUID();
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
    private static NewsAdminController validated(final NewsAdminController controller) {
        final MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setProxyTargetClass(true);
        processor.afterPropertiesSet();
        return (NewsAdminController) processor.postProcessAfterInitialization(controller, "newsAdminController");
    }

    private NewsDetail draft() {
        return new NewsDetail(newsId, "9월 안내", NewsContentType.NATIVE, "본문", null, null);
    }

    private NewsDetail published() {
        return new NewsDetail(newsId, "9월 안내", NewsContentType.NATIVE, "본문", null, PUBLISHED_AT);
    }

    @Test
    @DisplayName("목록은 초안까지 내려주고 미읽음 수는 붙이지 않는다")
    void respondsAllNewsWithoutUnreadCount() throws Exception {
        given(newsAdminFacade.findAll(any(Pageable.class)))
                .willReturn(new PageImpl<>(
                        List.of(new NewsSummary(newsId, "초안", NewsContentType.NATIVE, null, null)),
                        PageRequest.of(0, 20),
                        1));

        mockMvc.perform(get("/api/admin/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.news[0].title").value("초안"))
                .andExpect(jsonPath("$.data.news[0].publishedAt").doesNotExist())
                .andExpect(jsonPath("$.data.pagination.unreadCount").doesNotExist());
    }

    @Test
    @DisplayName("등록하면 초안으로 남는다 — 게시 시각이 없다")
    void createsDraft() throws Exception {
        given(newsAdminFacade.create(NewsContentType.NATIVE, "9월 안내", "본문", null))
                .willReturn(draft());

        mockMvc.perform(post("/api/admin/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contentType\":\"NATIVE\",\"title\":\"9월 안내\",\"body\":\"본문\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.newsId").value(newsId.toString()))
                .andExpect(jsonPath("$.data.publishedAt").doesNotExist());
    }

    @Test
    @DisplayName("웹뷰로 열 수 없는 주소는 NEWS-003 으로 막는다")
    void rejectsDangerousLink() throws Exception {
        given(newsAdminFacade.create(any(), any(), any(), any())).willThrow(new NewsInvalidLinkException());

        mockMvc.perform(
                        post("/api/admin/news")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"contentType\":\"WEBVIEW\",\"title\":\"9월 안내\",\"linkUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("NEWS-003"));
    }

    @Test
    @DisplayName("수정은 내용을 통째로 넘긴다 — 보내지 않은 필드는 비워진다")
    void replacesContent() throws Exception {
        given(newsAdminFacade.replaceContent(newsId, NewsContentType.NATIVE, "9월 안내(수정)", "새 본문", null))
                .willReturn(published());

        mockMvc.perform(patch("/api/admin/news/" + newsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contentType\":\"NATIVE\",\"title\":\"9월 안내(수정)\",\"body\":\"새 본문\"}"))
                .andExpect(status().isOk());

        verify(newsAdminFacade).replaceContent(newsId, NewsContentType.NATIVE, "9월 안내(수정)", "새 본문", null);
    }

    @Test
    @DisplayName("게시하면 게시 시각이 붙는다")
    void publishes() throws Exception {
        given(newsAdminFacade.publish(newsId)).willReturn(published());

        mockMvc.perform(post("/api/admin/news/" + newsId + "/publish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedAt").value("2026-09-17T10:00:00+09:00"));
    }

    @Test
    @DisplayName("게시를 내리면 게시 시각이 사라진다")
    void unpublishes() throws Exception {
        given(newsAdminFacade.unpublish(newsId)).willReturn(draft());

        mockMvc.perform(post("/api/admin/news/" + newsId + "/unpublish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedAt").doesNotExist());
    }

    @Test
    @DisplayName("없는 소식은 NEWS-001 이다")
    void respondsNotFound() throws Exception {
        given(newsAdminFacade.publish(any())).willThrow(new NewsNotFoundException());

        mockMvc.perform(post("/api/admin/news/" + newsId + "/publish"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.errorCode").value("NEWS-001"));
    }

    @Test
    @DisplayName("한 번에 100건을 넘겨 달라는 요청은 조회하지 않는다")
    void rejectsOversizedPage() throws Exception {
        mockMvc.perform(get("/api/admin/news").param("pageSize", "1000"));

        verify(newsAdminFacade, never()).findAll(any());
    }

    @Test
    @DisplayName("UUID 가 아닌 소식 ID 는 처리하지 않는다")
    void rejectsMalformedId() throws Exception {
        mockMvc.perform(post("/api/admin/news/not-a-uuid/publish"));

        verify(newsAdminFacade, never()).publish(any());
    }
}
