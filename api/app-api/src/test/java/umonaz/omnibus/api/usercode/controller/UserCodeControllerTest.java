package umonaz.omnibus.api.usercode.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.usercode.exception.HoldExpiredException;
import umonaz.omnibus.usercode.exception.InvalidPrefixException;
import umonaz.omnibus.usercode.exception.PrefixExhaustedException;
import umonaz.omnibus.usercode.exception.UserCodeAlreadyAssignedException;
import umonaz.omnibus.usercode.exception.UserCodeTakenException;
import umonaz.omnibus.usercode.facade.UserCodeFacade;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

@DisplayName("UserCodeController")
class UserCodeControllerTest {

    private MockMvc mockMvc;
    private UserCodeFacade userCodeFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        userCodeFacade = mock(UserCodeFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserCodeController(userCodeFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private UserCodePreview previewOf(final String userCode) {
        return UserCodePreview.builder()
                .hold(UserCodeHold.builder()
                        .holdId(UUID.randomUUID())
                        .userId(loginUserId)
                        .userCode(UserCode.parse(userCode))
                        .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                        .build())
                .remainingCount(412)
                .build();
    }

    @Nested
    @DisplayName("POST /account/sign-up/user-code/preview — 미리보기")
    class Preview {

        @Test
        @DisplayName("배정에 성공하면 userCode·suffix·holdId 를 반환한다")
        void preview_returnsAssignedUserCode() throws Exception {
            given(userCodeFacade.previewUserCode(eq(loginUserId), any())).willReturn(previewOf("APPLE-0042"));

            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": \"APPLE\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.userCode").value("APPLE-0042"))
                    .andExpect(jsonPath("$.data.prefix").value("APPLE"))
                    .andExpect(jsonPath("$.data.suffix").value("0042"))
                    .andExpect(jsonPath("$.data.holdId").isNotEmpty())
                    .andExpect(jsonPath("$.data.holdExpiresAt").isNotEmpty())
                    .andExpect(jsonPath("$.data.remainingCount").value(412));
        }

        @Test
        @DisplayName("4자리 suffix 문자열을 정수로 바꿔 커맨드에 담는다")
        void preview_convertsPaddedSuffixes() throws Exception {
            given(userCodeFacade.previewUserCode(eq(loginUserId), any())).willReturn(previewOf("APPLE-1832"));
            UUID previousHoldId = UUID.randomUUID();

            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": \"apple\", \"excludeSuffixes\": [\"0001\", \"0427\"],"
                                    + " \"holdId\": \"" + previousHoldId + "\"}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<UserCodePreviewCommand> captor = ArgumentCaptor.forClass(UserCodePreviewCommand.class);
            verify(userCodeFacade).previewUserCode(eq(loginUserId), captor.capture());

            assertThat(captor.getValue().prefix()).isEqualTo("apple");
            assertThat(captor.getValue().excludeSuffixes()).containsExactlyInAnyOrder(1, 427);
            assertThat(captor.getValue().previousHoldId()).isEqualTo(previousHoldId);
        }

        @ParameterizedTest
        @ValueSource(strings = {"\"A\"", "\"ABCDEFGHIJK\"", "\"APPLE1\"", "\"\"", "null"})
        @DisplayName("prefix 형식이 어긋나면 400 이고 파사드를 호출하지 않는다")
        void preview_rejectsInvalidPrefix(final String prefixJson) throws Exception {
            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": " + prefixJson + "}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userCodeFacade);
        }

        @Test
        @DisplayName("excludeSuffixes 가 4자리 숫자가 아니면 400")
        void preview_rejectsUnpaddedSuffix() throws Exception {
            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": \"APPLE\", \"excludeSuffixes\": [\"42\"]}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userCodeFacade);
        }

        @Test
        @DisplayName("prefix 가 모두 소진되면 409 USERCODE-003")
        void preview_returnsConflictWhenExhausted() throws Exception {
            given(userCodeFacade.previewUserCode(eq(loginUserId), any())).willThrow(new PrefixExhaustedException());

            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": \"APPLE\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USERCODE-003"));
        }

        @Test
        @DisplayName("이미 확정된 사용자는 409 USERCODE-004")
        void preview_returnsConflictWhenAlreadyAssigned() throws Exception {
            given(userCodeFacade.previewUserCode(eq(loginUserId), any()))
                    .willThrow(new UserCodeAlreadyAssignedException());

            mockMvc.perform(post("/account/sign-up/user-code/preview")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"prefix\": \"APPLE\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("USERCODE-004"));
        }
    }

    @Nested
    @DisplayName("POST /account/sign-up/user-code/confirm — 확정")
    class Confirm {

        private static final String VALID_BODY =
                """
                {
                  "holdId": "660e8400-e29b-41d4-a716-446655440000",
                  "userCode": "APPLE-1832"
                }
                """;

        private Users confirmedUser() {
            Users user =
                    Users.builder().id(UUID.randomUUID()).userCode("APPLE-1832").build();
            // Timestamp.valueOf 는 JVM 기본 타임존의 벽시계를 순간으로 바꾼다. 순간을 KST 로 못박아
            // KST 머신과 UTC 러너에서 같은 값이 나오게 한다.
            user.setUpdatedAt(Timestamp.from(ZonedDateTime.of(LocalDateTime.of(2026, 8, 16, 0, 58, 12), KstTime.ZONE)
                    .toInstant()));
            return user;
        }

        @Test
        @DisplayName("확정에 성공하면 userCode 와 assignedAt 을 반환한다")
        void confirm_returnsAssignedUserCode() throws Exception {
            given(userCodeFacade.confirmUserCode(eq(loginUserId), any())).willReturn(confirmedUser());

            mockMvc.perform(post("/account/sign-up/user-code/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.userCode").value("APPLE-1832"))
                    .andExpect(jsonPath("$.data.assignedAt")
                            .value(org.hamcrest.Matchers.startsWith("2026-08-16T00:58:12")));
        }

        @ParameterizedTest
        @ValueSource(strings = {"APPLE-42", "APPLE", "APPLE_1832", "A-0001", "APPLE-00042"})
        @DisplayName("고유번호 형식이 어긋나면 400")
        void confirm_rejectsMalformedUserCode(final String malformed) throws Exception {
            mockMvc.perform(post("/account/sign-up/user-code/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"holdId\": \"660e8400-e29b-41d4-a716-446655440000\", \"userCode\": \""
                                    + malformed + "\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userCodeFacade);
        }

        @Test
        @DisplayName("holdId 가 UUID 가 아니면 400")
        void confirm_rejectsMalformedHoldId() throws Exception {
            mockMvc.perform(post("/account/sign-up/user-code/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"holdId\": \"not-a-uuid\", \"userCode\": \"APPLE-1832\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userCodeFacade);
        }

        @Test
        @DisplayName("예약이 만료되면 409 USERCODE-005")
        void confirm_returnsConflictWhenHoldExpired() throws Exception {
            given(userCodeFacade.confirmUserCode(eq(loginUserId), any())).willThrow(new HoldExpiredException());

            mockMvc.perform(post("/account/sign-up/user-code/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("USERCODE-005"));
        }

        @Test
        @DisplayName("확정 경합에서 밀리면 409 USERCODE-007")
        void confirm_returnsConflictWhenTaken() throws Exception {
            given(userCodeFacade.confirmUserCode(eq(loginUserId), any())).willThrow(new UserCodeTakenException());

            mockMvc.perform(post("/account/sign-up/user-code/confirm")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error.errorCode").value("USERCODE-007"));
        }
    }

    @Nested
    @DisplayName("GET /account/sign-up/user-code/availability — 가용성 조회")
    class Availability {

        @Test
        @DisplayName("남은 번호가 있으면 available true 와 잔여 개수를 반환한다")
        void availability_returnsRemainingCount() throws Exception {
            given(userCodeFacade.findAvailability("APPLE"))
                    .willReturn(UserCodeAvailability.builder()
                            .prefix("APPLE")
                            .available(true)
                            .remainingCount(412)
                            .build());

            mockMvc.perform(get("/account/sign-up/user-code/availability").param("prefix", "APPLE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.prefix").value("APPLE"))
                    .andExpect(jsonPath("$.data.available").value(true))
                    .andExpect(jsonPath("$.data.remainingCount").value(412));
        }

        @Test
        @DisplayName("prefix 형식이 어긋나면 400 USERCODE-001")
        void availability_rejectsInvalidPrefix() throws Exception {
            given(userCodeFacade.findAvailability("A1")).willThrow(new InvalidPrefixException());

            mockMvc.perform(get("/account/sign-up/user-code/availability").param("prefix", "A1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("USERCODE-001"));
        }
    }
}
