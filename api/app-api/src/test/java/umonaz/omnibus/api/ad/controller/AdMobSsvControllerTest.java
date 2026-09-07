package umonaz.omnibus.api.ad.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardSignatureNotVerifiedException;
import umonaz.omnibus.ad.facade.RewardedAdSsvFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;

@DisplayName("AdMobSsvController — AdMob SSV 콜백 수신")
class AdMobSsvControllerTest {

    private MockMvc mockMvc;
    private RewardedAdSsvFacade rewardedAdSsvFacade;

    private UUID loginUserId;
    private UUID doorAdId;

    @BeforeEach
    void setUp() {
        rewardedAdSsvFacade = mock(RewardedAdSsvFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AdMobSsvController(rewardedAdSsvFacade))
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        doorAdId = UUID.randomUUID();

        given(rewardedAdSsvFacade.recordVerification(any()))
                .willReturn(RewardedAdVerification.builder().build());
    }

    private String customData() {
        return "{\"doorAdId\":\"" + doorAdId + "\",\"deleteSource\":\"FEED\"}";
    }

    @Test
    @DisplayName("Google 표준 파라미터를 그대로 받아 넘긴다")
    void passesGoogleParameters() throws Exception {
        mockMvc.perform(get("/api/admob/rewarded/ssv")
                        .param("ad_unit", "ca-app-pub-1/2")
                        .param("reward_amount", "1")
                        .param("reward_item", "flyer")
                        .param("timestamp", "1757000000000")
                        .param("transaction_id", "ssv-transaction-1")
                        .param("user_id", loginUserId.toString())
                        .param("custom_data", customData())
                        .param("signature", "sig")
                        .param("key_id", "3335741209"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        ArgumentCaptor<RewardedAdSsvCallback> captor = ArgumentCaptor.forClass(RewardedAdSsvCallback.class);
        verify(rewardedAdSsvFacade).recordVerification(captor.capture());

        RewardedAdSsvCallback callback = captor.getValue();
        Assertions.assertThat(callback.adUnitId()).isEqualTo("ca-app-pub-1/2");
        Assertions.assertThat(callback.rewardAmount()).isEqualTo(1);
        Assertions.assertThat(callback.rewardItem()).isEqualTo("flyer");
        Assertions.assertThat(callback.timestamp()).isEqualTo(1_757_000_000_000L);
        Assertions.assertThat(callback.transactionId()).isEqualTo("ssv-transaction-1");
        Assertions.assertThat(callback.userId()).isEqualTo(loginUserId.toString());
        Assertions.assertThat(callback.customData()).isEqualTo(customData());
        Assertions.assertThat(callback.signature()).isEqualTo("sig");
        Assertions.assertThat(callback.keyId()).isEqualTo("3335741209");
    }

    @Test
    @DisplayName("서명 대상은 파싱한 값이 아니라 원본 쿼리 문자열이다")
    void passesRawQueryString() throws Exception {
        mockMvc.perform(get("/api/admob/rewarded/ssv")
                        .queryParam("transaction_id", "ssv-transaction-1")
                        .queryParam("signature", "sig")
                        .queryParam("key_id", "1"))
                .andExpect(status().isOk());

        ArgumentCaptor<RewardedAdSsvCallback> captor = ArgumentCaptor.forClass(RewardedAdSsvCallback.class);
        verify(rewardedAdSsvFacade).recordVerification(captor.capture());

        // 재조립하면 인코딩·순서가 Google 이 서명한 원본과 어긋난다. 받은 그대로여야 한다.
        Assertions.assertThat(captor.getValue().rawQueryString())
                .isEqualTo("transaction_id=ssv-transaction-1&signature=sig&key_id=1");
    }

    @Test
    @DisplayName("서명 검증에 실패하면 AD-010(403) 이다")
    void invalidSignatureRespondsForbidden() throws Exception {
        given(rewardedAdSsvFacade.recordVerification(any())).willThrow(new RewardSignatureNotVerifiedException());

        mockMvc.perform(get("/api/admob/rewarded/ssv")
                        .param("transaction_id", "ssv-transaction-1")
                        .param("signature", "sig")
                        .param("key_id", "1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("AD-010"));
    }

    @Test
    @DisplayName("SSV 옵션 없이 온 콜백도 받는다 — user_id·custom_data 는 앱이 넣지 않으면 없다")
    void acceptsCallbackWithoutSsvOptions() throws Exception {
        mockMvc.perform(get("/api/admob/rewarded/ssv")
                        .param("transaction_id", "ssv-transaction-1")
                        .param("signature", "sig")
                        .param("key_id", "1"))
                .andExpect(status().isOk());

        verify(rewardedAdSsvFacade).recordVerification(any());
    }

    @Test
    @DisplayName("transaction_id 가 없으면 처리하지 않는다")
    void rejectsMissingTransactionId() throws Exception {
        mockMvc.perform(get("/api/admob/rewarded/ssv").param("signature", "sig").param("key_id", "1"));

        verifyNoInteractions(rewardedAdSsvFacade);
    }

    @Test
    @DisplayName("signature 가 없으면 처리하지 않는다")
    void rejectsMissingSignature() throws Exception {
        mockMvc.perform(get("/api/admob/rewarded/ssv")
                .param("transaction_id", "ssv-transaction-1")
                .param("key_id", "1"));

        verifyNoInteractions(rewardedAdSsvFacade);
    }
}
