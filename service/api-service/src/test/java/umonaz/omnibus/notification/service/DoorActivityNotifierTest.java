package umonaz.omnibus.notification.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.notification.repository.DoorActivityNotificationRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 알림을 <b>만들지 않는</b> 경우를 고정한다.
 *
 * <p>만드는 경우는 저장 한 번이라 실수가 끼어들 자리가 없지만, 만들지 않아야 하는 경우를 놓치면 사용자가 알아차린다 —
 * 내 문에 내가 쓴 포스트잇으로 뱃지가 차고, 남이 남긴 것이 그 아래로 밀린다.
 *
 * <p>푸시 요청은 알림함 레코드와 같은 조건을 따른다. 알림함에 없는 알림이 잠금화면에만 뜨면 눌러도 찾을 곳이 없다.
 */
@DisplayName("DoorActivityNotifier — 문 활동 알림 생성")
class DoorActivityNotifierTest {

    private DoorActivityNotificationRepository doorActivityNotificationRepository;
    private UserRepository userRepository;
    private EventPublisher eventPublisher;
    private DoorActivityNotifier doorActivityNotifier;

    private UUID doorOwnerUserId;
    private UUID actorUserId;
    private UUID relatedEntityId;
    private UUID savedNotificationId;

    @BeforeEach
    void setUp() {
        doorActivityNotificationRepository = mock(DoorActivityNotificationRepository.class);
        userRepository = mock(UserRepository.class);
        eventPublisher = mock(EventPublisher.class);
        doorActivityNotifier =
                new DoorActivityNotifier(doorActivityNotificationRepository, userRepository, eventPublisher);

        doorOwnerUserId = UUID.randomUUID();
        actorUserId = UUID.randomUUID();
        relatedEntityId = UUID.randomUUID();
        savedNotificationId = UUID.randomUUID();

        given(userRepository.getReferenceById(any())).willReturn(Users.builder().build());
        given(doorActivityNotificationRepository.save(any()))
                .willAnswer(invocation -> ((DoorActivityNotification) invocation.getArgument(0))
                        .toBuilder().id(savedNotificationId).build());
    }

    @Test
    @DisplayName("남의 문에 붙인 포스트잇은 문 주인의 알림함에 남는다")
    void 포스트잇_알림() {
        doorActivityNotifier.notifyPostIt(doorOwnerUserId, actorUserId, relatedEntityId);

        assertThat(저장된_알림().getActivityType()).isEqualTo(DoorActivityType.NEW_POSTIT);
        assertThat(저장된_알림().getRelatedEntityId()).isEqualTo(relatedEntityId);
    }

    @Test
    @DisplayName("남의 문에 남긴 낙서는 낙서 이미지 ID 를 달고 남는다")
    void 낙서_알림() {
        doorActivityNotifier.notifyDoodle(doorOwnerUserId, actorUserId, relatedEntityId);

        assertThat(저장된_알림().getActivityType()).isEqualTo(DoorActivityType.NEW_DOODLE);
        assertThat(저장된_알림().getRelatedEntityId()).isEqualTo(relatedEntityId);
    }

    @Test
    @DisplayName("포스트잇 알림은 문 주인에게 푸시를 요청하고, 탭했을 때 찾을 알림함 ID 를 함께 싣는다")
    void 포스트잇_푸시요청() {
        doorActivityNotifier.notifyPostIt(doorOwnerUserId, actorUserId, relatedEntityId);

        assertThat(요청된_푸시())
                .isEqualTo(new PushRequestedEvent(
                        PushCategory.NEW_POSTIT, doorOwnerUserId, actorUserId, relatedEntityId, savedNotificationId));
    }

    @Test
    @DisplayName("낙서 알림은 NEW_DOODLE 로 푸시를 요청한다")
    void 낙서_푸시요청() {
        doorActivityNotifier.notifyDoodle(doorOwnerUserId, actorUserId, relatedEntityId);

        assertThat(요청된_푸시().category()).isEqualTo(PushCategory.NEW_DOODLE);
    }

    @Test
    @DisplayName("내 문에 내가 남긴 것은 알림도 푸시도 만들지 않는다 — 뱃지가 자기 활동으로 차지 않게")
    void 본인활동_제외() {
        doorActivityNotifier.notifyPostIt(doorOwnerUserId, doorOwnerUserId, relatedEntityId);
        doorActivityNotifier.notifyDoodle(doorOwnerUserId, doorOwnerUserId, relatedEntityId);

        verify(doorActivityNotificationRepository, never()).save(any());
        verify(userRepository, never()).getReferenceById(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    @DisplayName("주인이 없는 문은 받을 사람이 없어 알림도 푸시도 만들지 않는다")
    void 주인없는문_제외() {
        doorActivityNotifier.notifyDoodle(null, actorUserId, relatedEntityId);

        verify(doorActivityNotificationRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    private DoorActivityNotification 저장된_알림() {
        ArgumentCaptor<DoorActivityNotification> captor = ArgumentCaptor.forClass(DoorActivityNotification.class);
        verify(doorActivityNotificationRepository).save(captor.capture());
        return captor.getValue();
    }

    private PushRequestedEvent 요청된_푸시() {
        ArgumentCaptor<PushRequestedEvent> captor = ArgumentCaptor.forClass(PushRequestedEvent.class);
        verify(eventPublisher).publish(captor.capture());
        return captor.getValue();
    }
}
