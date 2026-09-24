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

        // join-table 보유 엔티티는 em.remove() 경로로 개별 삭제해야 연관 행이 정리됨
        secretsRepository.deleteAll(secretsRepository.findAllByUserId(userId));
        timeLineRepository.deleteAll(timeLineRepository.findAllByUserId(userId));

        // 타 도어에 붙인 포스트잇 — authorUser FK가 NOT NULL이므로 유저 삭제 전에 제거
        // 포스트잇은 join-table(postit_hidden_range) 보유 엔티티라 위와 같은 em.remove() 경로로 지운다
        //
        // 남의 문에 남긴 낙서는 지우지 않는다. 낙서가 문당 PNG 한 장이 되면서 작성자별 조각이 남지 않고,
        // 탈퇴자가 그린 선은 이미 그 문의 낙서 한 장에 합성되어 있다. 되돌리려면 문 주인의 낙서를 통째로
        // 지우는 수밖에 없는데, 그것은 남의 데이터다.
        postItRepository.deleteAllByAuthorUser_Id(userId);

        // 타 유저가 이 유저를 대상으로 맺은 관계 — Users.relation cascade 범위 밖
        relationRepository.deleteAllByRelationUserId(userId);

        // 동의 증적 — users 와 FK 로 묶여 있지 않으므로 개인정보 파기 원칙에 따라 명시적으로 지운다
        userConsentHistoryRepository.deleteAllByUserId(userId);

        // 기기 FCM 토큰 — user_id FK 가 NOT NULL 이고 Users 쪽 연관이 없어 cascade 로 따라가지 않는다
        deviceTokenRepository.deleteAllByUserId(userId);

        // 유저 삭제 → CascadeType.ALL: door(postits/CDD), room, image, own relations
        userRepository.delete(user);
    }
}
