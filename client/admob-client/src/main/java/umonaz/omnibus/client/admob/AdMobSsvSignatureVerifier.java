package umonaz.omnibus.client.admob;

import java.net.URI;
import java.net.URISyntaxException;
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

@Component
@Slf4j
@RequiredArgsConstructor
public class AdMobSsvSignatureVerifier {

    private static final String SIGNATURE_PARAM = "&signature=";

    private static final String SIGNATURE_ALGORITHM = "SHA256withECDSA";

    private final AdMobVerifierKeyStore adMobVerifierKeyStore;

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
            log.warn("[AdMobSsv] 알 수 없는 key_id 입니다. keyId={}", parsedKeyId.get());
            return false;
        }

        return verifySignature(publicKey.get(), contentToVerify.get(), signature);
    }

    private Optional<String> contentToVerify(final String rawQueryString) {
        final Optional<String> decoded = decode(rawQueryString);
        if (decoded.isEmpty()) {
            return Optional.empty();
        }
        final int signatureIndex = decoded.get().lastIndexOf(SIGNATURE_PARAM);
        return signatureIndex < 0 ? Optional.empty() : Optional.of(decoded.get().substring(0, signatureIndex));
    }

    private Optional<String> decode(final String rawQueryString) {
        try {
            return Optional.ofNullable(new URI("https://ssv.invalid/?" + rawQueryString).getQuery());
        } catch (final URISyntaxException e) {
            log.warn("[AdMobSsv] 쿼리 문자열을 URI 로 읽지 못했습니다. cause={}", e.getReason());
            return Optional.empty();
        }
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
            log.warn("[AdMobSsv] 서명 검증에 실패했습니다. cause={}", e.getClass().getSimpleName());
            return false;
        }
    }
}
