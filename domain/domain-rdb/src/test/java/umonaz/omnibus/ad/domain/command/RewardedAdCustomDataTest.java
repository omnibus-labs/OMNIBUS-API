package umonaz.omnibus.ad.domain.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;

@DisplayName("RewardedAdCustomData — SSV custom_data 해석")
class RewardedAdCustomDataTest {

    private static final UUID DOOR_AD_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    private static final UUID TARGET_USER_ID = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");

    @Test
    @DisplayName("앱·서버가 합의한 형태를 읽는다")
    void parsesContract() {
        RewardedAdCustomData parsed =
                RewardedAdCustomData.parse("{\"doorAdId\":\"" + DOOR_AD_ID + "\",\"deleteSource\":\"FEED\"}");

        assertThat(parsed.doorAdId()).isEqualTo(DOOR_AD_ID);
        assertThat(parsed.deleteSource()).isEqualTo(DeleteSource.FEED);
    }

    @Test
    @DisplayName("기능 구분과 대상을 읽는다 — 결제의 상품 id 자리를 이 두 값이 대신한다")
    void parsesPurchaseTypeAndTarget() {
        RewardedAdCustomData parsed =
                RewardedAdCustomData.parse("{\"purchaseType\":\"KNOCK\",\"targetUserId\":\"" + TARGET_USER_ID + "\"}");

        assertThat(parsed.purchaseType()).isEqualTo(RewardPurchaseType.KNOCK);
        assertThat(parsed.targetUserId()).isEqualTo(TARGET_USER_ID);
    }

    @Test
    @DisplayName("대상이 없는 기능은 targetUserId 없이 온다")
    void parsesContextFreeType() {
        RewardedAdCustomData parsed = RewardedAdCustomData.parse("{\"purchaseType\":\"PAID_ERASER\"}");

        assertThat(parsed.purchaseType()).isEqualTo(RewardPurchaseType.PAID_ERASER);
        assertThat(parsed.targetUserId()).isNull();
    }

    @Test
    @DisplayName("purchaseType 이 없고 doorAdId 만 있으면 전단지 삭제로 읽는다 — 예전 앱 빌드의 리워드가 죽지 않는다")
    void legacyCustomDataFallsBackToDoorAdDelete() {
        RewardedAdCustomData parsed =
                RewardedAdCustomData.parse("{\"doorAdId\":\"" + DOOR_AD_ID + "\",\"deleteSource\":\"MY_DOOR\"}");

        assertThat(parsed.purchaseType()).isEqualTo(RewardPurchaseType.DOOR_AD_DELETE);
    }

    @Test
    @DisplayName("모르는 purchaseType 은 비운다 — 전단지로 떨어뜨리면 다른 기능의 리워드가 전단지에 쓰인다")
    void unknownPurchaseTypeIsEmptyNotDoorAd() {
        RewardedAdCustomData parsed =
                RewardedAdCustomData.parse("{\"purchaseType\":\"POSTIT_GOLD\",\"doorAdId\":\"" + DOOR_AD_ID + "\"}");

        assertThat(parsed.purchaseType()).isNull();
    }

    @Test
    @DisplayName("purchaseType 은 대소문자를 가리지 않는다")
    void purchaseTypeIsCaseInsensitive() {
        assertThat(RewardedAdCustomData.parse("{\"purchaseType\":\"doodle\"}").purchaseType())
                .isEqualTo(RewardPurchaseType.DOODLE);
    }

    @Test
    @DisplayName("모르는 필드가 더 있어도 읽는다 — 앱이 값을 더해도 계약이 깨지지 않는다")
    void ignoresUnknownFields() {
        RewardedAdCustomData parsed = RewardedAdCustomData.parse(
                "{\"doorAdId\":\"" + DOOR_AD_ID + "\",\"deleteSource\":\"MY_DOOR\",\"appVersion\":\"1.2.3\"}");

        assertThat(parsed.doorAdId()).isEqualTo(DOOR_AD_ID);
        assertThat(parsed.deleteSource()).isEqualTo(DeleteSource.MY_DOOR);
    }

    @Test
    @DisplayName("깨진 값에도 예외를 던지지 않는다 — 콜백을 거절하면 Google 이 영영 재시도한다")
    void malformedValuesAreEmptyNotThrown() {
        assertThat(RewardedAdCustomData.parse("not json").doorAdId()).isNull();
        assertThat(RewardedAdCustomData.parse("{\"doorAdId\":\"not-a-uuid\"}").doorAdId())
                .isNull();
        assertThat(RewardedAdCustomData.parse("{\"doorAdId\":\"" + DOOR_AD_ID + "\",\"deleteSource\":\"HOME\"}")
                        .deleteSource())
                .isNull();
    }

    @Test
    @DisplayName("값이 없으면 빈 것으로 둔다 — 앱이 SSV 옵션을 넣지 않은 예전 빌드가 이렇다")
    void blankIsEmpty() {
        assertThat(RewardedAdCustomData.parse(null)).isEqualTo(RewardedAdCustomData.empty());
        assertThat(RewardedAdCustomData.parse("   ")).isEqualTo(RewardedAdCustomData.empty());
    }

    @Test
    @DisplayName("deleteSource 는 대소문자를 가리지 않는다")
    void deleteSourceIsCaseInsensitive() {
        assertThat(RewardedAdCustomData.parse("{\"deleteSource\":\"feed\"}").deleteSource())
                .isEqualTo(DeleteSource.FEED);
    }
}
