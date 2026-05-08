package umonaz.omnibus.service.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.exception.AccountDecryptionFailedException;
import umonaz.omnibus.account.domain.exception.AccountEncryptionFailedException;
import umonaz.omnibus.account.domain.port.in.CryptoService;

@Service
public class NiceAesCbcCryptoService implements CryptoService<NiceSymmetricSalt> {

    private static final String ENCRYPT_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";

    private static final ThreadLocal<Cipher> cipherTL = ThreadLocal.withInitial(() -> {
        try {
            return Cipher.getInstance(ENCRYPT_ALGORITHM);
        } catch (Exception e) {
            throw new AccountEncryptionFailedException();
        }
    });

    @Override
    public String encrypt(String plainText, NiceSymmetricSalt salt) {
        try {
            // secretkey 생성
            Cipher cipher = cipherTL.get();
            SecretKey secretKey = new SecretKeySpec(salt.key().getBytes(StandardCharsets.US_ASCII), KEY_ALGORITHM);
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    new IvParameterSpec(salt.iv().getBytes(StandardCharsets.US_ASCII)));
            return Base64.getEncoder()
                    .encodeToString(cipher.doFinal(plainText.trim().getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new AccountEncryptionFailedException();
        }
    }

    @Override
    public String decrypt(final String cipherText, NiceSymmetricSalt salt) {
        try {
            // secretkey 생성
            Cipher cipher = cipherTL.get();
            SecretKey secretKey = new SecretKeySpec(salt.key().getBytes(StandardCharsets.US_ASCII), KEY_ALGORITHM);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new IvParameterSpec(salt.iv().getBytes(StandardCharsets.US_ASCII)));
            return new String(cipher.doFinal(Base64.getDecoder().decode(cipherText)), "euc-kr");
        } catch (Exception exception) {
            throw new AccountDecryptionFailedException();
        }
    }
}
