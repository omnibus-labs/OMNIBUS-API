package umonaz.omnibus.users.adapter;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.consent.repository.UserConsentHistoryRepository;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.doodle.repository.DoodleRepository;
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
    private final DoodleRepository doodleRepository;
    private final RelationRepository relationRepository;
    private final UserConsentHistoryRepository userConsentHistoryRepository;
    private final UserRepository userRepository;

    @Override
    public void execute(final Users user) {
        UUID userId = user.getId();
        UUID doorId = user.getDoor() != null ? user.getDoor().getId() : null;

        // join-table 보유 엔티티는 em.remove() 경로로 개별 삭제해야 연관 행이 정리됨
        secretsRepository.deleteAll(secretsRepository.findAllByUserId(userId));
        timeLineRepository.deleteAll(timeLineRepository.findAllByUserId(userId));

        // 타 도어에 붙인 포스트잇/낙서 — authorUser FK가 NOT NULL이므로 유저 삭제 전에 제거
        // 포스트잇도 join-table(postit_hidden_range) 보유 엔티티라 위와 같은 em.remove() 경로로 지운다
        postItRepository.deleteAllByAuthorUser_Id(userId);
        if (doorId != null) {
            doodleRepository.deleteAllByAuthorUserIdExcludingDoor(userId, doorId);
        }

        // 타 유저가 이 유저를 대상으로 맺은 관계 — Users.relation cascade 범위 밖
        relationRepository.deleteAllByRelationUserId(userId);

        // 동의 증적 — users 와 FK 로 묶여 있지 않으므로 개인정보 파기 원칙에 따라 명시적으로 지운다
        userConsentHistoryRepository.deleteAllByUserId(userId);

        // 유저 삭제 → CascadeType.ALL: door(postits/doodles/CDD), room, image, own relations
        userRepository.delete(user);
    }
}
