package umonaz.omnibus.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.doNothing;
import static org.mockito.BDDMockito.doThrow;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.exception.ConsentRequiredException;
import umonaz.omnibus.users.exception.LockPasswordAlreadyRegisteredException;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;
import umonaz.omnibus.users.exception.LockPasswordNotRegisteredException;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.facade.UserFacade;

@DisplayName("UserController")
class UserControllerTest {

    private MockMvc mockMvc;
    private UserFacade userFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        userFacade = mock(UserFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userFacade))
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

    @Nested
    @DisplayName("POST /api/users/me/onboard — 온보딩")
    class EnrollUser {

        private static final String VALID_BODY =
                """
                {
                  "termsAccepted": true,
                  "privacyAccepted": true,
                  "termsVersion": "2026-09-02",
                  "privacyVersion": "2026-09-02",
                  "marketingConsent": false,
                  "adConsent": false
                }
                """;

        @Test
        @DisplayName("정상 동의 body로 온보딩 성공 시 200과 doorId/roomId 반환")
        void enrollUser_success_returns200() throws Exception {
            UUID doorId = UUID.randomUUID();
            UUID roomId = UUID.randomUUID();
            Door door = Door.builder().id(doorId).build();
            Room room = Room.builder().id(roomId).build();
            Users enrolledUser =
                    Users.builder().id(loginUserId).door(door).room(room).build();
            given(userFacade.enrollUser(eq(loginUserId), any(OnboardConsentCommand.class)))
                    .willReturn(enrolledUser);

            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.userId").value(loginUserId.toString()))
                    .andExpect(jsonPath("$.data.doorId").value(doorId.toString()))
                    .andExpect(jsonPath("$.data.roomId").value(roomId.toString()));

            ArgumentCaptor<OnboardConsentCommand> captor = ArgumentCaptor.forClass(OnboardConsentCommand.class);
            verify(userFacade).enrollUser(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().termsVersion()).isEqualTo("2026-09-02");
            assertThat(captor.getValue().marketingConsent()).isFalse();
        }

        /**
         * 온보딩은 door/room 을 모두 채워 돌아오지만, 응답 조립이 그 전제에 기대어 NPE 를 내면 가입이 커밋된 뒤에도 앱은 500 을 받아 「본인인증
         * 실패」로 보여 준다.
         */
        @Test
        @DisplayName("방이 비어 있는 사용자가 돌아와도 500 이 아니라 200 과 roomId null 을 반환한다")
        void enrollUser_userWithoutRoom_returns200WithNullRoomId() throws Exception {
            UUID doorId = UUID.randomUUID();
            Users enrolledUser = Users.builder()
                    .id(loginUserId)
                    .door(Door.builder().id(doorId).build())
                    .build();
            given(userFacade.enrollUser(eq(loginUserId), any(OnboardConsentCommand.class)))
                    .willReturn(enrolledUser);

            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.doorId").value(doorId.toString()))
                    .andExpect(jsonPath("$.data.roomId").doesNotExist());
        }

        /**
         * IP 는 헤더가 아니라 서블릿 컨테이너가 판정한 값에서 온다.
         *
         * <p>앞서는 {@code X-Forwarded-For} 의 맨 앞 값을 그대로 기록했다. nginx 가
         * {@code $proxy_add_x_forwarded_for} 로 클라이언트가 보낸 XFF <b>뒤에</b> 실제 IP 를 덧붙이므로,
         * 맨 앞을 고르면 사용자가 적어 넣은 값이 동의 증적에 남는다. 신뢰 프록시 판정은 Tomcat 의
         * {@code RemoteIpValve} 가 맡고, 여기서는 그 결과만 읽는다.
         */
        @Test
        @DisplayName("요청 환경(IP·User-Agent)이 동의 이력용 컨텍스트에 담긴다 — IP 는 헤더를 믿지 않는다")
        void enrollUser_capturesConsentContext() throws Exception {
            given(userFacade.enrollUser(eq(loginUserId), any(OnboardConsentCommand.class)))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .door(Door.builder().id(UUID.randomUUID()).build())
                            .room(Room.builder().id(UUID.randomUUID()).build())
                            .build());

            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .with(request -> {
                                request.setRemoteAddr("203.0.113.7");
                                return request;
                            })
                            // 공격자가 심어 둔 값. 기록되면 안 된다.
                            .header("X-Forwarded-For", "8.8.8.8, 203.0.113.7")
                            .header("User-Agent", "omnibus-app/1.0")
                            .content(VALID_BODY))
                    .andExpect(status().isOk());

            ArgumentCaptor<OnboardConsentCommand> captor = ArgumentCaptor.forClass(OnboardConsentCommand.class);
            verify(userFacade).enrollUser(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().context().ipAddress()).isEqualTo("203.0.113.7");
            assertThat(captor.getValue().context().userAgent()).isEqualTo("omnibus-app/1.0");
        }

        @Test
        @DisplayName("body 자체가 없으면 400과 USER-010 반환")
        void enrollUser_missingBody_returns400() throws Exception {
            given(userFacade.enrollUser(eq(loginUserId), any())).willThrow(new ConsentRequiredException());

            mockMvc.perform(post("/api/users/me/onboard"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-010"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("umonaz.omnibus.users.UserControllerTest$EnrollUser#invalidConsentBodies")
        @DisplayName("동의 검증 실패 시 400 반환")
        void enrollUser_invalidConsent_returns400(final String caseName, final String body) throws Exception {
            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        static Stream<Arguments> invalidConsentBodies() {
            return Stream.of(
                    Arguments.of(
                            "이용약관 미동의", body("false", "true", "\"2026-09-02\"", "\"2026-09-02\"", "false", "false")),
                    Arguments.of(
                            "개인정보 미동의", body("true", "false", "\"2026-09-02\"", "\"2026-09-02\"", "false", "false")),
                    Arguments.of(
                            "이용약관 동의 null", body("null", "true", "\"2026-09-02\"", "\"2026-09-02\"", "false", "false")),
                    Arguments.of(
                            "개인정보 동의 null", body("true", "null", "\"2026-09-02\"", "\"2026-09-02\"", "false", "false")),
                    Arguments.of("약관 버전 누락", body("true", "true", "null", "\"2026-09-02\"", "false", "false")),
                    Arguments.of("약관 버전 blank", body("true", "true", "\"  \"", "\"2026-09-02\"", "false", "false")),
                    Arguments.of("개인정보 버전 누락", body("true", "true", "\"2026-09-02\"", "null", "false", "false")),
                    Arguments.of(
                            "마케팅 동의 null", body("true", "true", "\"2026-09-02\"", "\"2026-09-02\"", "null", "false")),
                    Arguments.of(
                            "광고 동의 null", body("true", "true", "\"2026-09-02\"", "\"2026-09-02\"", "false", "null")));
        }

        private static String body(
                final String terms,
                final String privacy,
                final String termsVersion,
                final String privacyVersion,
                final String marketing,
                final String ad) {
            return """
                    {
                      "termsAccepted": %s,
                      "privacyAccepted": %s,
                      "termsVersion": %s,
                      "privacyVersion": %s,
                      "marketingConsent": %s,
                      "adConsent": %s
                    }
                    """
                    .formatted(terms, privacy, termsVersion, privacyVersion, marketing, ad);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 온보딩 시 400 반환")
        void enrollUser_userNotFound_returns400() throws Exception {
            given(userFacade.enrollUser(any(UUID.class), any(OnboardConsentCommand.class)))
                    .willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-001"));
        }

        @Test
        @DisplayName("미인증 상태에서 온보딩 시도 시 400 반환")
        void enrollUser_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(post("/api/users/me/onboard")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }
    }

    @Nested
    @DisplayName("GET /api/users/me — 본인 프로필 조회")
    class FindMyProfile {

        @Test
        @DisplayName("마스킹 없이 이름·고유번호·연락처·프로필 이미지를 반환한다")
        void findMyProfile_returns200() throws Exception {
            Asset image = Asset.builder()
                    .id(UUID.randomUUID())
                    .contentType("image/png")
                    .fullURI("https://cdn.example.com/api/asset/abc123")
                    .uploaderId(loginUserId)
                    .build();
            given(userFacade.findMyProfile(loginUserId))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .name("홍길동")
                            .userCode("M200123")
                            .phoneNumber("01012345678")
                            .image(image)
                            .build());

            mockMvc.perform(get("/api/users/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(loginUserId.toString()))
                    .andExpect(jsonPath("$.data.name").value("홍길동"))
                    .andExpect(jsonPath("$.data.userCode").value("M200123"))
                    .andExpect(jsonPath("$.data.phoneNumber").value("01012345678"))
                    .andExpect(jsonPath("$.data.profileImageUrl").value("https://cdn.example.com/api/asset/abc123"));
        }

        @Test
        @DisplayName("프로필 이미지가 없으면 profileImageUrl 은 null 이다")
        void findMyProfile_noImage_returnsNullUrl() throws Exception {
            given(userFacade.findMyProfile(loginUserId))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .name("홍길동")
                            .userCode("M200123")
                            .phoneNumber("01012345678")
                            .build());

            mockMvc.perform(get("/api/users/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.profileImageUrl").value(nullValue()));
        }

        @Test
        @DisplayName("타인 조회(GET /api/users/{userId}) 와 달리 마스킹하지 않는다")
        void findMyProfile_isNotMasked() throws Exception {
            given(userFacade.findMyProfile(loginUserId))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .name("홍길동")
                            .userCode("M200123")
                            .phoneNumber("01012345678")
                            .build());

            mockMvc.perform(get("/api/users/me"))
                    .andExpect(jsonPath("$.data.name").value(not(containsString("정보 보호를 위해"))))
                    .andExpect(jsonPath("$.data.phoneNumber").value(not(containsString("정보 보호를 위해"))));
        }

        @Test
        @DisplayName("설정 API 의 필드는 포함하지 않는다")
        void findMyProfile_hasNoSettingsFields() throws Exception {
            given(userFacade.findMyProfile(loginUserId))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .name("홍길동")
                            .userCode("M200123")
                            .phoneNumber("01012345678")
                            .build());

            mockMvc.perform(get("/api/users/me"))
                    .andExpect(jsonPath("$.data.usedStorage").doesNotExist())
                    .andExpect(jsonPath("$.data.allowPhoneSearch").doesNotExist())
                    .andExpect(jsonPath("$.data.notificationSettings").doesNotExist())
                    .andExpect(jsonPath("$.data.birthdate").doesNotExist())
                    .andExpect(jsonPath("$.data.gender").doesNotExist());
        }

        @Test
        @DisplayName("존재하지 않는 사용자면 400 을 반환한다")
        void findMyProfile_unknownUser_returns400() throws Exception {
            given(userFacade.findMyProfile(loginUserId)).willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            mockMvc.perform(get("/api/users/me")).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("미인증 상태에서 조회 시 400 반환")
        void findMyProfile_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/users/me"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verifyNoInteractions(userFacade);
        }
    }

    @Nested
    @DisplayName("PATCH /api/users/me — 프로필 이미지 변경·해제")
    class PatchMyProfile {

        private void givenPatchReturns(final Asset image) {
            given(userFacade.patchMyProfileImage(eq(loginUserId), any()))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .name("홍길동")
                            .userCode("M200123")
                            .phoneNumber("01012345678")
                            .image(image)
                            .build());
        }

        @Test
        @DisplayName("assetId 를 보내면 해당 에셋으로 교체하고 갱신된 프로필을 반환한다")
        void patch_withAssetId_returns200() throws Exception {
            UUID assetId = UUID.randomUUID();
            givenPatchReturns(Asset.builder()
                    .id(assetId)
                    .contentType("image/png")
                    .fullURI("https://cdn.example.com/api/asset/abc123")
                    .uploaderId(loginUserId)
                    .build());

            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                            {"profileImageAssetId": "%s"}
                            """
                                            .formatted(assetId)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.profileImageUrl").value("https://cdn.example.com/api/asset/abc123"));

            ArgumentCaptor<UUID> captor = ArgumentCaptor.forClass(UUID.class);
            verify(userFacade).patchMyProfileImage(eq(loginUserId), captor.capture());
            assertThat(captor.getValue()).isEqualTo(assetId);
        }

        @Test
        @DisplayName("removeProfileImage 가 true 면 해제 요청으로 null 을 전달한다")
        void patch_remove_passesNull() throws Exception {
            givenPatchReturns(null);

            mockMvc.perform(
                            patch("/api/users/me")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            """
                            {"removeProfileImage": true}
                            """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.profileImageUrl").value(nullValue()));

            verify(userFacade).patchMyProfileImage(loginUserId, null);
        }

        @Test
        @DisplayName("수정 항목이 없으면 400 을 반환하고 파사드를 호출하지 않는다")
        void patch_emptyBody_returns400() throws Exception {
            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("설정과 해제를 동시에 지정하면 400 을 반환한다")
        void patch_bothActions_returns400() throws Exception {
            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                            {"profileImageAssetId": "%s", "removeProfileImage": true}
                            """
                                            .formatted(UUID.randomUUID())))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("removeProfileImage 가 false 면 수정 항목 미지정으로 400 을 반환한다")
        void patch_removeFalseOnly_returns400() throws Exception {
            mockMvc.perform(
                            patch("/api/users/me")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            """
                            {"removeProfileImage": false}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @ParameterizedTest(name = "{0} 을 보내면 400")
        @ValueSource(strings = {"name", "phoneNumber", "userCode", "id"})
        @DisplayName("수정할 수 없는 필드를 보내면 400 을 반환한다")
        void patch_disallowedField_returns400(final String field) throws Exception {
            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                            {"profileImageAssetId": "%s", "%s": "홍길동"}
                            """
                                            .formatted(UUID.randomUUID(), field)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("UUID 형식이 아닌 assetId 는 400 을 반환한다")
        void patch_malformedAssetId_returns400() throws Exception {
            mockMvc.perform(
                            patch("/api/users/me")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            """
                            {"profileImageAssetId": "not-a-uuid"}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("본인이 업로드하지 않은 에셋이면 403 을 반환한다")
        void patch_notOwnedAsset_returns403() throws Exception {
            given(userFacade.patchMyProfileImage(eq(loginUserId), any())).willThrow(new AssetNotOwnedException());

            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                            {"profileImageAssetId": "%s"}
                            """
                                            .formatted(UUID.randomUUID())))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error.errorCode").value("ASSET-003"));
        }

        @Test
        @DisplayName("이미지가 아닌 에셋이면 400 을 반환한다")
        void patch_notImageAsset_returns400() throws Exception {
            given(userFacade.patchMyProfileImage(eq(loginUserId), any())).willThrow(new AssetNotImageException());

            mockMvc.perform(patch("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                            {"profileImageAssetId": "%s"}
                            """
                                            .formatted(UUID.randomUUID())))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("ASSET-004"));
        }

        @Test
        @DisplayName("미인증 상태에서 수정 시 400 반환")
        void patch_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(
                            patch("/api/users/me")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            """
                            {"removeProfileImage": true}
                            """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verifyNoInteractions(userFacade);
        }
    }

    @Nested
    @DisplayName("GET /api/users/me/settings — 설정 조회")
    class FindMySettings {

        @Test
        @DisplayName("설정과 저장 용량을 반환한다")
        void findMySettings_returns200() throws Exception {
            Setting setting = Setting.builder()
                    .allowPhoneSearch(true)
                    .marketingConsent(false)
                    .adConsent(true)
                    .receiveNonRelationObituary(false)
                    .requireAppLockOnLaunch(false)
                    .build();
            setting.getNotificationSetting().setNewPostit(true);
            setting.getNotificationSetting().setKnockReceived(true);
            given(userFacade.findUserSetting(loginUserId))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .setting(setting)
                            .usedStorage(1024L)
                            .build());

            mockMvc.perform(get("/api/users/me/settings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.allowPhoneSearch").value(true))
                    .andExpect(jsonPath("$.data.marketingConsent").value(false))
                    .andExpect(jsonPath("$.data.adConsent").value(true))
                    .andExpect(jsonPath("$.data.receiveNonRelationObituary").value(false))
                    .andExpect(jsonPath("$.data.requireAppLockOnLaunch").value(false))
                    .andExpect(jsonPath("$.data.notificationSettings.newPostit").value(true))
                    .andExpect(jsonPath("$.data.notificationSettings.eventNoti").value(false))
                    .andExpect(jsonPath("$.data.notificationSettings.knockReceived")
                            .value(true))
                    .andExpect(jsonPath("$.data.notificationSettings.knockVisitGranted")
                            .value(false))
                    .andExpect(jsonPath("$.data.usedStorage").value(1024))
                    .andExpect(jsonPath("$.data.totalStorage").value(524288000));
        }

        @Test
        @DisplayName("설정이 없는 기존 사용자도 기본값으로 응답한다")
        void findMySettings_nullSetting_returnsDefaults() throws Exception {
            given(userFacade.findUserSetting(loginUserId))
                    .willReturn(Users.builder().id(loginUserId).build());

            mockMvc.perform(get("/api/users/me/settings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.allowPhoneSearch").value(false))
                    .andExpect(jsonPath("$.data.requireAppLockOnLaunch").value(true))
                    .andExpect(jsonPath("$.data.notificationSettings.inyeonRequest")
                            .value(false))
                    .andExpect(jsonPath("$.data.usedStorage").value(0))
                    .andExpect(jsonPath("$.data.totalStorage").value(524288000));
        }

        @Test
        @DisplayName("미인증 상태에서 조회 시 400 반환")
        void findMySettings_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/users/me/settings"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }
    }

    @Nested
    @DisplayName("PATCH /api/users/me/settings — 설정 부분 수정")
    class PatchMySettings {

        @Test
        @DisplayName("전달한 필드만 Command 에 담기고 갱신된 전체 설정을 반환한다")
        void patchMySettings_returns200() throws Exception {
            Setting updated = Setting.builder().allowPhoneSearch(true).build();
            given(userFacade.patchUserSetting(eq(loginUserId), any(UserSettingsPatchCommand.class)))
                    .willReturn(Users.builder().id(loginUserId).setting(updated).build());

            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"allowPhoneSearch\": true}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.allowPhoneSearch").value(true));

            ArgumentCaptor<UserSettingsPatchCommand> captor = ArgumentCaptor.forClass(UserSettingsPatchCommand.class);
            verify(userFacade).patchUserSetting(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().allowPhoneSearch()).isTrue();
            assertThat(captor.getValue().marketingConsent()).isNull();
            assertThat(captor.getValue().notificationSetting()).isNull();
        }

        @Test
        @DisplayName("앱 진입 잠금만 보내도 Command 에 담기고 갱신된 값을 반환한다")
        void patchMySettings_requireAppLockOnLaunch() throws Exception {
            Setting updated = Setting.builder().requireAppLockOnLaunch(false).build();
            given(userFacade.patchUserSetting(eq(loginUserId), any(UserSettingsPatchCommand.class)))
                    .willReturn(Users.builder().id(loginUserId).setting(updated).build());

            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"requireAppLockOnLaunch\": false}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.requireAppLockOnLaunch").value(false));

            ArgumentCaptor<UserSettingsPatchCommand> captor = ArgumentCaptor.forClass(UserSettingsPatchCommand.class);
            verify(userFacade).patchUserSetting(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().requireAppLockOnLaunch()).isFalse();
            assertThat(captor.getValue().allowPhoneSearch()).isNull();
        }

        @Test
        @DisplayName("앱 진입 잠금을 null 로만 보내면 수정할 필드가 없어 400 반환")
        void patchMySettings_nullRequireAppLockOnLaunch_returns400() throws Exception {
            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"requireAppLockOnLaunch\": null}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("알림 일부만 보내면 해당 항목만 Command 에 담긴다")
        void patchMySettings_partialNotifications() throws Exception {
            given(userFacade.patchUserSetting(eq(loginUserId), any(UserSettingsPatchCommand.class)))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .setting(Setting.createDefault())
                            .build());

            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"notificationSettings\": {\"newPostit\": true}}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<UserSettingsPatchCommand> captor = ArgumentCaptor.forClass(UserSettingsPatchCommand.class);
            verify(userFacade).patchUserSetting(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().notificationSetting().newPostit()).isTrue();
            assertThat(captor.getValue().notificationSetting().newDoodle()).isNull();
        }

        @Test
        @DisplayName("노크 2종도 보낸 키만 Command 에 담긴다 — 앱이 쓰는 키 이름을 고정한다")
        void patchMySettings_knockNotifications() throws Exception {
            given(userFacade.patchUserSetting(eq(loginUserId), any(UserSettingsPatchCommand.class)))
                    .willReturn(Users.builder()
                            .id(loginUserId)
                            .setting(Setting.createDefault())
                            .build());

            mockMvc.perform(
                            patch("/api/users/me/settings")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            "{\"notificationSettings\": {\"knockReceived\": true, \"knockVisitGranted\": false}}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<UserSettingsPatchCommand> captor = ArgumentCaptor.forClass(UserSettingsPatchCommand.class);
            verify(userFacade).patchUserSetting(eq(loginUserId), captor.capture());
            assertThat(captor.getValue().notificationSetting().knockReceived()).isTrue();
            assertThat(captor.getValue().notificationSetting().knockVisitGranted())
                    .isFalse();
            assertThat(captor.getValue().notificationSetting().newPostit()).isNull();
        }

        @Test
        @DisplayName("수정할 필드가 하나도 없으면 400 반환")
        void patchMySettings_emptyBody_returns400() throws Exception {
            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("알림 객체만 있고 내부가 비어 있어도 400 반환")
        void patchMySettings_emptyNotifications_returns400() throws Exception {
            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"notificationSettings\": {}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("미인증 상태에서 수정 시 400 반환")
        void patchMySettings_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(patch("/api/users/me/settings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"allowPhoneSearch\": true}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }
    }

    @Nested
    @DisplayName("/api/users/me/lock-password — 앱 잠금 비밀번호")
    class LockPassword {

        @Test
        @DisplayName("GET 은 본인의 설정 여부를 내린다")
        void 설정_여부를_조회한다() throws Exception {
            given(userFacade.hasLockPassword(loginUserId)).willReturn(true);

            mockMvc.perform(get("/api/users/me/lock-password"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.registered").value(true));
        }

        @Test
        @DisplayName("POST 는 본인 계정에 최초 설정한다")
        void 최초_설정한다() throws Exception {
            mockMvc.perform(post("/api/users/me/lock-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"password\": \"1234\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).registerLockPassword(loginUserId, "1234");
        }

        @Test
        @DisplayName("이미 설정했으면 409 USER-LOCK-002")
        void 이미_설정했으면_409() throws Exception {
            doThrow(new LockPasswordAlreadyRegisteredException())
                    .when(userFacade)
                    .registerLockPassword(loginUserId, "1234");

            mockMvc.perform(post("/api/users/me/lock-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"password\": \"1234\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-LOCK-002"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"{}", "{\"password\": \"123\"}", "{\"password\": \"12a4\"}"})
        @DisplayName("숫자 4자리 문자열이 아니면 400 이고 서비스까지 가지 않는다")
        void 형식이_틀리면_400(final String body) throws Exception {
            mockMvc.perform(post("/api/users/me/lock-password/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }

        @Test
        @DisplayName("잠금 해제가 맞으면 success:true")
        void 잠금_해제_성공() throws Exception {
            mockMvc.perform(post("/api/users/me/lock-password/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"password\": \"1234\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).verifyLockPassword(loginUserId, "1234");
        }

        static Stream<Arguments> 잠금_해제_실패() {
            return Stream.of(
                    Arguments.of(new LockPasswordMismatchException(), 400, "USER-LOCK-001"),
                    Arguments.of(new LockPasswordNotRegisteredException(), 409, "USER-LOCK-003"),
                    Arguments.of(new LockPasswordAttemptsExceededException(), 429, "USER-LOCK-004"));
        }

        @ParameterizedTest
        @MethodSource("잠금_해제_실패")
        @DisplayName("잠금 해제 실패는 사유별 상태와 에러 코드를 낸다")
        void 잠금_해제_실패(final RuntimeException failure, final int status, final String errorCode) throws Exception {
            doThrow(failure).when(userFacade).verifyLockPassword(loginUserId, "0000");

            mockMvc.perform(post("/api/users/me/lock-password/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"password\": \"0000\"}"))
                    .andExpect(status().is(status))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value(errorCode));
        }

        @Test
        @DisplayName("불일치 메시지는 「비밀번호가 일치하지 않습니다」 수준으로만 알린다")
        void 불일치_메시지() throws Exception {
            doThrow(new LockPasswordMismatchException()).when(userFacade).verifyLockPassword(loginUserId, "0000");

            mockMvc.perform(post("/api/users/me/lock-password/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"password\": \"0000\"}"))
                    .andExpect(jsonPath("$.error.message").value("비밀번호가 일치하지 않습니다."));
        }

        @Test
        @DisplayName("PATCH 는 현재 비밀번호와 새 비밀번호를 넘긴다")
        void 비밀번호를_변경한다() throws Exception {
            mockMvc.perform(patch("/api/users/me/lock-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"currentPassword\": \"1234\", \"newPassword\": \"5678\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).changeLockPassword(loginUserId, "1234", "5678");
        }

        @Test
        @DisplayName("현재 비밀번호가 틀리면 400 USER-LOCK-001")
        void 현재_비밀번호가_틀리면_400() throws Exception {
            doThrow(new LockPasswordMismatchException())
                    .when(userFacade)
                    .changeLockPassword(loginUserId, "0000", "5678");

            mockMvc.perform(patch("/api/users/me/lock-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"currentPassword\": \"0000\", \"newPassword\": \"5678\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("USER-LOCK-001"));
        }

        @Test
        @DisplayName("새 비밀번호가 숫자 4자리가 아니면 400")
        void 새_비밀번호_형식이_틀리면_400() throws Exception {
            mockMvc.perform(patch("/api/users/me/lock-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"currentPassword\": \"1234\", \"newPassword\": \"56789\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userFacade);
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/me — 회원 탈퇴")
    class WithdrawUser {

        @Test
        @DisplayName("정상 탈퇴 시 200 반환 및 세션 무효화")
        void withdrawUser_success_returns200() throws Exception {
            doNothing().when(userFacade).withdrawUser(loginUserId);

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).withdrawUser(loginUserId);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 탈퇴 시 400 반환")
        void withdrawUser_userNotFound_returns400() throws Exception {
            doThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."))
                    .when(userFacade)
                    .withdrawUser(any(UUID.class));

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-001"));
        }

        @Test
        @DisplayName("미인증 상태에서 탈퇴 시도 시 400 반환")
        void withdrawUser_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }

        @Test
        @DisplayName("탈퇴 사유 누락 시 400 반환")
        void withdrawUser_reasonCodeMissing_returns400() throws Exception {
            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("기타 사유 선택 시 상세 사유 미입력이면 400 반환")
        void withdrawUser_otherReasonWithoutDetail_returns400() throws Exception {
            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"OTHER\"}"))
                    .andExpect(status().isBadRequest());
        }
    }
}
