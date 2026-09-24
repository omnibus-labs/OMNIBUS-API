package umonaz.omnibus.api.usersearch.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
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
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.projection.UserSearchResult;
import umonaz.omnibus.users.facade.UserSearchFacade;

@DisplayName("UserSearchController")
class UserSearchControllerTest {

    private MockMvc mockMvc;
    private UserSearchFacade userSearchFacade;
    private UUID loginUserId;
    private UUID foundUserId;
    private UUID foundDoorId;

    @BeforeEach
    void setUp() {
        userSearchFacade = mock(UserSearchFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserSearchController(userSearchFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        foundUserId = UUID.randomUUID();
        foundDoorId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("실명·고유번호·프로필 이미지와 이동할 문 ID 를 함께 내려준다")
    void respondsSearchResults() throws Exception {
        given(userSearchFacade.search(loginUserId, "홍길동"))
                .willReturn(List.of(new UserSearchResult(
                        foundUserId, "홍길동", "APPLE-0042", "http://localhost:8808/api/asset/abc123", foundDoorId)));

        mockMvc.perform(get("/api/users/search").param("q", "홍길동"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(foundUserId.toString()))
                .andExpect(jsonPath("$.data[0].name").value("홍길동"))
                .andExpect(jsonPath("$.data[0].userCode").value("APPLE-0042"))
                .andExpect(jsonPath("$.data[0].profileImageUrl").value("http://localhost:8808/api/asset/abc123"))
                .andExpect(jsonPath("$.data[0].doorId").value(foundDoorId.toString()));
    }

    @Test
    @DisplayName("이름을 마스킹하지 않는다")
    void doesNotMaskName() throws Exception {
        // GET /api/users 는 이름을 안내 문구로 덮어쓴다. 검색은 실명을 그대로 내려준다.
        given(userSearchFacade.search(any(), any()))
                .willReturn(List.of(new UserSearchResult(foundUserId, "홍길동", "APPLE-0042", null, foundDoorId)));

        mockMvc.perform(get("/api/users/search").param("q", "홍길동"))
                .andExpect(jsonPath("$.data[0].name").value("홍길동"));
    }

    @Test
    @DisplayName("응답에 연락처는 넣지 않는다")
    void neverRespondsPhoneNumber() throws Exception {
        given(userSearchFacade.search(any(), any()))
                .willReturn(List.of(new UserSearchResult(foundUserId, "홍길동", "APPLE-0042", null, foundDoorId)));

        mockMvc.perform(get("/api/users/search").param("q", "01012345678"))
                .andExpect(jsonPath("$.data[0].phoneNumber").doesNotExist());
    }

    @Test
    @DisplayName("프로필 이미지를 설정하지 않았으면 null 로 내려준다")
    void respondsNullProfileImageUrl() throws Exception {
        given(userSearchFacade.search(any(), any()))
                .willReturn(List.of(new UserSearchResult(foundUserId, "홍길동", "APPLE-0042", null, foundDoorId)));

        mockMvc.perform(get("/api/users/search").param("q", "홍길동"))
                .andExpect(jsonPath("$.data[0].profileImageUrl").doesNotExist());
    }

    @Test
    @DisplayName("걸리는 사용자가 없으면 빈 배열을 내려준다")
    void respondsEmptyList() throws Exception {
        given(userSearchFacade.search(any(), any())).willReturn(List.of());

        mockMvc.perform(get("/api/users/search").param("q", "없는사람"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("로그인 사용자를 기준으로 검색한다")
    void searchesAsLoginUser() throws Exception {
        given(userSearchFacade.search(any(), any())).willReturn(List.of());

        mockMvc.perform(get("/api/users/search").param("q", "홍길동"));

        verify(userSearchFacade).search(loginUserId, "홍길동");
    }

    @Test
    @DisplayName("검색어가 없는 요청은 검색하지 않는다")
    void rejectsMissingKeyword() throws Exception {
        mockMvc.perform(get("/api/users/search")).andExpect(status().isBadRequest());

        verifyNoInteractions(userSearchFacade);
    }
}
