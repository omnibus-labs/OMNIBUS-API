package umonaz.omnibus.ad.domain.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;

@DisplayName("RewardedAdCustomData — SSV custom_data 해석")
class RewardedAdCustomDataTest {

    private static final UUID DOOR_AD_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Test
    @DisplayName("앱·서버가 합의한 형태를 읽는다")
    void parsesContract() {
        RewardedAdCustomData parsed =
                RewardedAdCustomData.parse("{\"doorAdId\":\"" + DOOR_AD_ID + "\",\"deleteSource\":\"FEED\"}");

        assertThat(parsed.doorAdId()).isEqualTo(DOOR_AD_ID);
        assertThat(parsed.deleteSource()).isEqualTo(DeleteSource.FEED);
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
