package umonaz.omnibus.users.adapter;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import umonaz.omnibus.consent.repository.UserConsentHistoryRepository;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.postit.repository.PostItRepository;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

@DisplayName("UserJpaDeleter — 탈퇴")
class UserJpaDeleterTest {

    @Test
    @DisplayName("사용자를 지우기 전에 기기 토큰을 지운다 — device_tokens.user_id 가 NOT NULL 외래 키다")
    void 기기토큰_먼저() {
        DeviceTokenRepository deviceTokenRepository = mock(DeviceTokenRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        UserJpaDeleter userJpaDeleter = new UserJpaDeleter(
                mock(SecretsRepository.class),
                mock(TimeLineRepository.class),
                mock(PostItRepository.class),
                mock(RelationRepository.class),
                mock(UserConsentHistoryRepository.class),
                deviceTokenRepository,
                userRepository);
        Users user = Users.builder().id(UUID.randomUUID()).build();

        userJpaDeleter.execute(user);

        InOrder order = inOrder(deviceTokenRepository, userRepository);
        order.verify(deviceTokenRepository).deleteAllByUserId(user.getId());
        order.verify(userRepository).delete(user);
    }
}
