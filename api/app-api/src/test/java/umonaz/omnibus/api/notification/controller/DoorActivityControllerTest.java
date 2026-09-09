package umonaz.omnibus.api.notification.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
import umonaz.omnibus.notification.exception.DoorActivityNotFoundException;
import umonaz.omnibus.notification.facade.DoorActivityFacade;
import umonaz.omnibus.notification.projection.DoorActivity;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.utils.KstTime;

@DisplayName("DoorActivityController")
class DoorActivityControllerTest {

    private MockMvc mockMvc;
    private DoorActivityFacade doorActivityFacade;
    private UUID loginUserId;
    private UUID actorUserId;
    private UUID notificationId;

    @BeforeEach
    void setUp() {
        doorActivityFacade = mock(DoorActivityFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(validated(new DoorActivityController(doorActivityFacade)))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        actorUserId = UUID.randomUUID();
        notificationId = UUID.randomUUID();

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
    private static DoorActivityController validated(final DoorActivityController controller) {
        final MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setProxyTargetClass(true);
        processor.afterPropertiesSet();
        return (DoorActivityController) processor.postProcessAfterInitialization(controller, "doorActivityController");
    }

    private DoorActivity activity(final DoorActivityType activityType, final UUID relatedEntityId) {
        return new DoorActivity(
                notificationId,
                actorUserId,
                "홍길동",
                "APPLE-0042",
                "http://localhost:8808/api/asset/abc123",
                activityType,
                relatedEntityId,
                Timestamp.valueOf(LocalDateTime.of(2026, 9, 16, 10, 0)),
                false);
    }

    @Nested
    @DisplayName("문 활동 알림 목록 조회")
    class FindReceived {

        @Test
        @DisplayName("알림과 미읽음 수를 함께 내려준다")
        void respondsActivities() throws Exception {
            UUID postItId = UUID.randomUUID();
            given(doorActivityFacade.findReceived(eq(loginUserId), any(Pageable.class)))
                    .willReturn(new PageImpl<>(
                            List.of(activity(DoorActivityType.NEW_POSTIT, postItId)), PageRequest.of(0, 20), 1));
            given(doorActivityFacade.countUnread(loginUserId)).willReturn(3L);

            mockMvc.perform(get("/api/door-activities/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.activities[0].doorActivityNotificationId")
                            .value(notificationId.toString()))
                    .andExpect(jsonPath("$.data.activities[0].activityType").value("NEW_POSTIT"))
                    .andExpect(jsonPath("$.data.activities[0].relatedId").value(postItId.toString()))
                    .andExpect(jsonPath("$.data.activities[0].userId").value(actorUserId.toString()))
                    .andExpect(jsonPath("$.data.activities[0].name").value("홍길동"))
                    .andExpect(jsonPath("$.data.activities[0].read").value(false))
                    .andExpect(jsonPath("$.data.activities[0].occurredAt")
                            .value(KstTime.iso(Timestamp.valueOf(LocalDateTime.of(2026, 9, 16, 10, 0)))))
                    .andExpect(jsonPath("$.data.pagination.unreadCount").value(3))
                    .andExpect(jsonPath("$.data.pagination.totalElements").value(1));
        }

        @Test
        @DisplayName("대상이 이미 지워졌으면 relatedId 는 응답에서 빠진다")
        void omitsMissingRelatedId() throws Exception {
            given(doorActivityFacade.findReceived(eq(loginUserId), any(Pageable.class)))
                    .willReturn(new PageImpl<>(
                            List.of(activity(DoorActivityType.NEW_DOODLE, null)), PageRequest.of(0, 20), 1));

            mockMvc.perform(get("/api/door-activities/received"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.activities[0].relatedId").doesNotExist());
        }

        @Test
        @DisplayName("page 는 1부터 받아 0부터 세는 PageRequest 로 넘긴다")
        void translatesPageNumber() throws Exception {
            given(doorActivityFacade.findReceived(eq(loginUserId), any(Pageable.class)))
                    .willReturn(new PageImpl<>(List.of(), PageRequest.of(1, 20), 0));

            mockMvc.perform(get("/api/door-activities/received")
                            .param("page", "2")
                            .param("pageSize", "20"))
                    .andExpect(status().isOk());

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(doorActivityFacade).findReceived(eq(loginUserId), captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getValue().getPageNumber())
                    .isEqualTo(1);
        }

        @Test
        @DisplayName("한 번에 100건을 넘겨 달라는 요청은 조회하지 않는다 — 한 요청이 알림함을 통째로 긁어 가지 않게")
        void rejectsOversizedPage() throws Exception {
            mockMvc.perform(get("/api/door-activities/received").param("pageSize", "1000"));

            verify(doorActivityFacade, never()).findReceived(any(), any());
        }

        @Test
        @DisplayName("0 이하의 page 는 조회하지 않는다")
        void rejectsNonPositivePage() throws Exception {
            mockMvc.perform(get("/api/door-activities/received").param("page", "0"));

            verify(doorActivityFacade, never()).findReceived(any(), any());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/door-activities/received"));

            verify(doorActivityFacade, never()).findReceived(any(), any());
        }
    }

    @Nested
    @DisplayName("미읽음 수 조회")
    class CountUnread {

        @Test
        @DisplayName("뱃지에 쓰는 수를 내려준다")
        void respondsUnreadCount() throws Exception {
            given(doorActivityFacade.countUnread(loginUserId)).willReturn(5L);

            mockMvc.perform(get("/api/door-activities/unread-count"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.unreadCount").value(5));
        }
    }

    @Nested
    @DisplayName("일괄 읽음")
    class ReadAll {

        @Test
        @DisplayName("로그인 사용자의 알림만 읽음으로 바꾼다")
        void marksAllRead() throws Exception {
            mockMvc.perform(post("/api/door-activities/read-all"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(doorActivityFacade).markAllRead(loginUserId);
        }
    }

    @Nested
    @DisplayName("알림 삭제")
    class Dismiss {

        @Test
        @DisplayName("알림함에서만 지운다")
        void dismisses() throws Exception {
            mockMvc.perform(delete("/api/door-activities/" + notificationId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(doorActivityFacade).dismiss(loginUserId, notificationId);
        }

        @Test
        @DisplayName("내 알림이 아니거나 없으면 NOTIFICATION-001 이다")
        void respondsNotFound() throws Exception {
            org.mockito.BDDMockito.willThrow(new DoorActivityNotFoundException())
                    .given(doorActivityFacade)
                    .dismiss(any(), any());

            mockMvc.perform(delete("/api/door-activities/" + notificationId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("NOTIFICATION-001"));
        }

        @Test
        @DisplayName("UUID 가 아닌 알림 ID 는 지우지 않는다")
        void rejectsMalformedId() throws Exception {
            mockMvc.perform(delete("/api/door-activities/not-a-uuid"));

            verify(doorActivityFacade, never()).dismiss(any(), any());
        }
    }
}
