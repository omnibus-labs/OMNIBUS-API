package umonaz.omnibus.ad.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.DoorAdStatus;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.exception.DoorAdAlreadyDeletedException;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.event.FlyerDeletedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.NotificationSetting;
import umonaz.omnibus.users.domain.model.vo.Setting;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("DeleteDoorAdUseCase — 전단지 삭제")
class DeleteDoorAdUseCaseTest {

    private DoorAdLoader doorAdLoader;
    private DoorAdSaver doorAdSaver;
    private UserLoader userLoader;
    private EventPublisher eventPublisher;
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;
    private DeleteDoorAdUseCase useCase;

    private Door door;
    private Users doorOwner;
    private Users visitor;
    private DoorAd doorAd;

    @BeforeEach
    void setUp() {
        doorAdLoader = mock(DoorAdLoader.class);
        doorAdSaver = mock(DoorAdSaver.class);
        userLoader = mock(UserLoader.class);
        eventPublisher = mock(EventPublisher.class);
        // 보상형 광고 검증은 RewardedAdVerificationGuardTest 가 따로 본다.
        // 여기서는 「통과했을 때 삭제 이력이 어떻게 남는가」만 확인하므로 목으로 세운다.
        rewardedAdVerificationGuard = mock(RewardedAdVerificationGuard.class);
        useCase = new DeleteDoorAdUseCase(
                doorAdLoader, doorAdSaver, userLoader, eventPublisher, rewardedAdVerificationGuard);

        door = Door.builder().id(UUID.randomUUID()).build();
        doorOwner = user(true);
        visitor = user(true);
        doorAd = DoorAd.builder()
                .id(UUID.randomUUID())
                .door(door)
                .doorOwner(doorOwner)
                .adImage(AdImage.builder().id(UUID.randomUUID()).build())
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(LocalDateTime.now().minusHours(12))
                .build();

        given(doorAdLoader.loadById(doorAd.getId())).willReturn(doorAd);
        given(doorAdSaver.execute(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    @Nested
    @DisplayName("삭제 이력")
    class DeletionRecord {

        @Test
        @DisplayName("삭제 실행자와 문 주인을 함께 남긴다 — 보상형 광고 정산의 근거다")
        void 실행자와_문주인을_남긴다() {
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);

            DoorAd deleted = useCase.delete(doorAd.getId(), visitor.getId(), command(DeleteSource.FEED));

            assertThat(deleted.getStatus()).isEqualTo(DoorAdStatus.DELETED);
            assertThat(deleted.getDeletedBy()).isEqualTo(visitor);
            assertThat(deleted.getDoorOwner()).isEqualTo(doorOwner);
            assertThat(deleted.getDoor()).isEqualTo(door);
            assertThat(deleted.getDeleteSource()).isEqualTo(DeleteSource.FEED);
            assertThat(deleted.deletedAtValue()).isNotNull();
            verify(doorAdSaver).execute(doorAd);
        }

        @Test
        @DisplayName("문 주인이 아니어도 지울 수 있다 — 로그인한 사용자면 누구나")
        void 방문자도_삭제가능() {
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);

            assertThat(useCase.delete(doorAd.getId(), visitor.getId(), command(DeleteSource.FEED)))
                    .isNotNull();
        }

        @Test
        @DisplayName("이미 지워진 전단지는 다시 지울 수 없다 — 먼저 지운 사람의 이력이 덮이지 않는다")
        void 이미삭제됨_예외() {
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);
            doorAd.delete(doorOwner, DeleteSource.MY_DOOR, LocalDateTime.now());

            UUID doorAdId = doorAd.getId();
            UUID visitorId = visitor.getId();
            assertThatThrownBy(() -> useCase.delete(doorAdId, visitorId, command(DeleteSource.FEED)))
                    .isInstanceOf(DoorAdAlreadyDeletedException.class);

            assertThat(doorAd.getDeletedBy()).isEqualTo(doorOwner);
            verifyNoInteractions(eventPublisher);
        }
    }

    @Nested
    @DisplayName("「전단지 사라짐」 이벤트")
    class FlyerDeletedNotification {

        @Test
        @DisplayName("방문자가 지우고 문 주인 설정이 켜져 있으면 발행한다")
        void 발행() {
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);

            useCase.delete(doorAd.getId(), visitor.getId(), command(DeleteSource.FEED));

            ArgumentCaptor<FlyerDeletedEvent> captor = ArgumentCaptor.forClass(FlyerDeletedEvent.class);
            verify(eventPublisher).publish(captor.capture());

            FlyerDeletedEvent event = captor.getValue();
            assertThat(event.doorAdId()).isEqualTo(doorAd.getId());
            assertThat(event.doorId()).isEqualTo(door.getId());
            assertThat(event.doorOwnerUserId()).isEqualTo(doorOwner.getId());
            assertThat(event.deletedByUserId()).isEqualTo(visitor.getId());
            assertThat(event.deletedAt()).isNotNull();
        }

        @Test
        @DisplayName("문 주인이 직접 지우면 발행하지 않는다 — 자기가 한 일을 자기에게 알리지 않는다")
        void 본인삭제_생략() {
            given(userLoader.loadById(doorOwner.getId())).willReturn(doorOwner);

            useCase.delete(doorAd.getId(), doorOwner.getId(), command(DeleteSource.MY_DOOR));

            verifyNoInteractions(eventPublisher);
        }

        @Test
        @DisplayName("문 주인이 알림을 꺼 두었으면 발행하지 않는다")
        void 설정_꺼짐_생략() {
            Users optedOutOwner = user(false);
            DoorAd adOnQuietDoor = doorAd.toBuilder().doorOwner(optedOutOwner).build();
            given(doorAdLoader.loadById(adOnQuietDoor.getId())).willReturn(adOnQuietDoor);
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);

            useCase.delete(adOnQuietDoor.getId(), visitor.getId(), command(DeleteSource.FEED));

            verifyNoInteractions(eventPublisher);
        }

        @Test
        @DisplayName("설정이 통째로 비어 있어도 깨지지 않는다 — 기본값(꺼짐)으로 본다")
        void 설정_없음_생략() {
            Users legacyOwner = Users.builder().id(UUID.randomUUID()).build();
            DoorAd adOnLegacyDoor = doorAd.toBuilder().doorOwner(legacyOwner).build();
            given(doorAdLoader.loadById(adOnLegacyDoor.getId())).willReturn(adOnLegacyDoor);
            given(userLoader.loadById(visitor.getId())).willReturn(visitor);

            useCase.delete(adOnLegacyDoor.getId(), visitor.getId(), command(DeleteSource.FEED));

            verifyNoInteractions(eventPublisher);
        }
    }

    private static DoorAdDeleteCommand command(final DeleteSource deleteSource) {
        return new DoorAdDeleteCommand(deleteSource, "ssv-transaction-1", null);
    }

    private static Users user(final boolean flyerDeletedNotification) {
        return Users.builder()
                .id(UUID.randomUUID())
                .setting(Setting.builder()
                        .notificationSetting(NotificationSetting.builder()
                                .flyerDeleted(flyerDeletedNotification)
                                .build())
                        .build())
                .build();
    }
}
