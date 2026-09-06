package umonaz.omnibus.ad.domain.command;

import java.util.Objects;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

/**
 * Google 이 보낸 AdMob SSV 콜백 한 건.
 *
 * <p>Google 표준 쿼리 파라미터를 그대로 옮긴다. 이름을 우리 식으로 바꾸지 않는 것은, 이 값들이 우리가 정한
 * 계약이 아니라 Google 이 정한 계약이기 때문이다. 로그와 문서에서 실제 요청과 대조하려면 이름이 같아야 한다.
 *
 * @param adUnitId {@code ad_unit}
 * @param rewardAmount {@code reward_amount}
 * @param rewardItem {@code reward_item}
 * @param timestamp {@code timestamp} — Google 이 보낸 epoch milliseconds
 * @param transactionId {@code transaction_id} — 앱이 삭제 요청에 그대로 실어 보낼 값
 * @param userId {@code user_id} — 앱이 SSV 옵션에 넣은 로그인 UUID 문자열. 앱이 설정하지 않으면 비어 있다
 * @param customData {@code custom_data} — {@link RewardedAdCustomData} 의 JSON 문자열
 * @param rawQueryString 서명 검증에 쓸 원본 쿼리 문자열. 디코딩·재조립하지 않은 그대로여야 한다
 * @param signature {@code signature} (base64url)
 * @param keyId {@code key_id}
 */
public record RewardedAdSsvCallback(
        String adUnitId,
        Integer rewardAmount,
        String rewardItem,
        Long timestamp,
        String transactionId,
        String userId,
        String customData,
        String rawQueryString,
        String signature,
        String keyId) {

    /**
     * {@code custom_data} 에서 대상 전단지와 삭제 경로를 뽑는다.
     *
     * <p>매번 파싱한다. 필드로 들고 있지 않은 것은 이 레코드가 「받은 그대로」를 담는 자리이고, 해석은 그것과
     * 별개의 일이기 때문이다. 콜백 한 건에 한 번 부르는 호출이라 다시 읽는 비용도 문제가 되지 않는다.
     */
    public RewardedAdCustomData parsedCustomData() {
        return RewardedAdCustomData.parse(customData);
    }

    /**
     * 저장할 수 있는 길이로 자른 {@code custom_data}.
     *
     * <p>길이는 앱이 정하는 값이라 컬럼 상한을 넘을 수 있다. 넘쳤다고 콜백을 거절하면 Google 이 영영 재시도하고
     * 기록이 남지 않으므로, 해석에 쓴 값은 이미 뽑아 둔 채로 원문만 잘라 남긴다.
     */
    public String truncatedCustomData() {
        if (Objects.isNull(customData)) {
            return null;
        }
        return customData.length() <= RewardedAdVerification.MAX_CUSTOM_DATA_LENGTH
                ? customData
                : customData.substring(0, RewardedAdVerification.MAX_CUSTOM_DATA_LENGTH);
    }
}
