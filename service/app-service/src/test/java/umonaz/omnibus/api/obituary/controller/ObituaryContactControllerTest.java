package umonaz.omnibus.api.obituary.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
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
import umonaz.omnibus.obituary.exception.DuplicateObituaryContactException;
import umonaz.omnibus.obituary.exception.ObituaryContactNotFoundException;
import umonaz.omnibus.obituary.exception.ObituaryContactNotOwnedException;
import umonaz.omnibus.obituary.exception.SelfObituaryContactException;
import umonaz.omnibus.obituary.facade.ObituaryContactFacade;
import umonaz.omnibus.obituary.projection.ObituaryContactView;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.utils.KstTime;

@DisplayName("ObituaryContactController")
class ObituaryContactControllerTest {

    private MockMvc mockMvc;
    private ObituaryContactFacade obituaryContactFacade;
    private UUID loginUserId;
    private UUID contactId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        obituaryContactFacade = mock(ObituaryContactFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ObituaryContactController(obituaryContactFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        contactId = UUID.randomUUID();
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

    /**
     * KST 벽시계로 읽히는 시각.
     *
     * <p>{@code Timestamp.valueOf} 는 JVM 기본 타임존의 벽시계를 순간으로 바꾼다. 그 값을 쓰면 픽스처가 실행 환경을
     * 따라가, KST 머신에서는 통과하고 UTC 러너에서는 9시간 어긋난다. 순간을 존과 함께 못박아 어디서 돌든 같은 값이 되게 한다.
     */
    private static Timestamp kst(
            final int year, final int month, final int day, final int hour, final int minute, final int second) {
        return Timestamp.from(ZonedDateTime.of(LocalDateTime.of(year, month, day, hour, minute, second), KstTime.ZONE)
                .toInstant());
    }

    private ObituaryContactView phoneContact() {
        return new ObituaryContactView(contactId, "이민준", "01012345678", null, kst(2026, 3, 14, 9, 0, 0));
    }

    private ObituaryContactView memberContact() {
        return new ObituaryContactView(
                contactId,
                "김철수",
                null,
                new ObituaryContactView.Member(targetUserId, "EUGENE-0001"),
                kst(2026, 3, 15, 10, 0, 0));
    }

    @Nested
    @DisplayName("주소록 목록 조회")
    class FindContacts {

        @Test
        @DisplayName("회원 항목은 member 로, 비회원 항목은 phoneNumber 로 내려준다")
        void respondsBothContactKinds() throws Exception {
            given(obituaryContactFacade.findContacts(loginUserId)).willReturn(List.of(memberContact(), phoneContact()));

            mockMvc.perform(get("/api/users/me/obituary-contacts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].name").value("김철수"))
                    .andExpect(jsonPath("$.data[0].phoneNumber").doesNotExist())
                    .andExpect(jsonPath("$.data[0].member.userId").value(targetUserId.toString()))
                    .andExpect(jsonPath("$.data[0].member.userCode").value("EUGENE-0001"))
                    .andExpect(jsonPath("$.data[1].phoneNumber").value("01012345678"))
                    .andExpect(jsonPath("$.data[1].member").doesNotExist());
        }

        @Test
        @DisplayName("등록 시각은 초 자리까지 고정한 형태로 내려준다")
        void respondsFixedWidthCreatedAt() throws Exception {
            given(obituaryContactFacade.findContacts(loginUserId)).willReturn(List.of(memberContact()));

            mockMvc.perform(get("/api/users/me/obituary-contacts"))
                    .andExpect(jsonPath("$.data[0].createdAt").value("2026-03-15T10:00:00"));
        }

        @Test
        @DisplayName("등록한 사람이 없으면 빈 목록을 내려준다")
        void respondsEmptyList() throws Exception {
            given(obituaryContactFacade.findContacts(loginUserId)).willReturn(List.of());

            mockMvc.perform(get("/api/users/me/obituary-contacts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/users/me/obituary-contacts"));

            verifyNoInteractions(obituaryContactFacade);
        }
    }

    @Nested
    @DisplayName("주소록 인원 수 조회")
    class CountContacts {

        @Test
        @DisplayName("인원 수만 내려준다")
        void respondsCount() throws Exception {
            given(obituaryContactFacade.countContacts(loginUserId)).willReturn(28L);

            mockMvc.perform(get("/api/users/me/obituary-contacts/count"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.count").value(28));
        }
    }

    @Nested
    @DisplayName("주소록 추가")
    class AddContact {

        @Test
        @DisplayName("하이픈이 섞인 전화번호는 숫자만 남겨 넘긴다")
        void normalizesPhoneNumber() throws Exception {
            given(obituaryContactFacade.add(loginUserId, "이민준", "01012345678", null))
                    .willReturn(phoneContact());

            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\" 이민준 \",\"phoneNumber\":\"010-1234-5678\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.phoneNumber").value("01012345678"));

            verify(obituaryContactFacade).add(loginUserId, "이민준", "01012345678", null);
        }

        @Test
        @DisplayName("고유번호로 추가하면 전화번호 없이 넘긴다")
        void addsByUserCode() throws Exception {
            given(obituaryContactFacade.add(loginUserId, "김철수", null, "EUGENE-0001"))
                    .willReturn(memberContact());

            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"김철수\",\"userCode\":\"EUGENE-0001\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.member.userCode").value("EUGENE-0001"));

            verify(obituaryContactFacade).add(loginUserId, "김철수", null, "EUGENE-0001");
        }

        @Test
        @DisplayName("전화번호와 고유번호를 함께 보내면 추가하지 않는다")
        void rejectsBothContactKinds() throws Exception {
            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"이민준\",\"phoneNumber\":\"01012345678\","
                                    + "\"userCode\":\"EUGENE-0001\"}"))
                    .andExpect(status().isBadRequest());

            verify(obituaryContactFacade, never()).add(any(), any(), any(), any());
        }

        @Test
        @DisplayName("전화번호도 고유번호도 없으면 추가하지 않는다")
        void rejectsMissingContact() throws Exception {
            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"이민준\"}"))
                    .andExpect(status().isBadRequest());

            verify(obituaryContactFacade, never()).add(any(), any(), any(), any());
        }

        @Test
        @DisplayName("휴대폰 번호가 아니면 추가하지 않는다")
        void rejectsMalformedPhoneNumber() throws Exception {
            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"이민준\",\"phoneNumber\":\"0212345678\"}"))
                    .andExpect(status().isBadRequest());

            verify(obituaryContactFacade, never()).add(any(), any(), any(), any());
        }

        @Test
        @DisplayName("이름이 공백뿐이면 추가하지 않는다")
        void rejectsBlankName() throws Exception {
            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"   \",\"phoneNumber\":\"01012345678\"}"))
                    .andExpect(status().isBadRequest());

            verify(obituaryContactFacade, never()).add(any(), any(), any(), any());
        }

        @Test
        @DisplayName("이미 주소록에 있는 사람은 OBITUARY-CONTACT-005 로 막는다")
        void rejectsDuplicate() throws Exception {
            given(obituaryContactFacade.add(any(), any(), any(), any()))
                    .willThrow(new DuplicateObituaryContactException());

            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"이민준\",\"phoneNumber\":\"01012345678\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("OBITUARY-CONTACT-005"));
        }

        @Test
        @DisplayName("본인 고유번호는 OBITUARY-CONTACT-007 로 막는다")
        void rejectsSelfContact() throws Exception {
            given(obituaryContactFacade.add(any(), any(), any(), any())).willThrow(new SelfObituaryContactException());

            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"나\",\"userCode\":\"MINE-0001\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("OBITUARY-CONTACT-007"));
        }

        @Test
        @DisplayName("없는 고유번호는 USER-003 으로 막는다")
        void rejectsUnknownUserCode() throws Exception {
            given(obituaryContactFacade.add(any(), any(), any(), any())).willThrow(new UserNotFoundException());

            mockMvc.perform(post("/api/users/me/obituary-contacts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"김철수\",\"userCode\":\"NOBODY-0000\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("USER-003"));
        }
    }

    @Nested
    @DisplayName("주소록 삭제")
    class DeleteContact {

        @Test
        @DisplayName("경로의 항목을 로그인 사용자의 주소록에서 지운다")
        void deletesContact() throws Exception {
            mockMvc.perform(delete("/api/users/me/obituary-contacts/{contactId}", contactId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(obituaryContactFacade).delete(loginUserId, contactId);
        }

        @Test
        @DisplayName("없는 항목은 OBITUARY-CONTACT-004 로 막는다")
        void rejectsUnknownContact() throws Exception {
            willThrow(new ObituaryContactNotFoundException())
                    .given(obituaryContactFacade)
                    .delete(loginUserId, contactId);

            mockMvc.perform(delete("/api/users/me/obituary-contacts/{contactId}", contactId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error.errorCode").value("OBITUARY-CONTACT-004"));
        }

        @Test
        @DisplayName("남이 등록한 항목은 OBITUARY-CONTACT-006 으로 막는다")
        void rejectsOtherOwnersContact() throws Exception {
            willThrow(new ObituaryContactNotOwnedException())
                    .given(obituaryContactFacade)
                    .delete(loginUserId, contactId);

            mockMvc.perform(delete("/api/users/me/obituary-contacts/{contactId}", contactId))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error.errorCode").value("OBITUARY-CONTACT-006"));
        }

        @Test
        @DisplayName("UUID 가 아닌 경로는 지우지 않는다")
        void rejectsMalformedPath() throws Exception {
            mockMvc.perform(delete("/api/users/me/obituary-contacts/{contactId}", "not-a-uuid"));

            verify(obituaryContactFacade, never()).delete(any(), any());
        }
    }
}
