package umonaz.omnibus.room.rdb.core.constant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.room.exception.NotSupportedVisitPermissionException;

@DisplayName("VisitPermission")
class VisitPermissionTest {

    private final UUID owner = UUID.randomUUID();
    private final UUID visitor = UUID.randomUUID();

    @Nested
    @DisplayName("모두 개방")
    class OpenToAll {

        @Test
        @DisplayName("인연이 아니어도 들어갈 수 있다")
        void allowsStranger() {
            assertThat(VisitPermission.OPEN_TO_ALL.allows(owner, visitor, false))
                    .isTrue();
        }

        @Test
        @DisplayName("막힐 일이 없어 사유 코드가 없다")
        void hasNoReason() {
            assertThat(VisitPermission.OPEN_TO_ALL.getDeniedReasonCode()).isNull();
        }
    }

    @Nested
    @DisplayName("인연에게만")
    class InyeonOnly {

        @Test
        @DisplayName("인연이면 들어갈 수 있다")
        void allowsInyeon() {
            assertThat(VisitPermission.INYEON_ONLY.allows(owner, visitor, true)).isTrue();
        }

        @Test
        @DisplayName("인연이 아니면 막힌다")
        void blocksStranger() {
            assertThat(VisitPermission.INYEON_ONLY.allows(owner, visitor, false))
                    .isFalse();
            assertThat(VisitPermission.INYEON_ONLY.getDeniedReasonCode()).isEqualTo("FORBIDDEN_NOT_INYEON");
        }

        @Test
        @DisplayName("주인은 인연 여부와 무관하게 들어간다")
        void allowsOwner() {
            assertThat(VisitPermission.INYEON_ONLY.allows(owner, owner, false)).isTrue();
        }
    }

    @Nested
    @DisplayName("나만 보기")
    class PrivateOnly {

        @Test
        @DisplayName("인연이어도 막힌다")
        void blocksInyeon() {
            assertThat(VisitPermission.PRIVATE_ONLY.allows(owner, visitor, true))
                    .isFalse();
            assertThat(VisitPermission.PRIVATE_ONLY.getDeniedReasonCode()).isEqualTo("FORBIDDEN_PRIVATE");
        }

        @Test
        @DisplayName("주인은 자기 방에서 잠기지 않는다")
        void allowsOwner() {
            assertThat(VisitPermission.PRIVATE_ONLY.allows(owner, owner, false)).isTrue();
        }
    }

    @Nested
    @DisplayName("요청 값 해석")
    class Parsing {

        @Test
        @DisplayName("대소문자를 가리지 않는다")
        void ignoresCase() {
            assertThat(VisitPermission.of("inyeon_only")).isEqualTo(VisitPermission.INYEON_ONLY);
        }

        @Test
        @DisplayName("정의되지 않은 값은 도메인 예외로 막는다")
        void rejectsUnknown() {
            assertThatThrownBy(() -> VisitPermission.of("EVERYONE"))
                    .isInstanceOf(NotSupportedVisitPermissionException.class);
        }
    }
}
