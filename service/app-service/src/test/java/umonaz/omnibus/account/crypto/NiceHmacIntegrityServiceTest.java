package umonaz.omnibus.account.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.port.in.HmacIntegrityService.VerifyHmac;

@DisplayName("NiceHmacIntegrityService — 무결성 검증")
class NiceHmacIntegrityServiceTest {

    private static final String PLAIN_TEXT = "enc-data-payload";

    private static final NiceSymmetricSalt SALT =
            NiceSymmetricSalt.builder().key("key").hmacKey("hmac-key-0001").build();

    private final NiceHmacIntegrityService service = new NiceHmacIntegrityService();

    @Test
    @DisplayName("같은 키로 만든 값은 통과한다")
    void acceptsMatchingHmac() {
        final String hmac = service.generateHmac(PLAIN_TEXT, SALT);

        assertThat(service.verifyHmac(VerifyHmac.of(hmac, PLAIN_TEXT, SALT.hmacKey())))
                .isTrue();
    }

    @Test
    @DisplayName("한 글자만 달라도 거절한다")
    void rejectsTamperedHmac() {
        final String hmac = service.generateHmac(PLAIN_TEXT, SALT);
        final String tampered = ('A' == hmac.charAt(0) ? 'B' : 'A') + hmac.substring(1);

        assertThat(service.verifyHmac(VerifyHmac.of(tampered, PLAIN_TEXT, SALT.hmacKey())))
                .isFalse();
    }

    @Test
    @DisplayName("본문이 바뀌면 거절한다")
    void rejectsTamperedPlainText() {
        final String hmac = service.generateHmac(PLAIN_TEXT, SALT);

        assertThat(service.verifyHmac(VerifyHmac.of(hmac, PLAIN_TEXT + "x", SALT.hmacKey())))
                .isFalse();
    }

    @Test
    @DisplayName("다른 키로 만든 값은 거절한다")
    void rejectsDifferentKey() {
        final String hmac = service.generateHmac(PLAIN_TEXT, SALT);

        assertThat(service.verifyHmac(VerifyHmac.of(hmac, PLAIN_TEXT, "other-key")))
                .isFalse();
    }

    @Test
    @DisplayName("길이가 다른 값은 예외 없이 거절한다")
    void rejectsDifferentLengthWithoutThrowing() {
        assertThat(service.verifyHmac(VerifyHmac.of("short", PLAIN_TEXT, SALT.hmacKey())))
                .isFalse();
    }
}
