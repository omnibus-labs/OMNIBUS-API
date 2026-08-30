package umonaz.omnibus.ad.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.DoorAdStatus;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.exception.DoorAdAlreadyDeletedException;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorAd — 문에 붙은 전단지")
class DoorAdTest {

    private static final LocalDateTime ATTACHED_AT = LocalDateTime.of(2026, 8, 30, 8, 0);
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 8, 30, 8, 30);

    @Nested
    @DisplayName("delete — 삭제")
    class Delete {

        @Test
        @DisplayName("행을 지우지 않고 삭제 이력만 남긴다")
        void delete_이력을_남긴다() {
            Users owner = user();
            Users visitor = user();
            DoorAd doorAd = doorAd(owner);

            doorAd.delete(visitor, DeleteSource.FEED, DELETED_AT);

            assertThat(doorAd.getStatus()).isEqualTo(DoorAdStatus.DELETED);
            assertThat(doorAd.isActive()).isFalse();
            assertThat(doorAd.getDeletedBy()).isEqualTo(visitor);
            assertThat(doorAd.getDeleteSource()).isEqualTo(DeleteSource.FEED);
            assertThat(doorAd.deletedAtValue()).isEqualTo(DELETED_AT);
            assertThat(doorAd.getDoorOwner()).isEqualTo(owner);
            assertThat(doorAd.getAttachedAt()).isEqualTo(ATTACHED_AT);
        }

        @Test
        @DisplayName("deleteSource 없이도 지워진다 — 통계 필드가 삭제를 막지 않는다")
        void delete_deleteSource_없어도_삭제() {
            DoorAd doorAd = doorAd(user());

            doorAd.delete(user(), null, DELETED_AT);

            assertThat(doorAd.getStatus()).isEqualTo(DoorAdStatus.DELETED);
            assertThat(doorAd.getDeleteSource()).isNull();
        }

        @Test
        @DisplayName("이미 지워진 전단지를 다시 지우면 먼저 지운 사람의 이력을 덮지 않고 막는다")
        void delete_이미삭제됨_예외() {
            Users first = user();
            DoorAd doorAd = doorAd(user());
            doorAd.delete(first, DeleteSource.MY_DOOR, DELETED_AT);

            Users second = user();
            assertThatThrownBy(() -> doorAd.delete(second, DeleteSource.FEED, DELETED_AT.plusMinutes(1)))
                    .isInstanceOf(DoorAdAlreadyDeletedException.class);

            assertThat(doorAd.getDeletedBy()).isEqualTo(first);
            assertThat(doorAd.deletedAtValue()).isEqualTo(DELETED_AT);
        }
    }

    @Nested
    @DisplayName("isDeletedByOwner — 문 주인 본인이 지웠는지")
    class IsDeletedByOwner {

        @Test
        @DisplayName("문 주인이 직접 지우면 true — 자기가 한 일을 자기에게 알리지 않는다")
        void 문주인_본인() {
            Users owner = user();
            DoorAd doorAd = doorAd(owner);

            doorAd.delete(owner, DeleteSource.MY_DOOR, DELETED_AT);

            assertThat(doorAd.isDeletedByOwner()).isTrue();
        }

        @Test
        @DisplayName("피드 방문자가 지우면 false")
        void 방문자() {
            DoorAd doorAd = doorAd(user());

            doorAd.delete(user(), DeleteSource.FEED, DELETED_AT);

            assertThat(doorAd.isDeletedByOwner()).isFalse();
        }

        @Test
        @DisplayName("아직 붙어 있으면 false")
        void 삭제전() {
            assertThat(doorAd(user()).isDeletedByOwner()).isFalse();
        }
    }

    @Test
    @DisplayName("붙어 있는 동안 삭제 시각은 비어 있다")
    void deletedAtValue_삭제전_null() {
        assertThat(doorAd(user()).deletedAtValue()).isNull();
    }

    private static DoorAd doorAd(final Users owner) {
        return DoorAd.builder()
                .id(UUID.randomUUID())
                .door(Door.builder().id(UUID.randomUUID()).build())
                .doorOwner(owner)
                .adImage(AdImage.builder().id(UUID.randomUUID()).build())
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(ATTACHED_AT)
                .build();
    }

    private static Users user() {
        return Users.builder().id(UUID.randomUUID()).build();
    }
}
