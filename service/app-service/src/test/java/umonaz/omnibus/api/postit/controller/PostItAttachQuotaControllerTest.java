package umonaz.omnibus.api.postit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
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
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.domain.projection.PostItAttachPurchase;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.facade.PostItAttachQuotaFacade;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("PostItAttachQuotaController — 포스트잇 일일 작성 한도")
class PostItAttachQuotaControllerTest {

    private MockMvc mockMvc;
    private PostItAttachQuotaFacade postItAttachQuotaFacade;
    private UUID loginUserId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        postItAttachQuotaFacade = mock(PostItAttachQuotaFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PostItAttachQuotaController(postItAttachQuotaFacade))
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

    private String purchaseBody(final String target, final String paymentId, final String productType) {
        return "{\"targetUserId\":\"" + target + "\",\"paymentId\":\"" + paymentId + "\",\"productType\":\""
                + productType + "\"}";
    }

    @Nested
    @DisplayName("작성 가능 여부 조회")
    class Eligibility {

        @Test
        @DisplayName("판정과 근거(인연·오늘 무료·크레딧)를 함께 내려준다")
        void respondsEligibility() throws Exception {
            given(postItAttachQuotaFacade.checkEligibility(loginUserId, targetUserId))
                    .willReturn(PostItAttachEligibility.of(false, false, 2));

            mockMvc.perform(get("/api/postIt/eligibility").param("targetUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canAttach").value(true))
                    .andExpect(jsonPath("$.data.inyeon").value(false))
                    .andExpect(jsonPath("$.data.freeRemainingToday").value(0))
                    .andExpect(jsonPath("$.data.paidCreditsRemaining").value(2));
        }

        @Test
        @DisplayName("자기 문이면 postIt-002(403)")
        void respondsForbiddenForOwnDoor() throws Exception {
            given(postItAttachQuotaFacade.checkEligibility(any(), any()))
                    .willThrow(new AttachOwnDoorForBiddenException());

            mockMvc.perform(get("/api/postIt/eligibility").param("targetUserId", loginUserId.toString()))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-002"));
        }

        @Test
        @DisplayName("대상이 없으면 400 이고 조회하지 않는다")
        void rejectsMissingTarget() throws Exception {
            mockMvc.perform(get("/api/postIt/eligibility")).andExpect(status().isBadRequest());

            verifyNoInteractions(postItAttachQuotaFacade);
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/postIt/eligibility").param("targetUserId", targetUserId.toString()));

            verifyNoInteractions(postItAttachQuotaFacade);
        }
    }

    @Nested
    @DisplayName("추가 작성 구매")
    class Purchase {

        @Test
        @DisplayName("적립 성공은 granted 와 이 문의 잔여 크레딧을 함께 내려준다")
        void respondsGranted() throws Exception {
            given(postItAttachQuotaFacade.purchaseExtraAttach(loginUserId, targetUserId, "mock_0001"))
                    .willReturn(PostItAttachPurchase.granted(1));

            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody(targetUserId.toString(), "mock_0001", "EXTRA_ATTACH")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.granted").value(true))
                    .andExpect(jsonPath("$.data.paidCreditsRemaining").value(1));

            verify(postItAttachQuotaFacade).purchaseExtraAttach(loginUserId, targetUserId, "mock_0001");
        }

        @Test
        @DisplayName("이미 쓴 결제 식별자는 postIt-009(409)")
        void respondsConflictForUsedPayment() throws Exception {
            given(postItAttachQuotaFacade.purchaseExtraAttach(any(), any(), any()))
                    .willThrow(new PostItPaymentAlreadyUsedException());

            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody(targetUserId.toString(), "mock_0001", "EXTRA_ATTACH")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-009"));
        }

        @Test
        @DisplayName("모르는 상품 종류는 400 이고 적립하지 않는다")
        void rejectsUnknownProductType() throws Exception {
            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody(targetUserId.toString(), "mock_0001", "OWNER_ONLY")))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postItAttachQuotaFacade);
        }

        @Test
        @DisplayName("상품 종류가 없으면 400 이고 적립하지 않는다")
        void rejectsMissingProductType() throws Exception {
            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetUserId\":\"" + targetUserId + "\",\"paymentId\":\"mock_0001\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postItAttachQuotaFacade);
        }

        @Test
        @DisplayName("요청 식별자가 없어도 통과한다 — 자격은 광고 리워드가 판정하고 식별자는 멱등 키일 뿐이다")
        void allowsMissingPaymentId() throws Exception {
            given(postItAttachQuotaFacade.purchaseExtraAttach(loginUserId, targetUserId, null))
                    .willReturn(PostItAttachPurchase.granted(1));

            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetUserId\":\"" + targetUserId + "\",\"productType\":\"EXTRA_ATTACH\"}"))
                    .andExpect(status().isOk());

            verify(postItAttachQuotaFacade).purchaseExtraAttach(loginUserId, targetUserId, null);
        }

        @Test
        @DisplayName("대상이 UUID 가 아니면 400 이고 적립하지 않는다")
        void rejectsMalformedTarget() throws Exception {
            mockMvc.perform(post("/api/postIt/purchase")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(purchaseBody("not-a-uuid", "mock_0001", "EXTRA_ATTACH")))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postItAttachQuotaFacade);
        }
    }
}
