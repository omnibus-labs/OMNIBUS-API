package umonaz.omnibus.ad.domain.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.exception.AdErrorCode;
import umonaz.omnibus.ad.exception.InvalidDeleteSourceException;
import umonaz.omnibus.exception.BusinessException;

@DisplayName("DoorAdDeleteCommand — 삭제 요청 본문 해석")
class DoorAdDeleteCommandTest {

    @Test
    @DisplayName("deleteSource 는 대소문자·공백을 가리지 않는다")
    void of_대소문자_공백_허용() {
        assertThat(DoorAdDeleteCommand.of(" feed ", null, true).deleteSource()).isEqualTo(DeleteSource.FEED);
        assertThat(DoorAdDeleteCommand.of("MY_DOOR", null, null).deleteSource()).isEqualTo(DeleteSource.MY_DOOR);
    }

    @Test
    @DisplayName("deleteSource 가 비어 있으면 값 없음으로 둔다 — 통계 필드라 삭제를 막지 않는다")
    void of_빈값_null() {
        assertThat(DoorAdDeleteCommand.of(null, null, true).deleteSource()).isNull();
        assertThat(DoorAdDeleteCommand.of("  ", null, true).deleteSource()).isNull();
        assertThat(DoorAdDeleteCommand.empty().deleteSource()).isNull();
    }

    @Test
    @DisplayName("모르는 deleteSource 는 조용히 버리지 않고 AD-004 로 알린다")
    void of_모르는값_예외() {
        assertThatThrownBy(() -> DoorAdDeleteCommand.of("HOME", null, true))
                .isInstanceOf(InvalidDeleteSourceException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(AdErrorCode.INVALID_DELETE_SOURCE);
    }

    @Test
    @DisplayName("rewardTransactionId 를 그대로 담는다 — 보상형 광고 검증의 유일한 입력이다")
    void of_리워드_거래식별자_보존() {
        assertThat(DoorAdDeleteCommand.of("FEED", "ssv-transaction-1", null).rewardTransactionId())
                .isEqualTo("ssv-transaction-1");
        assertThat(DoorAdDeleteCommand.empty().rewardTransactionId()).isNull();
    }

    @Test
    @DisplayName("rewardedAdCompleted 는 담기만 한다 — SSV 도입 후 삭제 가부를 가르지 않는다")
    void of_보상형광고_플래그_보존() {
        assertThat(DoorAdDeleteCommand.of("FEED", null, false).rewardedAdCompleted())
                .isFalse();
    }
}
