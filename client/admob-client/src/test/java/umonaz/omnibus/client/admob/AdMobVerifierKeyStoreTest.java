package umonaz.omnibus.client.admob;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AdMobVerifierKeyStore — 공개키 캐시")
class AdMobVerifierKeyStoreTest {

    private static final long KEY_ID = 3335741209L;

    private static String publicKeyBase64;

    private AdMobVerifierKeyClient client;

    @BeforeAll
    static void generateKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair keyPair = generator.generateKeyPair();
        publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    @BeforeEach
    void setUp() {
        client = mock(AdMobVerifierKeyClient.class);
    }

    private AdMobVerifierKeyStore store(final Duration ttl) {
        return new AdMobVerifierKeyStore(client, new AdMobSsvProperties(null, null, null, null, ttl, null));
    }

    private AdMobVerifierKeysResponse keys(final long keyId, final String base64) {
        return new AdMobVerifierKeysResponse(List.of(new AdMobVerifierKeysResponse.Key(keyId, base64)));
    }

    @Test
    @DisplayName("처음 물으면 받아 와서 캐시에 채운다")
    void fetchesOnFirstLookup() {
        given(client.fetchVerifierKeys()).willReturn(keys(KEY_ID, publicKeyBase64));

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));

        assertThat(store.findKey(KEY_ID)).isPresent();
        verify(client, times(1)).fetchVerifierKeys();
    }

    @Test
    @DisplayName("캐시가 살아 있는 동안은 다시 받아 오지 않는다")
    void reusesCachedKeys() {
        given(client.fetchVerifierKeys()).willReturn(keys(KEY_ID, publicKeyBase64));

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));
        store.findKey(KEY_ID);
        store.findKey(KEY_ID);
        store.findKey(KEY_ID);

        verify(client, times(1)).fetchVerifierKeys();
    }

    @Test
    @DisplayName("모르는 key_id 를 연달아 물어도 외부 호출은 늘지 않는다 — 인증 없는 경로의 증폭을 막는다")
    void unknownKeyIdDoesNotAmplifyOutboundCalls() {
        given(client.fetchVerifierKeys()).willReturn(keys(KEY_ID, publicKeyBase64));

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));
        store.findKey(KEY_ID);

        for (int i = 0; i < 20; i++) {
            assertThat(store.findKey(999_000L + i)).isEmpty();
        }

        // 방금 받아 온 캐시라 강제 갱신 하한에 걸린다. 첫 조회 때의 한 번이 전부다.
        verify(client, times(1)).fetchVerifierKeys();
    }

    @Test
    @DisplayName("캐시가 비어 있는데 받아 오지 못하면 예외다 — 판정할 수 없음을 숨기지 않는다")
    void emptyCacheAndFetchFailureThrows() {
        willThrow(new AdMobSsvApiException("unreachable")).given(client).fetchVerifierKeys();

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));

        assertThatThrownBy(() -> store.findKey(KEY_ID)).isInstanceOf(AdMobSsvApiException.class);
    }

    @Test
    @DisplayName("갱신에 실패해도 이미 받아 둔 키는 계속 쓴다 — Google 이 잠깐 죽었다고 정상 콜백까지 막지 않는다")
    void keepsExistingKeysWhenRefreshFails() {
        given(client.fetchVerifierKeys()).willReturn(keys(KEY_ID, publicKeyBase64));

        // TTL 0 이라 조회할 때마다 만료로 본다.
        AdMobVerifierKeyStore store = store(Duration.ZERO);
        assertThat(store.findKey(KEY_ID)).isPresent();

        willThrow(new AdMobSsvApiException("unreachable")).given(client).fetchVerifierKeys();

        assertThat(store.findKey(KEY_ID)).isPresent();
    }

    @Test
    @DisplayName("읽을 수 없는 키가 섞여 있어도 나머지는 살린다")
    void skipsUnusableKeys() {
        given(client.fetchVerifierKeys())
                .willReturn(new AdMobVerifierKeysResponse(List.of(
                        new AdMobVerifierKeysResponse.Key(1L, "not-a-key"),
                        new AdMobVerifierKeysResponse.Key(KEY_ID, publicKeyBase64))));

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));

        assertThat(store.findKey(KEY_ID)).isPresent();
        assertThat(store.findKey(1L)).isEmpty();
    }

    @Test
    @DisplayName("쓸 수 있는 키가 하나도 없으면 캐시에 넣지 않는다")
    void allKeysUnusableThrows() {
        given(client.fetchVerifierKeys())
                .willReturn(new AdMobVerifierKeysResponse(List.of(new AdMobVerifierKeysResponse.Key(1L, "not-a-key"))));

        AdMobVerifierKeyStore store = store(Duration.ofHours(6));

        assertThatThrownBy(() -> store.findKey(KEY_ID)).isInstanceOf(AdMobSsvApiException.class);
    }
}
