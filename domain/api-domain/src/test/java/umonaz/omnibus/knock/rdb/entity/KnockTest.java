package umonaz.omnibus.knock.rdb.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.knock.exception.KnockAlreadyGrantedException;
import umonaz.omnibus.knock.exception.KnockExpiredException;
import umonaz.omnibus.knock.exception.KnockNotOwnedException;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("Knock")
class KnockTest {

    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 8, 29, 10, 0, 0, 0, Knock.KNOCK_ZONE);

    private final UUID knockerUserId = UUID.randomUUID();
    private final UUID doorOwnerUserId = UUID.randomUUID();
    private final UUID strangerUserId = UUID.randomUUID();

    private Users knocker() {
        return Users.builder().id(knockerUserId).name("노크한 사람").build();
    }

    private Users doorOwner() {
        return Users.builder().id(doorOwnerUserId).name("문 주인").build();
    }

    private Knock freeKnock() {
        return Knock.free(knocker(), doorOwner(), NOW);
    }

    @Nested
    @DisplayName("노크 생성")
    class Create {

        @Test
        @DisplayName("무료 노크는 KST 날짜를 남기고 24시간 뒤를 응답 기한으로 잡는다")
        void freeKnockRecordsKstDate() {
            Knock knock = freeKnock();

            assertThat(knock.getFreeKnockedOn()).isEqualTo(LocalDate.of(2026, 8, 29));
            assertThat(knock.getPaymentId()).isNull();
            assertThat(knock.getExpiresAt()).isEqualTo(NOW.toLocalDateTime().plusHours(24));
            assertThat(knock.getKnockedAt()).isEqualTo(NOW.toLocalDateTime());
        }

        @Test
        @DisplayName("유료 노크는 날짜를 남기지 않아 같은 날 여러 번 들어간다")
        void paidKnockLeavesFreeDateEmpty() {
            Knock knock = Knock.paid(knocker(), doorOwner(), "pg_0001", NOW);

            assertThat(knock.getFreeKnockedOn()).isNull();
            assertThat(knock.getPaymentId()).isEqualTo("pg_0001");
            assertThat(knock.getExpiresAt()).isEqualTo(NOW.toLocalDateTime().plusHours(24));
        }

        @Test
        @DisplayName("만들자마자는 허가도 만료도 아니다")
        void startsUngranted() {
            Knock knock = freeKnock();

            assertThat(knock.isGranted()).isFalse();
            assertThat(knock.isExpired(NOW)).isFalse();
            assertThat(knock.getVisitExpiresAt()).isNull();
        }
    }

    @Nested
    @DisplayName("방문 허가")
    class GrantVisit {

        @Test
        @DisplayName("허가 시점부터 24시간 동안 방문할 수 있다")
        void grantsVisitWindow() {
            Knock knock = freeKnock();
            ZonedDateTime grantedAt = NOW.plusHours(3);

            knock.grantBy(doorOwnerUserId, grantedAt);

            assertThat(knock.isGranted()).isTrue();
            assertThat(knock.getGrantedAt()).isEqualTo(grantedAt.toLocalDateTime());
            assertThat(knock.getVisitExpiresAt())
                    .isEqualTo(grantedAt.toLocalDateTime().plusHours(24));
        }

        @Test
        @DisplayName("문 주인이 아니면 허가할 수 없다")
        void rejectsNonOwner() {
            Knock knock = freeKnock();

            assertThatThrownBy(() -> knock.grantBy(knockerUserId, NOW)).isInstanceOf(KnockNotOwnedException.class);

            assertThat(knock.isGranted()).isFalse();
        }

        @Test
        @DisplayName("응답 기한이 지나면 허가할 수 없다")
        void rejectsExpired() {
            Knock knock = freeKnock();

            assertThatThrownBy(() -> knock.grantBy(doorOwnerUserId, NOW.plusHours(24)))
                    .isInstanceOf(KnockExpiredException.class);
        }

        @Test
        @DisplayName("이미 허가한 노크는 다시 허가할 수 없다")
        void rejectsAlreadyGranted() {
            Knock knock = freeKnock();
            knock.grantBy(doorOwnerUserId, NOW);

            assertThatThrownBy(() -> knock.grantBy(doorOwnerUserId, NOW.plusHours(1)))
                    .isInstanceOf(KnockAlreadyGrantedException.class);
        }

        @Test
        @DisplayName("남의 노크인지를 만료·중복보다 먼저 본다")
        void checksOwnershipFirst() {
            Knock knock = freeKnock();

            assertThatThrownBy(() -> knock.grantBy(strangerUserId, NOW.plusHours(48)))
                    .isInstanceOf(KnockNotOwnedException.class);
        }
    }

    @Nested
    @DisplayName("알림 삭제")
    class DeleteNotification {

        @Test
        @DisplayName("문 주인이 지우면 문 주인 쪽만 지워진다")
        void deletesOwnerSide() {
            Knock knock = freeKnock();

            knock.deleteBy(doorOwnerUserId, NOW);

            assertThat(knock.getOwnerDeletedAt()).isEqualTo(NOW.toLocalDateTime());
            assertThat(knock.getKnockerDeletedAt()).isNull();
        }

        @Test
        @DisplayName("노크한 사람이 지우면 노크한 사람 쪽만 지워진다")
        void deletesKnockerSide() {
            Knock knock = freeKnock();

            knock.deleteBy(knockerUserId, NOW);

            assertThat(knock.getKnockerDeletedAt()).isEqualTo(NOW.toLocalDateTime());
            assertThat(knock.getOwnerDeletedAt()).isNull();
        }

        @Test
        @DisplayName("허가한 방문은 알림을 지워도 그대로 살아 있다")
        void keepsGrantedVisit() {
            Knock knock = freeKnock();
            knock.grantBy(doorOwnerUserId, NOW);

            assertThatCode(() -> knock.deleteBy(doorOwnerUserId, NOW.plusMinutes(1)))
                    .doesNotThrowAnyException();

            assertThat(knock.getVisitExpiresAt()).isNotNull();
        }

        @Test
        @DisplayName("양쪽 어디에도 속하지 않으면 지울 수 없다")
        void rejectsStranger() {
            Knock knock = freeKnock();

            assertThatThrownBy(() -> knock.deleteBy(strangerUserId, NOW)).isInstanceOf(KnockNotOwnedException.class);
        }
    }
}
