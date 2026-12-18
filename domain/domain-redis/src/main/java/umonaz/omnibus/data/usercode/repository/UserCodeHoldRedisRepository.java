package umonaz.omnibus.data.usercode.repository;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

@Repository
@RequiredArgsConstructor
public class UserCodeHoldRedisRepository {

    private static final String SLOT_KEY_PREFIX = "usercode:slot:";
    private static final String HOLD_KEY_PREFIX = "usercode:hold:";
    private static final String USER_KEY_PREFIX = "usercode:user:";
    private static final String FIELD_DELIMITER = "|";

    private final StringRedisTemplate stringRedisTemplate;

    public Optional<UserCodeHold> reserve(final UUID userId, final UserCode userCode) {
        final UUID holdId = UUID.randomUUID();
        final Boolean reserved =
                stringRedisTemplate.opsForValue().setIfAbsent(slotKey(userCode), holdId.toString(), UserCodeHold.TTL);

        if (!Boolean.TRUE.equals(reserved)) {
            return Optional.empty();
        }

        stringRedisTemplate.opsForValue().set(holdKey(holdId), serialize(userId, userCode), UserCodeHold.TTL);
        stringRedisTemplate.opsForValue().set(userKey(userId), holdId.toString(), UserCodeHold.TTL);

        return Optional.of(UserCodeHold.builder()
                .holdId(holdId)
                .userId(userId)
                .userCode(userCode)
                .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                .build());
    }

    public Optional<UserCodeHold> findById(final UUID holdId) {
        final String key = holdKey(holdId);
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key))
                .map(payload -> deserialize(holdId, payload, remainingTtlSeconds(key)));
    }

    public Optional<UserCodeHold> findByUserId(final UUID userId) {
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(userKey(userId)))
                .map(UUID::fromString)
                .flatMap(this::findById);
    }

    public void delete(final UserCodeHold hold) {
        stringRedisTemplate.delete(holdKey(hold.holdId()));
        deleteIfPointsTo(slotKey(hold.userCode()), hold.holdId());
        deleteIfPointsTo(userKey(hold.userId()), hold.holdId());
    }

    private void deleteIfPointsTo(final String key, final UUID holdId) {
        if (Objects.equals(stringRedisTemplate.opsForValue().get(key), holdId.toString())) {
            stringRedisTemplate.delete(key);
        }
    }

    private long remainingTtlSeconds(final String key) {
        final Long ttl = stringRedisTemplate.getExpire(key);
        return Objects.isNull(ttl) || ttl < 0 ? UserCodeHold.TTL.toSeconds() : ttl;
    }

    private String serialize(final UUID userId, final UserCode userCode) {
        return String.join(FIELD_DELIMITER, userId.toString(), userCode.prefix(), userCode.paddedSuffix());
    }

    private UserCodeHold deserialize(final UUID holdId, final String payload, final long remainingTtlSeconds) {
        final String[] fields = payload.split("\\" + FIELD_DELIMITER, -1);
        return UserCodeHold.builder()
                .holdId(holdId)
                .userId(UUID.fromString(fields[0]))
                .userCode(new UserCode(fields[1], UserCode.parseSuffix(fields[2])))
                .expiresAt(OffsetDateTime.now().plusSeconds(remainingTtlSeconds))
                .build();
    }

    private String slotKey(final UserCode userCode) {
        return SLOT_KEY_PREFIX + userCode.prefix() + ":" + userCode.paddedSuffix();
    }

    private String holdKey(final UUID holdId) {
        return HOLD_KEY_PREFIX + holdId;
    }

    private String userKey(final UUID userId) {
        return USER_KEY_PREFIX + userId;
    }
}
