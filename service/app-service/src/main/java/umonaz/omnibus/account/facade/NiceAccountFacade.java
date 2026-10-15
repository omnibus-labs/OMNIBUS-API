package umonaz.omnibus.account.facade;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import umonaz.omnibus.account.crypto.NiceAesGcmCryptoService;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.exception.AccountAuthenticationValidationFailedException;
import umonaz.omnibus.account.domain.exception.AccountNiceApiInternalServerException;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.NiceSymmetricContextDeleter;
import umonaz.omnibus.account.domain.port.in.nice.GetNiceSymmetricContextService;
import umonaz.omnibus.account.domain.port.in.nice.NiceVerificationService;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.request.NiceAuthResultRequest;
import umonaz.omnibus.client.response.NiceAuthResultResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class NiceAccountFacade implements NiceAccountService {

    /** 본인인증 결과 페이로드의 성공 코드. 이 값이 아니면 인증이 끝나지 않은 것이다. */
    private static final String RESULT_CODE_SUCCESS = "0000";

    private final GetNiceSymmetricContextService getNiceSymmetricContextService;
    private final NiceSymmetricContextDeleter niceSymmetricContextDeleter;
    private final NiceVerificationService niceVerificationService;
    private final NiceAesGcmCryptoService niceAesGcmCryptoService;
    private final NiceHttpCredentialFacade niceHttpCredentialFacade;
    private final NiceProperties niceProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 본인인증 콜백을 검증하고 확인된 사용자를 돌려준다.
     *
     * <p>컨텍스트는 읽자마자 지운다. 앞서는 지우지 않아 Redis TTL(600초) 동안 같은 {@code request_no} 로
     * 몇 번이든 이 경로를 다시 탈 수 있었다. {@code request_no} 와 {@code web_transaction_id} 는 콜백 URL 의
     * 쿼리스트링에 실려 오므로 nginx 접근 로그·브라우저 기록·Referer 헤더에 남는다. 그 URL 한 줄을 다시
     * 치면 그 사용자로 로그인된 새 세션이 발급됐다.
     *
     * <p>성공했을 때만이 아니라 <b>읽은 즉시</b> 지운다. 인증 코드를 한 번만 쓰게 하는 규칙은 결과와
     * 무관해야 한다. 성공했을 때만 지우면 실패를 유도해 컨텍스트를 살려 둔 채 재시도할 수 있다.
     * 중간에 실패하면 사용자는 본인인증을 다시 해야 하는데, 이는 OAuth 인가 코드와 같은 성질이다.
     */
    @Override
    public NiceVerifiedUser authenticate(NiceCallbackCommand niceCallbackCommand) {

        // requestNo로 Redis 조회
        NiceSymmetricContext context = getNiceSymmetricContextService.execute(niceCallbackCommand.transactionId());

        // 한 번 꺼낸 컨텍스트는 결과와 무관하게 태운다. 재사용 통로를 여기서 닫는다.
        niceSymmetricContextDeleter.deleteById(niceCallbackCommand.transactionId());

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
            verifyResultCode(verifiedUser);
            return verifiedUser;
        } catch (JsonProcessingException e) {
            throw new AccountAuthenticationValidationFailedException();
        }
    }

    /**
     * 페이로드가 「인증 성공」이라고 말하는지 확인한다.
     *
     * <p>{@code NiceVerifiedUser.resultCode} 는 필드로만 있고 아무도 읽지 않았다. 그때까지 판정은 HMAC
     * 무결성 하나뿐이었는데, 무결성은 「NICE 가 보낸 값이 맞다」만 말할 뿐 「본인확인이 끝났다」를 말하지
     * 않는다. 실패 결과도 같은 키로 서명되어 오므로 무결성 검증은 그대로 통과한다.
     *
     * <p>값이 비어 있으면 통과시킨다. 이 필드가 응답에 늘 실린다는 보장을 문서로 확인하지 못했고, 없을 때
     * 막으면 지금 정상 동작하는 가입 흐름이 통째로 멈춘다. 명시적으로 실패라고 적혀 온 경우만 거절한다.
     * NICE 와 계약을 확인해 항상 실린다는 것이 확인되면 그때 {@code null} 도 거절로 좁힌다.
     */
    private void verifyResultCode(final NiceVerifiedUser verifiedUser) {
        final String resultCode = verifiedUser.resultCode();

        if (resultCode != null && !RESULT_CODE_SUCCESS.equals(resultCode)) {
            log.warn("[NICE] 본인인증 결과 코드가 성공이 아니다 resultcode={}", resultCode);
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
