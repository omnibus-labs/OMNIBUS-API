package umonaz.omnibus.users.adapter;

import jakarta.persistence.EntityManager;
import java.util.List;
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

    /**
     * users 를 외래 키로 가리키지만 엔티티 연관(cascade)으로 따라가지 않는 표. 한 줄이 표 하나다(door_ad 만 두 줄).
     *
     * <p>표가 새로 생길 때 여기에 더하지 않으면 그 표에 행이 있는 사용자만 탈퇴가 1451 로 막힌다. 활동이 없는 신규 가입자는 통과해
     * 한동안 드러나지 않는다. 상대가 있는 기록은 탈퇴자가 어느 쪽이든 지운다(권한·크레딧 포함, 오픈 베타 동안 금전 거래가 아니다).
     * 리워드 콜백 기록과 전단지 삭제자는 남겨야 하는 행이라 참조만 비운다. doodle 은 엔티티 없이 남은 레거시 표다.
     */
    private static final List<String> USER_REFERENCE_CLEANUP = List.of(
            "delete from omnibus.user_blocks where blocker_user_id = :userId or blocked_user_id = :userId",
            "delete from omnibus.knocks where knocker_user_id = :userId or door_owner_user_id = :userId",
            "delete from omnibus.room_visits where owner_user_id = :userId or visitor_user_id = :userId",
            "delete from omnibus.door_activity_notifications where recipient_user_id = :userId or actor_user_id = :userId",
            "delete from omnibus.postit_attach_credits where author_user_id = :userId or door_owner_user_id = :userId",
            "delete from omnibus.postit_owner_only_entitlements where user_id = :userId",
            "delete from omnibus.news_reads where user_id = :userId",
            // 한 행은 phone_number 와 target_user_id 중 하나만 채우므로 target 을 비우지 않고 지운다
            "delete from omnibus.obituary_contacts where owner_user_id = :userId or target_user_id = :userId",
            // 내 문의 전단지는 문이 cascade 로 지워지기 전에 걷는다
            "delete from omnibus.door_ad where door_owner_user_id = :userId",
            "update omnibus.door_ad set deleted_by_user_id = null where deleted_by_user_id = :userId",
            "update omnibus.rewarded_ad_verification set login_user_id = null where login_user_id = :userId",
            "delete from omnibus.doodle where author_user_id = :userId"
                    + " or owner_door_id = (select door_id from omnibus.users where id = :userId)");

    private final SecretsRepository secretsRepository;
    private final TimeLineRepository timeLineRepository;
    private final PostItRepository postItRepository;
    private final RelationRepository relationRepository;
    private final UserConsentHistoryRepository userConsentHistoryRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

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

        USER_REFERENCE_CLEANUP.forEach(sql -> entityManager
                .createNativeQuery(sql)
                .setParameter("userId", userId)
                .executeUpdate());

        // 유저 삭제 → CascadeType.ALL: door(postits/CDD), room, image, own relations
        userRepository.delete(user);
    }
}
