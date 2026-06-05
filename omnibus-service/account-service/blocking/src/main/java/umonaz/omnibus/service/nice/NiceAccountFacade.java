package umonaz.omnibus.service.nice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.exception.AccountAuthenticationValidationFailedException;
import umonaz.omnibus.account.domain.exception.AccountNiceApiInternalServerException;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.in.nice.GetNiceSymmetricContextService;
import umonaz.omnibus.account.domain.port.in.nice.NiceVerificationService;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.request.NiceAuthResultRequest;
import umonaz.omnibus.client.response.NiceAuthResultResponse;
import umonaz.omnibus.service.crypto.NiceAesGcmCryptoService;

@Service
public class NiceAccountFacade implements NiceAccountService {

    private final GetNiceSymmetricContextService getNiceSymmetricContextService;
    private final NiceVerificationService niceVerificationService;
    private final NiceAesGcmCryptoService niceAesGcmCryptoService;
    private final NiceHttpCredentialFacade niceHttpCredentialFacade;
    private final NiceProperties niceProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public NiceAccountFacade(
            GetNiceSymmetricContextService getNiceSymmetricContextService,
            NiceVerificationService niceVerificationService,
            NiceAesGcmCryptoService niceAesGcmCryptoService,
            NiceHttpCredentialFacade niceHttpCredentialFacade,
            NiceProperties niceProperties,
            RestTemplate restTemplate,
            ObjectMapper objectMapper) {
        this.getNiceSymmetricContextService = getNiceSymmetricContextService;
        this.niceVerificationService = niceVerificationService;
        this.niceAesGcmCryptoService = niceAesGcmCryptoService;
        this.niceHttpCredentialFacade = niceHttpCredentialFacade;
        this.niceProperties = niceProperties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public NiceVerifiedUser authenticate(NiceCallbackCommand niceCallbackCommand) {

        // requestNo로 Redis 조회
        NiceSymmetricContext context = getNiceSymmetricContextService.execute(niceCallbackCommand.transactionId());

        // NICE의 transaction_id를 result API에 전달
        NiceAuthResultResponse resultResponse = requestAuthResult(
                context.accessToken(),
                niceCallbackCommand.webTransactionId(),
                context.niceTransactionId(),
                context.requestNo());

        // PBKDF2 salt = NICE의 transaction_id
        NiceSymmetricSalt salt = niceHttpCredentialFacade.deriveSymmetricSalt(
                context.ticket(), context.niceTransactionId(), context.iterators());

        niceVerificationService.verify(salt, resultResponse.encData(), resultResponse.integrityValue());

        String decryptedPayload = niceAesGcmCryptoService.decrypt(resultResponse.encData(), salt);

        try {
            NiceVerifiedUser verifiedUser = objectMapper.readValue(decryptedPayload, NiceVerifiedUser.class);
            return verifiedUser;
        } catch (JsonProcessingException e) {
            throw new AccountAuthenticationValidationFailedException();
        }
    }

    private NiceAuthResultResponse requestAuthResult(
            String accessToken, String webTransactionId, String niceTransactionId, String requestNo) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, niceProperties.generateBearerAuthHeader(accessToken));
        headers.setContentType(MediaType.APPLICATION_JSON);

        NiceAuthResultRequest requestBody = NiceAuthResultRequest.builder()
                .webTransactionId(webTransactionId)
                .transactionId(niceTransactionId)
                .requestNo(requestNo)
                .build();

        ResponseEntity<String> response = restTemplate.exchange(
                niceProperties.authResultRequestUrl(),
                HttpMethod.POST,
                new HttpEntity<>(requestBody, headers),
                new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new AccountNiceApiInternalServerException();
        }

        try {
            return objectMapper.readValue(response.getBody(), NiceAuthResultResponse.class);
        } catch (JsonProcessingException e) {
            throw new AccountNiceApiInternalServerException();
        }
    }
}
