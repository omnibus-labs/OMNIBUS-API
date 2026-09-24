package umonaz.omnibus.api.ad.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.facade.RewardedAdSsvFacade;
import umonaz.omnibus.api.ad.swagger.AdMobSsvControllerSwagger;
import umonaz.omnibus.response.ApiEntity;

/**
 * AdMob 보상형 광고 서버 사이드 검증(SSV) 콜백 수신구.
 *
 * <p>Google 서버가 부르는 자리라 <b>로그인 토큰이 없다.</b> 인증은 요청에 실린 서명이 대신한다 — 서명이 맞으면
 * Google 이 보낸 것이고, 틀리면 누가 보냈든 아무것도 하지 않는다. 이 경로만 인증에서 열려 있으므로
 * {@code SecurityConfig} 에도 그 사실이 적혀 있다.
 *
 * <p>서명 대상은 <b>받은 쿼리 문자열 원본</b>이라 {@link HttpServletRequest} 를 직접 받는다. 스프링이 파싱해 준
 * 값으로 문자열을 다시 조립하면 인코딩 방식과 파라미터 순서가 Google 이 서명한 원본과 어긋나, 정상 콜백이
 * 전부 실패한다. 파싱한 값은 저장용으로만 쓰고, 검증에는 원본을 쓴다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/admob/rewarded")
public class AdMobSsvController implements AdMobSsvControllerSwagger {

    private final RewardedAdSsvFacade rewardedAdSsvFacade;

    @Override
    @RequestMapping(value = "/ssv", method = RequestMethod.GET)
    public ApiEntity<Void> requestRecordRewardedAdSsv(
            @RequestParam(value = "ad_unit", required = false) String adUnit,
            @RequestParam(value = "reward_amount", required = false) Integer rewardAmount,
            @RequestParam(value = "reward_item", required = false) String rewardItem,
            @RequestParam(value = "timestamp", required = false) Long timestamp,
            @RequestParam(value = "transaction_id", required = false) String transactionId,
            @RequestParam(value = "user_id", required = false) String userId,
            @RequestParam(value = "custom_data", required = false) String customData,
            @RequestParam(value = "signature", required = false) String signature,
            @RequestParam(value = "key_id", required = false) String keyId,
            HttpServletRequest httpRequest) {

        rewardedAdSsvFacade.recordVerification(new RewardedAdSsvCallback(
                adUnit,
                rewardAmount,
                rewardItem,
                timestamp,
                transactionId,
                userId,
                customData,
                httpRequest.getQueryString(),
                signature,
                keyId));

        // Google 은 본문을 읽지 않고 200 만 성공으로 본다. 서명이 틀린 콜백도 저장만 하지 않을 뿐 200 이다 —
        // 403 을 내면 AdMob 콘솔의 URL 확인이 막히고, 위조 요청에는 서명 성공 여부를 알려 주는 셈이 된다.
        return ApiEntity.ok();
    }
}
