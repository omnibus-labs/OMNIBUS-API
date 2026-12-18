package umonaz.omnibus.users.adapter;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.consent.repository.UserConsentHistoryRepository;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.device.repository.DeviceTokenRepository;
import umonaz.omnibus.postit.repository.PostItRepository;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserDeleter;
import umonaz.omnibus.users.repository.UserRepository;

@Deleter
@RequiredArgsConstructor
public class UserJpaDeleter implements UserDeleter {

    private final SecretsRepository secretsRepository;
    private final TimeLineRepository timeLineRepository;
    private final PostItRepository postItRepository;
    private final RelationRepository relationRepository;
    private final UserConsentHistoryRepository userConsentHistoryRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final UserRepository userRepository;

    @Override
    public void execute(final Users user) {
        UUID userId = user.getId();

        secretsRepository.deleteAll(secretsRepository.findAllByUserId(userId));
        timeLineRepository.deleteAll(timeLineRepository.findAllByUserId(userId));

        postItRepository.deleteAllByAuthorUser_Id(userId);

        relationRepository.deleteAllByRelationUserId(userId);

        userConsentHistoryRepository.deleteAllByUserId(userId);

        deviceTokenRepository.deleteAllByUserId(userId);

        // 유저 삭제 → CascadeType.ALL: door(postits/CDD), room, image, own relations
        userRepository.delete(user);
    }
}
