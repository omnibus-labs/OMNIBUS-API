package umonaz.omnibus.client.admob;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * AdMob SSV 콜백이 정말 Google 이 보낸 것인지 확인한다.
 *
 * <p>규칙은 Google 이 정한 그대로다. 서명 대상은 <b>받은 쿼리 문자열에서 {@code &signature=} 앞까지</b>이고,
 * 알고리즘은 ECDSA/SHA-256, 키는 {@code key_id} 로 고른다.
 *
 * <p>파싱한 값을 다시 조립해 검증하지 않는 것이 핵심이다. 조립하면 인코딩 방식·파라미터 순서가 Google 이 서명한
 * 원본과 한 글자라도 달라지는 순간 정상 콜백이 전부 실패한다. 받은 문자열을 그대로 자른다.
 *
 * @see <a href="https://developers.google.com/admob/android/ssv">AdMob Server-side verification</a>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AdMobSsvSignatureVerifier {

    /**
     * 서명 대상의 끝을 가리키는 표식.
     *
     * <p>Google 은 {@code signature} 와 {@code key_id} 를 <b>항상 이 순서로 마지막에</b> 붙인다. 그래서 이
     * 문자열이 처음 나오는 자리까지가 서명 대상이다.
     */
    private static final String SIGNATURE_PARAM = "&signature=";

    private static final String SIGNATURE_ALGORITHM = "SHA256withECDSA";

    private final AdMobVerifierKeyStore adMobVerifierKeyStore;

    /**
     * 콜백의 서명을 검증한다.
     *
     * @param rawQueryString 디코딩하지 않은 원본 쿼리 문자열 ({@code HttpServletRequest#getQueryString})
     * @param signature 콜백의 {@code signature} 값 (base64url)
     * @param keyId 콜백의 {@code key_id} 값
     * @return 서명이 맞으면 true
     * @throws AdMobSsvApiException 공개키를 받아 오지 못해 판정 자체를 할 수 없는 경우
     */
    public boolean verify(final String rawQueryString, final String signature, final String keyId) {
        if (!StringUtils.hasText(rawQueryString) || !StringUtils.hasText(signature) || !StringUtils.hasText(keyId)) {
            return false;
        }

        final Optional<String> contentToVerify = contentToVerify(rawQueryString);
        if (contentToVerify.isEmpty()) {
            log.warn("[AdMobSsv] 쿼리 문자열에 signature 파라미터가 없습니다.");
            return false;
        }

        final Optional<Long> parsedKeyId = parseKeyId(keyId);
        if (parsedKeyId.isEmpty()) {
            return false;
        }

        final Optional<PublicKey> publicKey = adMobVerifierKeyStore.findKey(parsedKeyId.get());
        if (publicKey.isEmpty()) {
            // 갱신까지 해 봐도 없는 key_id 다. Google 이 서명한 것이 아니라고 본다.
            log.warn("[AdMobSsv] 알 수 없는 key_id 입니다. keyId={}", parsedKeyId.get());
            return false;
        }

        return verifySignature(publicKey.get(), contentToVerify.get(), signature);
    }

    /**
     * 서명 대상 문자열. {@code &signature=} 앞까지다.
     *
     * <p>{@code lastIndexOf} 를 쓴다. 앞쪽 파라미터 값(예: {@code custom_data})에 같은 문자열이 인코딩되지 않은
     * 채 섞여 들어오는 경우에도, 실제 {@code signature} 파라미터는 언제나 마지막에 있기 때문이다.
     */
    private Optional<String> contentToVerify(final String rawQueryString) {
        final int signatureIndex = rawQueryString.lastIndexOf(SIGNATURE_PARAM);
        return signatureIndex < 0 ? Optional.empty() : Optional.of(rawQueryString.substring(0, signatureIndex));
    }

    private Optional<Long> parseKeyId(final String keyId) {
        try {
            return Optional.of(Long.parseLong(keyId.trim()));
        } catch (final NumberFormatException e) {
            log.warn("[AdMobSsv] key_id 가 숫자가 아닙니다.");
            return Optional.empty();
        }
    }

    private boolean verifySignature(final PublicKey publicKey, final String contentToVerify, final String signature) {
        try {
            final Signature verifier = Signature.getInstance(SIGNATURE_ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(contentToVerify.getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.getUrlDecoder().decode(signature));
        } catch (final GeneralSecurityException | IllegalArgumentException e) {
            // 서명이 base64url 이 아니거나 DER 구조가 깨진 경우도 여기로 온다. 모두 「서명이 아니다」로 같다.
            log.warn("[AdMobSsv] 서명 검증에 실패했습니다. cause={}", e.getClass().getSimpleName());
            return false;
        }
    }
}
