package umonaz.omnibus.client.admob;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdMobVerifierKeyStore {

    private static final Duration FORCED_REFRESH_INTERVAL = Duration.ofMinutes(5);

    private static final String KEY_ALGORITHM = "EC";

    private final AdMobVerifierKeyClient adMobVerifierKeyClient;
    private final Duration keyCacheTtl;

    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(Snapshot.empty());

    public AdMobVerifierKeyStore(
            final AdMobVerifierKeyClient adMobVerifierKeyClient, final AdMobSsvProperties adMobSsvProperties) {
        this.adMobVerifierKeyClient = adMobVerifierKeyClient;
        this.keyCacheTtl = adMobSsvProperties.keyCacheTtl();
    }

    public Optional<PublicKey> findKey(final long keyId) {
        Snapshot current = snapshot.get();

        if (current.isExpired(keyCacheTtl)) {
            current = refresh(current);
        }

        final PublicKey cached = current.keys().get(keyId);
        if (Objects.nonNull(cached)) {
            return Optional.of(cached);
        }

        if (!current.canForceRefresh()) {
            return Optional.empty();
        }

        return Optional.ofNullable(refresh(current).keys().get(keyId));
    }

    private Snapshot refresh(final Snapshot current) {
        try {
            final Map<Long, PublicKey> parsed = new HashMap<>();
            for (final AdMobVerifierKeysResponse.Key key :
                    adMobVerifierKeyClient.fetchVerifierKeys().keys()) {
                toPublicKey(key).ifPresent(publicKey -> parsed.put(key.keyId(), publicKey));
            }

            if (parsed.isEmpty()) {
                throw new AdMobSsvApiException("no usable admob verifier key");
            }

            final Snapshot refreshed = new Snapshot(Map.copyOf(parsed), Instant.now());
            snapshot.set(refreshed);
            return refreshed;
        } catch (final AdMobSsvApiException e) {
            if (current.keys().isEmpty()) {
                throw e;
            }
            log.warn("[AdMobSsv] 공개키 갱신에 실패해 기존 키를 유지합니다. reason={}", e.getMessage());
            final Snapshot kept = new Snapshot(current.keys(), Instant.now());
            snapshot.set(kept);
            return kept;
        }
    }

    private Optional<PublicKey> toPublicKey(final AdMobVerifierKeysResponse.Key key) {
        if (Objects.isNull(key.keyId()) || Objects.isNull(key.base64())) {
            return Optional.empty();
        }
        try {
            return Optional.of(KeyFactory.getInstance(KEY_ALGORITHM)
                    .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(key.base64()))));
        } catch (final NoSuchAlgorithmException | InvalidKeySpecException | IllegalArgumentException e) {
            log.warn("[AdMobSsv] 공개키 하나를 읽지 못해 건너뜁니다. keyId={}", key.keyId());
            return Optional.empty();
        }
    }

    private record Snapshot(Map<Long, PublicKey> keys, Instant fetchedAt) {

        private static Snapshot empty() {
            return new Snapshot(Map.of(), Instant.EPOCH);
        }

        private boolean isExpired(final Duration ttl) {
            return keys.isEmpty() || Instant.now().isAfter(fetchedAt.plus(ttl));
        }

        private boolean canForceRefresh() {
            return Instant.now().isAfter(fetchedAt.plus(FORCED_REFRESH_INTERVAL));
        }
    }
}
