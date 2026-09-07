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

/**
 * AdMob 공개키 캐시.
 *
 * <p>SSV 콜백은 광고를 본 횟수만큼 들어온다. 콜백마다 Google 을 한 번씩 부르면 우리 응답 시간이 남의 서비스에
 * 묶이고, 그쪽이 느려지는 날 콜백이 밀려 리워드가 통째로 유실된다. 그래서 받아 둔 키를 재사용한다.
 *
 * <p>다시 받아 오는 경우는 둘이다.
 *
 * <ul>
 *   <li>캐시가 {@link AdMobSsvProperties#keyCacheTtl} 만큼 오래됐다 — 가만히 있어도 언젠가는 갱신된다
 *   <li><b>모르는 {@code key_id} 가 왔다</b> — Google 이 키를 새로 낸 직후가 이 모양이다. TTL 을 기다리면
 *       그 사이 콜백이 전부 「위조」로 떨어진다
 * </ul>
 *
 * <p>두 번째 경로에는 하한을 둔다({@link #FORCED_REFRESH_INTERVAL}). 이 엔드포인트는 인증이 없어 누구나
 * 부를 수 있고, 아무 {@code key_id} 나 적어 보내면 그때마다 우리가 Google 로 나가게 된다. 즉 캐시 미스가
 * 곧 <b>외부 호출 증폭기</b>가 된다. 하한이 있으면 아무리 두드려도 그 간격에 한 번만 나간다.
 *
 * <p>키를 저장하는 자리는 {@link AtomicReference} 하나다. 갱신은 통째로 갈아 끼우는 방식이라, 읽는 쪽은
 * 잠금 없이 항상 완성된 목록을 본다. 여러 스레드가 동시에 갱신을 시도하면 마지막 것이 남지만 내용이 같아
 * 문제가 되지 않는다.
 */
@Component
@Slf4j
public class AdMobVerifierKeyStore {

    /** 「모르는 key_id」로 인한 강제 갱신의 최소 간격. 이 시간 안에는 몇 번을 두드려도 한 번만 나간다. */
    private static final Duration FORCED_REFRESH_INTERVAL = Duration.ofMinutes(5);

    /** AdMob SSV 서명은 ECDSA(P-256)다. */
    private static final String KEY_ALGORITHM = "EC";

    private final AdMobVerifierKeyClient adMobVerifierKeyClient;
    private final Duration keyCacheTtl;

    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(Snapshot.empty());

    public AdMobVerifierKeyStore(
            final AdMobVerifierKeyClient adMobVerifierKeyClient, final AdMobSsvProperties adMobSsvProperties) {
        this.adMobVerifierKeyClient = adMobVerifierKeyClient;
        this.keyCacheTtl = adMobSsvProperties.keyCacheTtl();
    }

    /**
     * {@code key_id} 에 해당하는 공개키.
     *
     * <p>비어 있는 결과는 「이 key_id 를 Google 도 모른다」는 뜻이고, 부르는 쪽은 서명 실패로 다뤄야 한다.
     * 받아 오지 못한 경우는 {@link AdMobSsvApiException} 으로 갈라 나가므로 이 둘은 섞이지 않는다.
     *
     * @throws AdMobSsvApiException 캐시가 비어 있는데 공개키를 받아 오지 못한 경우
     */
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
            // 하한 안이다. 다시 나가지 않고 「모르는 키」로 답한다.
            return Optional.empty();
        }

        return Optional.ofNullable(refresh(current).keys().get(keyId));
    }

    /**
     * 공개키를 다시 받아 캐시를 갈아 끼운다.
     *
     * <p>캐시에 이미 키가 있는데 조회가 실패하면 예전 키를 그대로 쓴다. 키는 하루아침에 못 쓰게 되는 값이 아니라,
     * Google 이 잠깐 응답하지 않는다고 멀쩡한 콜백까지 막을 이유가 없다. 캐시가 비어 있을 때만 예외로 올린다.
     */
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
            // 갱신 시각만 미뤄 둔다. 실패할 때마다 매번 나가면 Google 이 죽은 동안 콜백마다 타임아웃이 붙는다.
            final Snapshot kept = new Snapshot(current.keys(), Instant.now());
            snapshot.set(kept);
            return kept;
        }
    }

    /**
     * base64 로 적힌 X.509 SubjectPublicKeyInfo 를 공개키로 바꾼다.
     *
     * <p>하나가 깨져도 나머지는 살린다. 목록에 우리가 다루지 못하는 키가 하나 섞였다고 전체를 버리면, 정작
     * 지금 쓰는 키까지 함께 사라진다.
     */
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

    /**
     * 캐시 한 세대.
     *
     * @param keys key_id → 공개키
     * @param fetchedAt 이 세대를 받아 온 시각. 비어 있으면 아직 한 번도 받지 않았다는 뜻이다
     */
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
