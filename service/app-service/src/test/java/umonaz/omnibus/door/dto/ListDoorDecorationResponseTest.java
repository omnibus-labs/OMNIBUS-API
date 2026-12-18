package umonaz.omnibus.door.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.door.domain.model.Door;

@DisplayName("ListDoorDecorationResponse — 꾸미기 카탈로그의 지우개 정책")
class ListDoorDecorationResponseTest {

    @Test
    @DisplayName("도구가 하나도 없어도 지우개 정책은 실린다")
    void 정책은_항상_실린다() {
        assertThat(ListDoorDecorationResponse.of(List.of()).getEraserPolicy()).isNotNull();
    }

    @Test
    @DisplayName("무료 지급 횟수는 문 생성 초기값과 같은 값을 내려준다")
    void 지급_횟수는_초기값과_같다() {
        assertThat(ListDoorDecorationResponse.of(List.of()).getEraserPolicy().freeAllowance())
                .isEqualTo(Door.FREE_ERASER_ALLOWANCE)
                .isEqualTo(Door.builder().build().getEraserCount());
    }

    @Test
    @DisplayName("재충전 주기는 none 이다")
    void 재충전_주기는_없다() {
        assertThat(ListDoorDecorationResponse.of(List.of()).getEraserPolicy().resetPeriod())
                .isEqualTo("none");
    }

    @Test
    @DisplayName("정책에는 잔량·유료 보유 수 같은 사용자별 값이 없다")
    void 정책에는_사용자별_값이_없다() {
        assertThat(EraserPolicyResponse.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .containsExactly("freeAllowance", "resetPeriod");
    }
}
