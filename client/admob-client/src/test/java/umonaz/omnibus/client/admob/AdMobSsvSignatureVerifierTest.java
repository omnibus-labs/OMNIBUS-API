package umonaz.omnibus.client.admob;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 서명 검증기 시험.
 *
 * <p>Google 의 진짜 키를 쓸 수 없으므로 같은 알고리즘(ECDSA P-256 / SHA-256)의 키쌍을 즉석에서 만들어
 * 우리가 서명하고 우리가 검증한다. 확인하려는 것은 「Google 의 키로 통과하는가」가 아니라 <b>서명 대상
 * 문자열을 우리가 정확히 같은 규칙으로 잘라 내는가</b>이고, 그 규칙이 이 클래스의 유일한 판단이다.
 */
@DisplayName("AdMobSsvSignatureVerifier — SSV 서명 검증")
class AdMobSsvSignatureVerifierTest {

    private static final long KEY_ID = 3335741209L;

    private static KeyPair keyPair;

    private AdMobVerifierKeyStore keyStore;
    private AdMobSsvSignatureVerifier verifier;

    @BeforeAll
    static void generateKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        keyPair = generator.generateKeyPair();
    }

    @BeforeEach
    void setUp() {
        keyStore = mock(AdMobVerifierKeyStore.class);
        verifier = new AdMobSsvSignatureVerifier(keyStore);
        given(keyStore.findKey(KEY_ID)).willReturn(Optional.of(keyPair.getPublic()));
    }

    /** Google 이 보내는 모양 그대로 — 서명 대상 뒤에 &signature=, &key_id= 가 붙는다. */
    private String queryString(final String contentToVerify, final String signature) {
        return contentToVerify + "&signature=" + signature + "&key_id=" + KEY_ID;
    }

    private String sign(final String contentToVerify) throws Exception {
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(keyPair.getPrivate());
        signer.update(contentToVerify.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signer.sign());
    }

    /**
     * 콜백이 URL 에 싣는 모양 — 값은 퍼센트 인코딩되어 있다. 앱의 JSON custom_data, 한글 리워드 이름처럼 실제 콜백에서 인코딩되는
     * 값을 일부러 담는다. ASCII 영숫자만 쓰면 인코딩 여부가 결과를 가르지 않아 규칙이 틀려도 테스트가 통과한다.
     */
    private static final String CONTENT = "ad_network=5450213213286189855&ad_unit=1234567890&reward_amount=1"
            + "&reward_item=%EA%B4%91%EA%B3%A0%20%EC%8B%9C%EC%B2%AD"
            + "&timestamp=1757000000000&transaction_id=abc123&user_id=550e8400-e29b-41d4-a716-446655440000"
            + "&custom_data=%7B%22doorAdId%22%3A%22b1%22%7D";

    /** Google 이 실제로 서명하는 문자열 — {@link #CONTENT} 를 디코딩한 것. 테스트가 규칙을 스스로 풀지 않도록 손으로 적는다. */
    private static final String SIGNED_CONTENT = "ad_network=5450213213286189855&ad_unit=1234567890&reward_amount=1"
            + "&reward_item=광고 시청"
            + "&timestamp=1757000000000&transaction_id=abc123&user_id=550e8400-e29b-41d4-a716-446655440000"
            + "&custom_data={\"doorAdId\":\"b1\"}";

    @Test
    @DisplayName("Google 이 서명한 쿼리는 통과한다 — 서명은 디코딩한 문자열에 걸려 있다")
    void validSignaturePasses() throws Exception {
        String signature = sign(SIGNED_CONTENT);

        assertThat(verifier.verify(queryString(CONTENT, signature), signature, String.valueOf(KEY_ID)))
                .isTrue();
    }

    @Test
    @DisplayName("인코딩된 원본에 걸린 서명은 Google 규칙이 아니다 — 예전 구현이 기대하던 모양이라 실패해야 한다")
    void signatureOverEncodedQueryFails() throws Exception {
        String signature = sign(CONTENT);

        assertThat(verifier.verify(queryString(CONTENT, signature), signature, String.valueOf(KEY_ID)))
                .isFalse();
    }

    @Test
    @DisplayName("Tink RewardedAdsVerifierTest 와 같은 벡터 — hello%20world 를 실은 URL 은 hello world 에 서명되어 있다")
    void tinkEncodedQueryVector() throws Exception {
        String signature = sign("foo=hello world&bar=user@gmail.com");

        assertThat(verifier.verify(
                        queryString("foo=hello%20world&bar=user%40gmail.com", signature),
                        signature,
                        String.valueOf(KEY_ID)))
                .isTrue();
    }

    @Test
    @DisplayName("+ 는 공백으로 풀지 않는다 — Tink 와 같은 URI 규칙이고, 폼 디코딩으로 풀면 서명이 맞지 않는다")
    void plusStaysPlus() throws Exception {
        String signature = sign("reward_item=a+b");

        assertThat(verifier.verify(queryString("reward_item=a+b", signature), signature, String.valueOf(KEY_ID)))
                .isTrue();
    }

    @Test
    @DisplayName("서명한 뒤 값을 하나라도 고치면 실패한다 — 이 검증이 막으려는 것이 그것이다")
    void tamperedQueryFails() throws Exception {
        String signature = sign(SIGNED_CONTENT);
        String tampered = CONTENT.replace("reward_amount=1", "reward_amount=99");

        assertThat(verifier.verify(queryString(tampered, signature), signature, String.valueOf(KEY_ID)))
                .isFalse();
    }

    @Test
    @DisplayName("서명 대상은 &signature= 앞까지다 — key_id 는 포함하지 않는다")
    void signsOnlyUpToSignatureParam() throws Exception {
        // 서명 대상에 key_id 까지 넣어 서명하면, 규칙이 어긋나 검증에 실패해야 한다.
        String signature = sign(SIGNED_CONTENT + "&key_id=" + KEY_ID);

        assertThat(verifier.verify(queryString(CONTENT, signature), signature, String.valueOf(KEY_ID)))
                .isFalse();
    }

    @Test
    @DisplayName("값 안에 인코딩된 &signature= 가 섞여 있어도 마지막 파라미터를 기준으로 자른다")
    void picksLastSignatureParam() throws Exception {
        String content = CONTENT + "&extra=%26signature%3Dnot-the-real-one";
        String signature = sign(SIGNED_CONTENT + "&extra=&signature=not-the-real-one");

        assertThat(verifier.verify(queryString(content, signature), signature, String.valueOf(KEY_ID)))
                .isTrue();
    }

    @Test
    @DisplayName("퍼센트 인코딩이 깨진 쿼리는 500 이 아니라 실패로 답한다")
    void malformedEscapeFails() throws Exception {
        String signature = sign("reward_item=%ZZ");

        assertThat(verifier.verify(queryString("reward_item=%ZZ", signature), signature, String.valueOf(KEY_ID)))
                .isFalse();
    }

    @Test
    @DisplayName("모르는 key_id 는 실패로 본다 — 갱신까지 해 봐도 없는 키다")
    void unknownKeyIdFails() throws Exception {
        String signature = sign(SIGNED_CONTENT);
        given(keyStore.findKey(999L)).willReturn(Optional.empty());

        assertThat(verifier.verify(queryString(CONTENT, signature), signature, "999"))
                .isFalse();
    }

    @Test
    @DisplayName("key_id 가 숫자가 아니면 실패한다")
    void nonNumericKeyIdFails() throws Exception {
        String signature = sign(SIGNED_CONTENT);

        assertThat(verifier.verify(queryString(CONTENT, signature), signature, "not-a-number"))
                .isFalse();
    }

    @Test
    @DisplayName("signature 파라미터가 없는 쿼리는 실패한다")
    void missingSignatureParamFails() {
        assertThat(verifier.verify(CONTENT, "whatever", String.valueOf(KEY_ID))).isFalse();
    }

    @Test
    @DisplayName("서명 값이 base64url 이 아니어도 500 이 아니라 실패로 답한다")
    void malformedSignatureFails() {
        assertThat(verifier.verify(
                        queryString(CONTENT, "!!!not-base64!!!"), "!!!not-base64!!!", String.valueOf(KEY_ID)))
                .isFalse();
    }

    @Test
    @DisplayName("값이 비어 있으면 검증하지 않는다")
    void blankInputFails() {
        assertThat(verifier.verify(null, "sig", "1")).isFalse();
        assertThat(verifier.verify("a=b&signature=x", null, "1")).isFalse();
        assertThat(verifier.verify("a=b&signature=x", "sig", " ")).isFalse();
    }

    @Test
    @DisplayName("공개키를 받아 오지 못하면 「서명 실패」가 아니라 예외로 갈라 나간다")
    void keyFetchFailurePropagates() throws Exception {
        String signature = sign(SIGNED_CONTENT);
        given(keyStore.findKey(KEY_ID)).willThrow(new AdMobSsvApiException("unreachable"));

        String queryString = queryString(CONTENT, signature);
        assertThatThrownBy(() -> verifier.verify(queryString, signature, String.valueOf(KEY_ID)))
                .isInstanceOf(AdMobSsvApiException.class);
    }
}
