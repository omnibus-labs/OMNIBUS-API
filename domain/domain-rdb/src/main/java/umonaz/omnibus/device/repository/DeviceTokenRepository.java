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

    List<DeviceToken> findAllByUserIdOrderByLastRegisteredAtDesc(UUID userId);

    @Query("select deviceToken.token from DeviceToken deviceToken where deviceToken.user.id = :userId")
    List<String> findTokensByUserId(@Param("userId") UUID userId);

    @Query(
            """
            select deviceToken.token
            from DeviceToken deviceToken
            where deviceToken.user.setting.notificationSetting.eventNoti = true
            """)
    List<String> findTokensOfEventSubscribers();

    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.user.id = :userId and deviceToken.token = :token")
    int deleteByUserIdAndToken(@Param("userId") UUID userId, @Param("token") String token);

    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.user.id = :userId")
    int deleteAllByUserId(@Param("userId") UUID userId);

    @Transactional
    @Modifying
    @Query("delete from DeviceToken deviceToken where deviceToken.token in :tokens")
    int deleteAllByTokenIn(@Param("tokens") Collection<String> tokens);
}
