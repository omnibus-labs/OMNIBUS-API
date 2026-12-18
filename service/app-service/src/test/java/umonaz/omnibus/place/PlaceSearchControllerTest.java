package umonaz.omnibus.place;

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

    private static PlaceSearchController validated(final PlaceSearchController controller) {
        final MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setProxyTargetClass(true);
        processor.afterPropertiesSet();
        return (PlaceSearchController) processor.postProcessAfterInitialization(controller, "placeSearchController");
    }

    private static PlaceView place() {
        return new PlaceView(
                "서울 서초구 반포대로 222",
                "서울 서초구 반포동 505",
                "서울성모장례식장",
                null,
                null,
                null,
                null,
                null,
                "127.00576775147866",
                "37.50235037210789");
    }

    @Test
    @DisplayName("장례식장 이름과 주소·좌표를 앱의 Place 모델로 내려준다")
    void respondsPlaceFields() throws Exception {
        given(placeSearchFacade.search(any(), any())).willReturn(List.of(place()));

        mockMvc.perform(get("/api/places/search").param("query", "서울성모병원"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].buildingName").value("서울성모장례식장"))
                .andExpect(jsonPath("$.data[0].roadAddress").value("서울 서초구 반포대로 222"))
                .andExpect(jsonPath("$.data[0].jibunAddress").value("서울 서초구 반포동 505"))
                .andExpect(jsonPath("$.data[0].x").value("127.00576775147866"))
                .andExpect(jsonPath("$.data[0].y").value("37.50235037210789"));
    }

    @Test
    @DisplayName("행정구역·도로명·건물번호 자리는 null 로 내려간다")
    void respondsNullRegionFields() throws Exception {
        given(placeSearchFacade.search(any(), any())).willReturn(List.of(place()));

        mockMvc.perform(get("/api/places/search").param("query", "서울성모병원"))
                .andExpect(jsonPath("$.data[0].sido").doesNotExist())
                .andExpect(jsonPath("$.data[0].sigungu").doesNotExist())
                .andExpect(jsonPath("$.data[0].dongmyun").doesNotExist())
                .andExpect(jsonPath("$.data[0].roadName").doesNotExist())
                .andExpect(jsonPath("$.data[0].buildingNumber").doesNotExist());
    }

    @Test
    @DisplayName("검색어가 공백뿐이어도 400 이 아니라 빈 배열을 내려준다")
    void respondsEmptyArrayForBlankQuery() throws Exception {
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

        mockMvc.perform(get("/api/places/search").param("query", "삼성서울병원"));

        verify(placeSearchFacade).search(loginUserId, "삼성서울병원");
    }

    @Test
    @DisplayName("카카오를 부를 수 없으면 503 PLACE-001 로 내려준다")
    void respondsServiceUnavailable() throws Exception {
        willThrow(new PlaceSearchUnavailableException())
                .given(placeSearchFacade)
                .search(any(), any());

        mockMvc.perform(get("/api/places/search").param("query", "삼성서울병원"))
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

        mockMvc.perform(get("/api/places/search").param("query", "삼성서울병원"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("PLACE-002"));
    }

    @Test
    @DisplayName("실패 응답에 카카오가 준 상태·본문을 싣지 않는다")
    void doesNotLeakUpstreamDetail() throws Exception {
        willThrow(new PlaceSearchUnavailableException())
                .given(placeSearchFacade)
                .search(any(), any());

        mockMvc.perform(get("/api/places/search").param("query", "삼성서울병원"))
                .andExpect(jsonPath("$.error.message").value(not(containsString("kakao"))))
                .andExpect(jsonPath("$.error.data").doesNotExist());
    }
}
