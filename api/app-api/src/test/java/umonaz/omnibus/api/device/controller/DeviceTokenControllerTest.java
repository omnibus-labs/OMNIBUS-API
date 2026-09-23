package umonaz.omnibus.api.device.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.device.facade.DeviceTokenFacade;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("DeviceTokenController")
class DeviceTokenControllerTest {

    private static final String PATH = "/api/devices/fcm-token";
    private static final String TOKEN = "dGVzdC10b2tlbg:APA91bH-sample_Token";

    private MockMvc mockMvc;
    private DeviceTokenFacade deviceTokenFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        deviceTokenFacade = mock(DeviceTokenFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DeviceTokenController(deviceTokenFacade))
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
    @DisplayName("토큰 등록·갱신")
    class Register {

        @Test
        @DisplayName("로그인 사용자 앞으로 토큰을 등록한다")
        void registers() throws Exception {
            register("{\"token\":\"" + TOKEN + "\",\"platform\":\"IOS\"}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(deviceTokenFacade).register(loginUserId, TOKEN, DevicePlatform.IOS);
        }

        @Test
        @DisplayName("토큰에 허용하지 않는 문자가 섞이면 저장하지 않는다 — FCM 토큰은 영숫자와 _ : - 뿐이다")
        void rejectsForeignCharacters() throws Exception {
            register("{\"token\":\"abc<script>\",\"platform\":\"ANDROID\"}").andExpect(status().isBadRequest());

            verify(deviceTokenFacade, never()).register(any(), any(), any());
        }

        @Test
        @DisplayName("512자를 넘는 토큰은 저장하지 않는다")
        void rejectsOversizedToken() throws Exception {
            register("{\"token\":\"" + "a".repeat(513) + "\",\"platform\":\"ANDROID\"}")
                    .andExpect(status().isBadRequest());

            verify(deviceTokenFacade, never()).register(any(), any(), any());
        }

        @Test
        @DisplayName("빈 토큰은 저장하지 않는다")
        void rejectsBlankToken() throws Exception {
            register("{\"token\":\" \",\"platform\":\"ANDROID\"}").andExpect(status().isBadRequest());

            verify(deviceTokenFacade, never()).register(any(), any(), any());
        }

        @Test
        @DisplayName("플랫폼이 없거나 모르는 값이면 저장하지 않는다")
        void rejectsUnknownPlatform() throws Exception {
            register("{\"token\":\"" + TOKEN + "\"}").andExpect(status().isBadRequest());
            register("{\"token\":\"" + TOKEN + "\",\"platform\":\"WINDOWS\"}").andExpect(status().isBadRequest());

            verify(deviceTokenFacade, never()).register(any(), any(), any());
        }

        @Test
        @DisplayName("미인증 요청은 저장하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            register("{\"token\":\"" + TOKEN + "\",\"platform\":\"IOS\"}");

            verify(deviceTokenFacade, never()).register(any(), any(), any());
        }

        private ResultActions register(final String body) throws Exception {
            return mockMvc.perform(
                    post(PATH).contentType(MediaType.APPLICATION_JSON).content(body));
        }
    }

    @Nested
    @DisplayName("토큰 해제")
    class Unregister {

        @Test
        @DisplayName("로그인 사용자의 토큰으로 좁혀 지우고, 결과와 무관하게 성공만 내려준다")
        void unregisters() throws Exception {
            unregister("{\"token\":\"" + TOKEN + "\"}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(deviceTokenFacade).unregister(loginUserId, TOKEN);
        }

        @Test
        @DisplayName("형식이 어긋난 토큰으로는 지우지 않는다")
        void rejectsMalformedToken() throws Exception {
            unregister("{\"token\":\"\"}").andExpect(status().isBadRequest());

            verify(deviceTokenFacade, never()).unregister(any(), any());
        }

        private ResultActions unregister(final String body) throws Exception {
            return mockMvc.perform(
                    delete(PATH).contentType(MediaType.APPLICATION_JSON).content(body));
        }
    }
}
