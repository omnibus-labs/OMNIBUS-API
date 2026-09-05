package umonaz.omnibus.api.place.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.place.exception.PlaceSearchRateLimitExceededException;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.facade.PlaceSearchFacade;
import umonaz.omnibus.place.projection.PlaceView;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("PlaceSearchController")
class PlaceSearchControllerTest {

    private MockMvc mockMvc;
    private PlaceSearchFacade placeSearchFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        placeSearchFacade = mock(PlaceSearchFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(validated(new PlaceSearchController(placeSearchFacade)))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();

        final NiceAuthenticationToken authentication = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        final SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 컨트롤러를 실제 앱과 같은 검증 프록시로 감싼다.
     *
     * <p>{@code @Validated} 는 AOP 로 도는 규칙이라 {@code standaloneSetup} 이 만든 맨 객체에는 걸리지 않는다. 감싸지 않으면
     * {@code @Size} 를 지워도 이 테스트가 통과해, 「검증이 있다」가 아니라 「검증이 없어도 된다」를 고정하게 된다.
     *
     * <p>{@code proxyTargetClass} 를 켜는 이유는 CGLIB 로 클래스를 상속해야 {@code @RequestMapping} 이 프록시에 남기
     * 때문이다. 기본값인 JDK 프록시는 인터페이스만 남겨 MockMvc 가 경로를 찾지 못한다.
     */
    private static PlaceSearchController validated(final PlaceSearchController controller) {
        final MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setProxyTargetClass(true);
        processor.afterPropertiesSet();
        return (PlaceSearchController) processor.postProcessAfterInitialization(controller, "placeSearchController");
    }

    private static PlaceView place() {
        return new PlaceView(
                "서울 강남구 테헤란로 123",
                "서울 강남구 역삼동 648-23",
                "여삼빌딩",
                "역삼동",
                "테헤란로",
                "123",
                "서울",
                "강남구",
                "127.031393491745",
                "37.4995539438207");
    }

    @Test
    @DisplayName("앱의 Place 모델 필드를 그대로 내려준다")
    void respondsPlaceFields() throws Exception {
        given(placeSearchFacade.search(any(), any())).willReturn(List.of(place()));

        mockMvc.perform(get("/api/places/search").param("query", "테헤란로 123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].roadAddress").value("서울 강남구 테헤란로 123"))
                .andExpect(jsonPath("$.data[0].jibunAddress").value("서울 강남구 역삼동 648-23"))
                .andExpect(jsonPath("$.data[0].buildingName").value("여삼빌딩"))
                .andExpect(jsonPath("$.data[0].dongmyun").value("역삼동"))
                .andExpect(jsonPath("$.data[0].roadName").value("테헤란로"))
                .andExpect(jsonPath("$.data[0].buildingNumber").value("123"))
                .andExpect(jsonPath("$.data[0].sido").value("서울"))
                .andExpect(jsonPath("$.data[0].sigungu").value("강남구"))
                .andExpect(jsonPath("$.data[0].x").value("127.031393491745"))
                .andExpect(jsonPath("$.data[0].y").value("37.4995539438207"));
    }

    @Test
    @DisplayName("검색어가 공백뿐이어도 400 이 아니라 빈 배열을 내려준다")
    void respondsEmptyArrayForBlankQuery() throws Exception {
        // 검색창을 지우는 중인 상태이지 잘못된 요청이 아니다. 400 을 받으면 앱이 오류 문구를 띄워야 한다.
        given(placeSearchFacade.search(any(), any())).willReturn(List.of());

        mockMvc.perform(get("/api/places/search").param("query", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("query 파라미터가 없으면 400 이고 검색하지 않는다")
    void rejectsMissingQuery() throws Exception {
        mockMvc.perform(get("/api/places/search")).andExpect(status().isBadRequest());

        verifyNoInteractions(placeSearchFacade);
    }

    @Test
    @DisplayName("80자를 넘는 검색어는 400 이고 카카오까지 가지 않는다")
    void rejectsTooLongQuery() throws Exception {
        mockMvc.perform(get("/api/places/search").param("query", "가".repeat(81)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(placeSearchFacade);
    }

    @Test
    @DisplayName("로그인 사용자와 검색어를 그대로 넘긴다")
    void passesQueryThrough() throws Exception {
        given(placeSearchFacade.search(any(), any())).willReturn(List.of());

        mockMvc.perform(get("/api/places/search").param("query", "역삼동"));

        verify(placeSearchFacade).search(loginUserId, "역삼동");
    }

    @Test
    @DisplayName("카카오를 부를 수 없으면 503 PLACE-001 로 내려준다")
    void respondsServiceUnavailable() throws Exception {
        willThrow(new PlaceSearchUnavailableException())
                .given(placeSearchFacade)
                .search(any(), any());

        mockMvc.perform(get("/api/places/search").param("query", "테헤란로 123"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("PLACE-001"))
                .andExpect(jsonPath("$.error.message").value("주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요."));
    }

    @Test
    @DisplayName("분당 한도를 넘기면 429 PLACE-002 로 내려준다")
    void respondsTooManyRequests() throws Exception {
        willThrow(new PlaceSearchRateLimitExceededException())
                .given(placeSearchFacade)
                .search(any(), any());

        mockMvc.perform(get("/api/places/search").param("query", "테헤란로 123"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("PLACE-002"));
    }

    @Test
    @DisplayName("실패 응답에 카카오가 준 상태·본문을 싣지 않는다")
    void doesNotLeakUpstreamDetail() throws Exception {
        // 프록시가 위쪽 응답을 그대로 비추면 키가 잘못됐는지 할당량이 찼는지가 밖에서 읽힌다.
        willThrow(new PlaceSearchUnavailableException())
                .given(placeSearchFacade)
                .search(any(), any());

        mockMvc.perform(get("/api/places/search").param("query", "테헤란로 123"))
                .andExpect(jsonPath("$.error.message").value(not(containsString("kakao"))))
                .andExpect(jsonPath("$.error.data").doesNotExist());
    }
}
