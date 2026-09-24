package umonaz.omnibus.api.postit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.facade.OwnerOnlyEntitlementFacade;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("PostItOwnerOnlyController — 「문 주인에게만 공개」 유료 권한")
class PostItOwnerOnlyControllerTest {

    private MockMvc mockMvc;
    private OwnerOnlyEntitlementFacade ownerOnlyEntitlementFacade;
    private UUID loginUserId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        ownerOnlyEntitlementFacade = mock(OwnerOnlyEntitlementFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PostItOwnerOnlyController(ownerOnlyEntitlementFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String purchaseBody(final String paymentId) {
        return "{\"paymentId\":\"" + paymentId + "\"}";
    }

    @Nested
    @DisplayName("권한 구매")
    class Purchase {

        @Test
        @DisplayName("적립 성공은 granted 와 잔여 횟수를 함께 내려준다")
        void respondsGranted() throws Exception {
            given(ownerOnlyEntitlementFacade.purchase(loginUserId, "mock_0001"))
                    .willReturn(OwnerOnlyPurchase.granted(1));

            mockMvc.perform(post("/api/postIt/owner-only/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody("mock_0001")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.granted").value(true))
                    .andExpect(jsonPath("$.data.remainingCredits").value(1));

            verify(ownerOnlyEntitlementFacade).purchase(loginUserId, "mock_0001");
        }

        @Test
        @DisplayName("같은 결제 식별자의 재시도는 granted=false 로 돌아온다")
        void respondsAlreadyGranted() throws Exception {
            given(ownerOnlyEntitlementFacade.purchase(loginUserId, "mock_0001"))
                    .willReturn(OwnerOnlyPurchase.alreadyGranted(1));

            mockMvc.perform(post("/api/postIt/owner-only/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody("mock_0001")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.granted").value(false))
                    .andExpect(jsonPath("$.data.remainingCredits").value(1));
        }

        @Test
        @DisplayName("남이 쓴 결제 식별자는 postIt-009(409)로 돌려보낸다")
        void respondsConflictForForeignPayment() throws Exception {
            given(ownerOnlyEntitlementFacade.purchase(any(), any())).willThrow(new PostItPaymentAlreadyUsedException());

            mockMvc.perform(post("/api/postIt/owner-only/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody("mock_0001")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-009"));
        }

        @Test
        @DisplayName("요청 식별자가 없어도 통과한다 — 자격은 광고 리워드가 판정하고 식별자는 멱등 키일 뿐이다")
        void allowsMissingPaymentId() throws Exception {
            given(ownerOnlyEntitlementFacade.purchase(loginUserId, null)).willReturn(OwnerOnlyPurchase.granted(1));

            mockMvc.perform(post("/api/postIt/owner-only/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk());

            verify(ownerOnlyEntitlementFacade).purchase(loginUserId, null);
        }

        @Test
        @DisplayName("미인증 요청은 적립하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(post("/api/postIt/owner-only/purchase")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(purchaseBody("mock_0001")));

            verifyNoInteractions(ownerOnlyEntitlementFacade);
        }
    }

    @Nested
    @DisplayName("작성 가능 여부 조회")
    class Eligibility {

        @Test
        @DisplayName("판정과 근거(인연·유료 권한)를 함께 내려준다")
        void respondsEligibility() throws Exception {
            given(ownerOnlyEntitlementFacade.checkEligibility(loginUserId, targetUserId))
                    .willReturn(OwnerOnlyEligibility.of(false, true, 2));

            mockMvc.perform(get("/api/postIt/owner-only/eligibility").param("targetUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canWriteOwnerOnly").value(true))
                    .andExpect(jsonPath("$.data.inyeon").value(false))
                    .andExpect(jsonPath("$.data.entitled").value(true))
                    .andExpect(jsonPath("$.data.remainingCredits").value(2));
        }

        @Test
        @DisplayName("인연이면 잔여가 0 이어도 작성 가능으로 내려준다")
        void inyeonIsFree() throws Exception {
            given(ownerOnlyEntitlementFacade.checkEligibility(loginUserId, targetUserId))
                    .willReturn(OwnerOnlyEligibility.of(true, false, 0));

            mockMvc.perform(get("/api/postIt/owner-only/eligibility").param("targetUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canWriteOwnerOnly").value(true))
                    .andExpect(jsonPath("$.data.inyeon").value(true))
                    .andExpect(jsonPath("$.data.entitled").value(false));
        }

        @Test
        @DisplayName("UUID 가 아닌 대상은 조회하지 않는다")
        void rejectsMalformedTarget() throws Exception {
            mockMvc.perform(get("/api/postIt/owner-only/eligibility").param("targetUserId", "not-a-uuid"));

            verify(ownerOnlyEntitlementFacade, never()).checkEligibility(any(), any());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/postIt/owner-only/eligibility").param("targetUserId", targetUserId.toString()));

            verifyNoInteractions(ownerOnlyEntitlementFacade);
        }
    }
}
