package umonaz.omnibus.service.nice;


import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.in.nice.GetNiceSymmetricContextService;
import umonaz.omnibus.account.domain.port.in.nice.NiceVertificationService;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.client.properties.NicePepperProperties;
import umonaz.omnibus.service.crypto.NiceAesCbcCryptoService;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class NiceAccountFacade implements NiceAccountService{

    private final GetNiceSymmetricContextService getNiceSymmetricContextService;
    private final NiceVertificationService niceVertificationService;
    private final NiceAesCbcCryptoService niceAesCbcCryptoService;
    private final ObjectMapper objectMapper;

    private final RestTemplate restTemplate;
    private final NicePepperProperties nicePepperProperties;

    @Override
    public void authenticate(NiceCallbackCommand niceCallbackCommand) {
        NiceSymmetricContext niceSymmetricContext = getNiceSymmetricContextService.execute(  niceCallbackCommand.tokenVersionId() );
       
        niceVertificationService.verify(niceSymmetricContext, niceCallbackCommand);
        // 검증 완료 후 복호화
        String decryptedPayload = niceAesCbcCryptoService.decrypt( niceCallbackCommand.encData(), niceSymmetricContext.niceSymmetricSalt() );

        try {
          NiceVerifiedUser createNiceVerifiedUser = objectMapper.readValue( decryptedPayload, NiceVerifiedUser.class );

          //세션 검증
          niceVertificationService.verify(niceSymmetricContext, createNiceVerifiedUser.requestno() );

          processEnrollUser( createNiceVerifiedUser );
        } catch (JsonProcessingException e) {
          throw new RuntimeException(e);
        }
    }

    //추후 리팩토링
    private void processEnrollUser( final NiceVerifiedUser niceVerifiedUser ){

      restTemplate.postForObject( nicePepperProperties.requestUrl(), niceVerifiedUser, Void.class );
    }
}
