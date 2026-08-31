package umonaz.omnibus.api.knock.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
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
import umonaz.omnibus.knock.exception.KnockAlreadyGrantedException;
import umonaz.omnibus.knock.exception.KnockExpiredException;
import umonaz.omnibus.knock.exception.KnockNotOwnedException;
import umonaz.omnibus.knock.exception.PaymentAlreadyUsedException;
import umonaz.omnibus.knock.exception.SelfKnockException;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.knock.projection.KnockEligibility;
import umonaz.omnibus.knock.projection.KnockNotification;
import umonaz.omnibus.knock.projection.KnockResult;
import umonaz.omnibus.knock.projection.VisitAccess;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.UserNotFoundException;

@DisplayName("KnockController")
class KnockControllerTest {

    private MockMvc mockMvc;
    private KnockFacade knockFacade;
    private UUID loginUserId;
    private UUID targetUserId;
    private UUID knockId;

    @BeforeEach
    void setUp() {
        knockFacade = mock(KnockFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new KnockController(knockFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
        knockId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String knockRequestBody(final String target) {
        return "{\"targetUserId\":\"" + target + "\"}";
    }

    private String paidKnockRequestBody(final String target, final String paymentId) {
        return "{\"targetUserId\":\"" + target + "\",\"paymentId\":\"" + paymentId + "\"}";
    }

    private KnockNotification notification(final UUID counterpartUserId, final LocalDateTime occurredAt) {
        return notification(counterpartUserId, occurredAt, null);
    }

    private KnockNotification notification(
            final UUID counterpartUserId, final LocalDateTime occurredAt, final LocalDateTime grantedAt) {
        return new KnockNotification(
                knockId,
                counterpartUserId,
                "홍길동",
                "APPLE-0042",
                "http://localhost:8808/api/asset/abc123",
                occurredAt,
                occurredAt.plusHours(24),
                grantedAt,
                Objects.isNull(grantedAt) ? null : grantedAt.plusHours(24));
    }

    @Nested
    @DisplayName("노크 가능 여부 조회")
    class CheckEligibility {

        @Test
        @DisplayName("무료 잔여와 오버레이 노출 가능 여부를 함께 내려준다")
        void respondsEligibility() throws Exception {
            given(knockFacade.checkEligibility(loginUserId, targetUserId)).willReturn(new KnockEligibility(true, true));

            mockMvc.perform(get("/api/knocks/eligibility").param("targetUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canKnockFreeToday").value(true))
                    .andExpect(jsonPath("$.data.canOpenOverlay").value(true));
        }

        @Test
        @DisplayName("본인 대상 조회는 KNOCK-001 로 막는다")
        void rejectsSelf() throws Exception {
            given(knockFacade.checkEligibility(any(), any())).willThrow(new SelfKnockException());

            mockMvc.perform(get("/api/knocks/eligibility").param("targetUserId", loginUserId.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-001"));
        }

        @Test
        @DisplayName("UUID 가 아닌 대상은 조회하지 않는다")
        void rejectsMalformedTarget() throws Exception {
            mockMvc.perform(get("/api/knocks/eligibility").param("targetUserId", "not-a-uuid"));

            verify(knockFacade, never()).checkEligibility(any(), any());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/knocks/eligibility").param("targetUserId", targetUserId.toString()));

            verifyNoInteractions(knockFacade);
        }
    }

    @Nested
    @DisplayName("노크 실행")
    class SendKnock {

        @Test
        @DisplayName("무료 노크는 만들어진 알림 ID 를 돌려준다")
        void respondsKnockId() throws Exception {
            given(knockFacade.knock(loginUserId, targetUserId, null))
                    .willReturn(new KnockResult(knockId, false, false));

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(knockRequestBody(targetUserId.toString())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.knockNotificationId").value(knockId.toString()))
                    .andExpect(jsonPath("$.data.requiresPayment").value(false))
                    .andExpect(jsonPath("$.data.blockedNoNotification").value(false));

            verify(knockFacade).knock(loginUserId, targetUserId, null);
        }

        @Test
        @DisplayName("무료를 다 썼으면 실패가 아니라 requiresPayment 로 알린다")
        void respondsPaymentRequired() throws Exception {
            given(knockFacade.knock(loginUserId, targetUserId, null)).willReturn(KnockResult.paymentRequired());

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(knockRequestBody(targetUserId.toString())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.requiresPayment").value(true))
                    .andExpect(jsonPath("$.data.knockNotificationId").doesNotExist());
        }

        @Test
        @DisplayName("결제 식별자를 그대로 유스케이스에 넘긴다")
        void passesPaymentId() throws Exception {
            given(knockFacade.knock(loginUserId, targetUserId, "pg_0001"))
                    .willReturn(new KnockResult(knockId, false, false));

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(paidKnockRequestBody(targetUserId.toString(), "pg_0001")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.knockNotificationId").value(knockId.toString()));

            verify(knockFacade).knock(loginUserId, targetUserId, "pg_0001");
        }

        @Test
        @DisplayName("남이 쓴 결제 식별자는 KNOCK-006 으로 막는다")
        void rejectsReusedPayment() throws Exception {
            given(knockFacade.knock(loginUserId, targetUserId, "pg_0001")).willThrow(new PaymentAlreadyUsedException());

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(paidKnockRequestBody(targetUserId.toString(), "pg_0001")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-006"));
        }

        @Test
        @DisplayName("본인 노크는 KNOCK-001 로 막는다")
        void rejectsSelfKnock() throws Exception {
            given(knockFacade.knock(any(), any(), isNull())).willThrow(new SelfKnockException());

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(knockRequestBody(loginUserId.toString())))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-001"));
        }

        @Test
        @DisplayName("없는 사용자는 USER-003 으로 막는다")
        void rejectsUnknownTarget() throws Exception {
            given(knockFacade.knock(loginUserId, targetUserId, null)).willThrow(new UserNotFoundException());

            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(knockRequestBody(targetUserId.toString())))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-003"));
        }

        @Test
        @DisplayName("UUID 가 아닌 대상은 노크하지 않는다")
        void rejectsMalformedTarget() throws Exception {
            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(knockRequestBody("not-a-uuid")))
                    .andExpect(status().isBadRequest());

            verify(knockFacade, never()).knock(any(), any(), any());
        }

        @Test
        @DisplayName("대상이 빠진 요청은 노크하지 않는다")
        void rejectsMissingTarget() throws Exception {
            mockMvc.perform(post("/api/knocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verify(knockFacade, never()).knock(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("알림 목록 조회")
    class FindNotifications {

        @Test
        @DisplayName("받은 노크를 노크한 사람 정보와 함께 내려준다")
        void respondsReceivedKnocks() throws Exception {
            given(knockFacade.findReceivedKnocks(loginUserId))
                    .willReturn(List.of(notification(targetUserId, LocalDateTime.of(2026, 8, 29, 10, 0))));

            mockMvc.perform(get("/api/knocks/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].knockNotificationId").value(knockId.toString()))
                    .andExpect(jsonPath("$.data[0].userId").value(targetUserId.toString()))
                    .andExpect(jsonPath("$.data[0].name").value("홍길동"))
                    .andExpect(jsonPath("$.data[0].occurredAt").value("2026-08-29T10:00:00"))
                    .andExpect(jsonPath("$.data[0].expiresAt").value("2026-08-30T10:00:00"));
        }

        @Test
        @DisplayName("아직 허가하지 않은 노크는 granted 가 false 이고 허가 시각이 비어 있다")
        void respondsNotGranted() throws Exception {
            given(knockFacade.findReceivedKnocks(loginUserId))
                    .willReturn(List.of(notification(targetUserId, LocalDateTime.of(2026, 8, 29, 10, 0))));

            mockMvc.perform(get("/api/knocks/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].granted").value(false))
                    .andExpect(jsonPath("$.data[0].grantedAt").value(nullValue()))
                    .andExpect(jsonPath("$.data[0].visitExpiresAt").value(nullValue()));
        }

        @Test
        @DisplayName("허가한 노크도 목록에 남고 허가 시각·방문 기한과 함께 내려간다")
        void respondsGranted() throws Exception {
            given(knockFacade.findReceivedKnocks(loginUserId))
                    .willReturn(List.of(notification(
                            targetUserId, LocalDateTime.of(2026, 8, 29, 10, 0), LocalDateTime.of(2026, 8, 29, 13, 0))));

            mockMvc.perform(get("/api/knocks/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].knockNotificationId").value(knockId.toString()))
                    .andExpect(jsonPath("$.data[0].granted").value(true))
                    .andExpect(jsonPath("$.data[0].grantedAt").value("2026-08-29T13:00:00"))
                    .andExpect(jsonPath("$.data[0].visitExpiresAt").value("2026-08-30T13:00:00"))
                    .andExpect(jsonPath("$.data[0].occurredAt").value("2026-08-29T10:00:00"))
                    .andExpect(jsonPath("$.data[0].expiresAt").value("2026-08-30T10:00:00"));
        }

        @Test
        @DisplayName("받은 노크가 없으면 빈 목록을 내려준다")
        void respondsEmptyList() throws Exception {
            given(knockFacade.findReceivedKnocks(loginUserId)).willReturn(List.of());

            mockMvc.perform(get("/api/knocks/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("방문 허가 알림도 같은 스키마로 내려준다")
        void respondsVisitGrants() throws Exception {
            given(knockFacade.findVisitGrants(loginUserId))
                    .willReturn(List.of(notification(targetUserId, LocalDateTime.of(2026, 8, 29, 12, 0))));

            mockMvc.perform(get("/api/knocks/granted"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].knockNotificationId").value(knockId.toString()))
                    .andExpect(jsonPath("$.data[0].occurredAt").value("2026-08-29T12:00:00"));
        }
    }

    @Nested
    @DisplayName("방문 허가")
    class GrantVisit {

        @Test
        @DisplayName("허가하면 방문하게 될 사람을 돌려준다")
        void respondsVisitor() throws Exception {
            given(knockFacade.grant(loginUserId, knockId))
                    .willReturn(notification(targetUserId, LocalDateTime.of(2026, 8, 29, 13, 0)));

            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", knockId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.userId").value(targetUserId.toString()))
                    .andExpect(jsonPath("$.data.expiresAt").value("2026-08-30T13:00:00"));
        }

        @Test
        @DisplayName("허가 직후 응답도 목록과 같은 허가 상태를 담는다")
        void respondsGrantedState() throws Exception {
            given(knockFacade.grant(loginUserId, knockId))
                    .willReturn(notification(
                            targetUserId, LocalDateTime.of(2026, 8, 29, 13, 0), LocalDateTime.of(2026, 8, 29, 13, 0)));

            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", knockId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.granted").value(true))
                    .andExpect(jsonPath("$.data.grantedAt").value("2026-08-29T13:00:00"))
                    .andExpect(jsonPath("$.data.visitExpiresAt").value("2026-08-30T13:00:00"));
        }

        @Test
        @DisplayName("기한이 지난 노크는 KNOCK-003 으로 막는다")
        void rejectsExpired() throws Exception {
            given(knockFacade.grant(loginUserId, knockId)).willThrow(new KnockExpiredException());

            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", knockId))
                    .andExpect(status().isGone())
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-003"));
        }

        @Test
        @DisplayName("이미 허가한 노크는 KNOCK-004 로 막는다")
        void rejectsAlreadyGranted() throws Exception {
            given(knockFacade.grant(loginUserId, knockId)).willThrow(new KnockAlreadyGrantedException());

            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", knockId))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-004"));
        }

        @Test
        @DisplayName("내 노크가 아니면 KNOCK-005 로 막는다")
        void rejectsNotOwned() throws Exception {
            given(knockFacade.grant(loginUserId, knockId)).willThrow(new KnockNotOwnedException());

            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", knockId))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error.errorCode").value("KNOCK-005"));
        }

        @Test
        @DisplayName("UUID 가 아닌 경로는 허가하지 않는다")
        void rejectsMalformedPath() throws Exception {
            mockMvc.perform(post("/api/knocks/{knockNotificationId}/grant", "not-a-uuid"));

            verify(knockFacade, never()).grant(any(), any());
        }
    }

    @Nested
    @DisplayName("알림 삭제")
    class DeleteNotification {

        @Test
        @DisplayName("경로의 알림을 로그인 사용자 쪽에서 지운다")
        void deletes() throws Exception {
            mockMvc.perform(delete("/api/knocks/{knockNotificationId}", knockId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(knockFacade).deleteNotification(loginUserId, knockId);
        }

        @Test
        @DisplayName("UUID 가 아닌 경로는 삭제하지 않는다")
        void rejectsMalformedPath() throws Exception {
            mockMvc.perform(delete("/api/knocks/{knockNotificationId}", "not-a-uuid"));

            verify(knockFacade, never()).deleteNotification(any(), any());
        }
    }

    @Nested
    @DisplayName("방문 가능 여부 조회")
    class CheckVisitAccess {

        @Test
        @DisplayName("남은 시간을 초로 내려준다")
        void respondsRemainingSeconds() throws Exception {
            given(knockFacade.checkVisitAccess(loginUserId, targetUserId)).willReturn(new VisitAccess(true, 3600L));

            mockMvc.perform(get("/api/knocks/visit-access").param("doorOwnerUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canVisit").value(true))
                    .andExpect(jsonPath("$.data.remainingSeconds").value(3600));
        }

        @Test
        @DisplayName("허가가 없으면 남은 시간은 0 이다")
        void respondsDenied() throws Exception {
            given(knockFacade.checkVisitAccess(loginUserId, targetUserId)).willReturn(new VisitAccess(false, 0L));

            mockMvc.perform(get("/api/knocks/visit-access").param("doorOwnerUserId", targetUserId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.canVisit").value(false))
                    .andExpect(jsonPath("$.data.remainingSeconds").value(0));
        }
    }
}
