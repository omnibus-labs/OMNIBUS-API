package umonaz.omnibus.service.crypto;


import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;
import umonaz.omnibus.account.domain.credential.NiceSymMetricSalt;
import umonaz.omnibus.account.domain.port.in.CryptoService;

@Service
public class NiceAesCbcCryptoService implements CryptoService<NiceSymMetricSalt> {

    private final static String ENCRYPT_ALGORITHM = "AES/CBC/PKCS5Padding";
    private final static String KEY_ALGORITHM = "AES";

    private final Cipher cipher;

    public NiceAesCbcCryptoService(){
        try{
            this.cipher = Cipher.getInstance( ENCRYPT_ALGORITHM );
        } catch( Exception e ){
            throw new RuntimeException("Failed to initialize NiceAesCbcCryptoService", e);
        }
    }

    @Override
    public String encrypt( String plainText, NiceSymMetricSalt salt ) {
        try {
            //secretkey 생성
            SecretKey secretKey = new SecretKeySpec( salt.key().getBytes(StandardCharsets.US_ASCII), KEY_ALGORITHM );
            cipher.init( Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(salt.iv().getBytes(StandardCharsets.US_ASCII)) );
            return Base64.getEncoder().encodeToString( cipher.doFinal(plainText.trim().getBytes(StandardCharsets.UTF_8)) );
        } catch ( Exception exception ) {
            throw new UnsupportedOperationException("Unimplemented method 'decrypt'");
        }
    }

    @Override
    public String decrypt( String cipherText ) {
        throw new UnsupportedOperationException("Unimplemented method 'decrypt'");
    }

}
