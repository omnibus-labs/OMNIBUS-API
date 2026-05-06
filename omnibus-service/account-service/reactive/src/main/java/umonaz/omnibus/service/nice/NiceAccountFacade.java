package umonaz.omnibus.service.nice;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.exception.AccountAuthenticationValidationFailedException;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.port.in.nice.GetNiceSymmetricContextService;
import umonaz.omnibus.account.domain.port.in.nice.NiceVerificationService;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.client.properties.NicePepperProperties;
import umonaz.omnibus.service.crypto.NiceAesCbcCryptoService;

@Service
@RequiredArgsConstructor
@Slf4j
public class NiceAccountFacade implements NiceAccountService{

    private final GetNiceSymmetricContextService getNiceSymmetricContextService;
    private final NiceVerificationService niceVertificationService;
    private final NiceAesCbcCryptoService niceAesCbcCryptoService;
    private final ObjectMapper objectMapper;

    private final WebClient webClient;
    private final NicePepperProperties nicePepperProperties;

    @Override
    public Mono<Void> authenticate(NiceCallbackCommand niceCallbackCommand) {
        return getNiceSymmetricContextService.execute(  niceCallbackCommand.tokenVersionId() ) 
                                              // NSC -> NiceSymmetricContext
                                              .doOnNext( NSC -> niceVertificationService.verify(NSC, niceCallbackCommand) )
                                              .flatMap( NSC -> {  
                                                try {
                                                  // 검증 완료 후 복호화
                                                  String decryptedPayload = niceAesCbcCryptoService.decrypt( niceCallbackCommand.encData(), NSC.niceSymmetricSalt() );
                                                  
                                                  NiceVerifiedUser createNiceVerifiedUser = objectMapper.readValue( decryptedPayload, NiceVerifiedUser.class );
                                                  
                                                  //세션 검증
                                                  niceVertificationService.verify(NSC, createNiceVerifiedUser.requestno() );

                                                  return Mono.just( createNiceVerifiedUser );
                                                } catch (Exception e) {
                                                    return Mono.error(new AccountAuthenticationValidationFailedException());
                                                }
                                              }).flatMap(this::processEnrollUser
                                              );     
    }

    //추후 리팩토링
    private Mono<Void> processEnrollUser( final NiceVerifiedUser niceVerifiedUser ){
        return webClient.post()
                        .uri( nicePepperProperties.requestUrl() )
                        .bodyValue( niceVerifiedUser )
                        .retrieve()
                        .bodyToMono( Void.class );

    }
}
