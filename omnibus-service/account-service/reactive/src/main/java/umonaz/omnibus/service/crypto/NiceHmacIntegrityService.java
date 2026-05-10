package umonaz.omnibus.service.crypto;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.exception.AccountAuthenticationValidationFailedException;
import umonaz.omnibus.account.domain.exception.AccountEncryptionFailedException;
import umonaz.omnibus.account.domain.port.in.HmacIntegrityService;

@Service
public class NiceHmacIntegrityService implements HmacIntegrityService<NiceSymmetricSalt> {

    private static final String ENCRYPT_ALGORITHM = "HmacSHA256";
    private static final ThreadLocal<Mac> macTL = ThreadLocal.withInitial(() -> {
        try {
            return Mac.getInstance(ENCRYPT_ALGORITHM);
        } catch (Exception e) {
            throw new AccountEncryptionFailedException();
        }
    });

    @Override
    public String generateHmac(String plainText, NiceSymmetricSalt salt) {
        try {
            Mac mac = macTL.get();
            SecretKey secretKey = new SecretKeySpec(salt.hmacKey().getBytes(StandardCharsets.US_ASCII), "HmacSHA256");
            mac.init(secretKey);
            return Base64.getEncoder().encodeToString(mac.doFinal(plainText.getBytes(StandardCharsets.US_ASCII)));
        } catch (InvalidKeyException e) {
            throw new AccountEncryptionFailedException();
        }
    }

    @Override
    public boolean verifyHmac(String target, String plainText, String salt) {
        return verify(VerifyHmac.of(target, plainText, salt));
    }

    @Override
    public boolean verifyHmac(VerifyHmac vertifyHmac) {
        return verify(vertifyHmac);
    }

    private boolean verify(final VerifyHmac vertifyHmac) {
        try {
            Mac mac = macTL.get();
            SecretKey secretKey =
                    new SecretKeySpec(vertifyHmac.salt().getBytes(StandardCharsets.US_ASCII), "HmacSHA256");
            mac.init(secretKey);
            return vertifyHmac.target()
                    == Base64.getEncoder()
                            .encodeToString(mac.doFinal(vertifyHmac.plainText().getBytes(StandardCharsets.US_ASCII)));
        } catch (InvalidKeyException e) {
            throw new AccountAuthenticationValidationFailedException();
        }
    }
}
