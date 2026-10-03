package umonaz.omnibus.users.adapter;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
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
    @DisplayName("사용자를 지우기 전에 기기 토큰과 users 를 가리키는 표를 모두 정리한다 — 하나라도 남으면 1451 로 탈퇴가 막힌다")
    void 참조행_먼저() {
        DeviceTokenRepository deviceTokenRepository = mock(DeviceTokenRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        EntityManager entityManager = mock(EntityManager.class);
        Query query = mock(Query.class, RETURNS_SELF);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        UserJpaDeleter userJpaDeleter = new UserJpaDeleter(
                mock(SecretsRepository.class),
                mock(TimeLineRepository.class),
                mock(PostItRepository.class),
                mock(RelationRepository.class),
                mock(UserConsentHistoryRepository.class),
                deviceTokenRepository,
                userRepository,
                entityManager);
        Users user = Users.builder().id(UUID.randomUUID()).build();

        userJpaDeleter.execute(user);

        InOrder order = inOrder(deviceTokenRepository, query, userRepository);
        order.verify(deviceTokenRepository).deleteAllByUserId(user.getId());
        verify(query, times(12)).setParameter("userId", user.getId());
        order.verify(query, times(12)).executeUpdate();
        order.verify(userRepository).delete(user);
    }
}
