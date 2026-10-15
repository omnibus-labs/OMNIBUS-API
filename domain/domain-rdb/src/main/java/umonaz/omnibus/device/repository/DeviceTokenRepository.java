package umonaz.omnibus.device.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.device.rdb.entity.DeviceToken;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {

    /**
     * 토큰을 등록하거나 갱신한다. 없으면 넣고, 있으면 주인·플랫폼·등록 시각을 바꾼다.
     *
     * <p>한 문장으로 끝낸다. 앱은 기동할 때와 FCM 이 토큰을 갈아 줄 때 이 API 를 부르는데 두 호출이 거의 동시에 올 수
     * 있다. 조회하고 저장하는 방식이면 두 번째가 유니크 키 위반으로 트랜잭션을 통째로 되돌린다.
     *
     * <p>다른 계정에 묶여 있던 토큰이면 지금 올린 사람에게 옮긴다. 토큰을 가진 기기에서 로그인해 올린 사람이 그 기기의
     * 지금 주인이다. 옮기지 않으면 계정을 바꾼 기기로 이전 계정의 알림이 계속 간다.
     *
     * <p>식별자와 시각을 호출부에서 넘기는 것은 JPA 를 거치지 않는 문장이라 생성기도 감사 리스너도 타지 않기 때문이다.
     * 컬럼 이름을 소문자로 적는 것은 H2 가 대소문자를 가리기 때문이다({@code RoomVisitRepository#recordVisit} 와 같다).
     */
    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert into omnibus.device_tokens
                (device_token_id, created_at, updated_at, user_id, token, platform, last_registered_at)
            values (:id, :now, :now, :userId, :token, :platform, :now)
            on duplicate key update
                user_id = :userId, platform = :platform, last_registered_at = :now, updated_at = :now
            """)
    int register(
            @Param("id") UUID id,
            @Param("userId") UUID userId,
            @Param("token") String token,
            @Param("platform") String platform,
            @Param("now") LocalDateTime now);

    /** 사용자의 토큰을 최근 등록 순으로. 상한을 넘은 토큰을 뒤에서부터 지울 때 쓴다. */
    List<DeviceToken> findAllByUserIdOrderByLastRegisteredAtDesc(UUID userId);

    /** 한 사람에게 보낼 토큰. 엔티티가 아니라 문자열만 뽑는다 — 발송에는 토큰 값만 필요하다. */
    @Query("select deviceToken.token from DeviceToken deviceToken where deviceToken.user.id = :userId")
    List<String> findTokensByUserId(@Param("userId") UUID userId);

    /**
     * 소식 푸시를 받을 토큰. 이벤트 알림({@code eventNoti})을 켠 사람의 것만 읽는다.
     *
     * <p>설정 embeddable 이 통째로 NULL 인 예전 사용자는 {@code = true} 가 참이 되지 않아 빠진다. 켠 적이 없으니 꺼진
     * 것으로 보는 편이 맞다. {@code eventNoti} 는 가입 때 마케팅 동의로 채워지는 값이라 더 그렇다.
     *
     * <p>ponytail: 한 번에 전부 읽는다. 사용자당 토큰 상한이 5개라 수만 명까지는 문자열 목록으로 버틴다. 그 이상이면
     * 페이지로 끊어 읽거나 FCM 토픽 구독으로 옮긴다.
     */
    @Query(
            """
            select deviceToken.token
            from DeviceToken deviceToken
            where deviceToken.user.setting.notificationSetting.eventNoti = true
            """)
    List<String> findTokensOfEventSubscribers();

    /**
     * 내 토큰 하나를 지운다. 기기에서 로그아웃하거나 푸시를 끄는 경로다.
     *
     * <p>사용자로 좁혀 지운다. 토큰 값만으로 지우면 남의 토큰을 넣어 그 사람의 알림을 끊을 수 있다. 지운 건수를
     * 응답에 싣지 않으므로 「내 것이 아니다」와 「없다」가 밖에서 구별되지 않는다.
     */
    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.user.id = :userId and deviceToken.token = :token")
    int deleteByUserIdAndToken(@Param("userId") UUID userId, @Param("token") String token);

    /** 사용자의 토큰을 모두 지운다. 로그아웃(전 기기)과 탈퇴가 쓴다. */
    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.user.id = :userId")
    int deleteAllByUserId(@Param("userId") UUID userId);

    /**
     * FCM 이 「더 이상 쓸 수 없다」고 답한 토큰을 지운다.
     *
     * <p>발송은 커밋 뒤 별도 스레드에서 돌아 둘러싼 트랜잭션이 없다. 그래서 이 메서드가 스스로 트랜잭션을 연다.
     */
    @Transactional
    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.token in :tokens")
    int deleteAllByTokenIn(@Param("tokens") Collection<String> tokens);
}
