package umonaz.omnibus.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.credential.NiceCredential;
import umonaz.omnibus.account.domain.credential.NiceCredentialFoundation;
import umonaz.omnibus.account.domain.credential.NiceCredentialMaterial;
import umonaz.omnibus.account.domain.credential.NiceKeyMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.in.HasingService;
import umonaz.omnibus.account.domain.port.in.reactive.ReativeNiceSymmetricKeyService;
import umonaz.omnibus.account.service.NiceCredentialIssuer;
import umonaz.omnibus.client.error.APIM;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.request.NiceAuthRequest;
import umonaz.omnibus.client.response.NiceAuthResponseBody;
import umonaz.omnibus.client.response.NiceAuthResponsePayload;
import umonaz.omnibus.service.crypto.NiceAesCbcCryptoService;
import umonaz.omnibus.service.crypto.NiceHmacIntegrityService;

@Service
public class NiceHttpCredentialFacade implements NiceCredentialIssuer{

    //service
    private final NiceAesCbcCryptoService niceAesCbcCryptoService;
    private final NiceHmacIntegrityService niceHmacIntegrityService;
    private final ReativeNiceSymmetricKeyService reativeNiceSymmetricKeyService;

    @Qualifier("nice")
    private final HasingService hasingService;

    private final WebClient webClient;

    private final NiceProperties niceProperties;

    private final ObjectMapper objectMapper;
    
    public NiceHttpCredentialFacade( 
        WebClient webClient, NiceProperties niceProperties, NiceAesCbcCryptoService niceAesCbcCryptoService,
        NiceHmacIntegrityService niceHmacIntegrityService, @Qualifier("nice") HasingService hasingService,
        ReativeNiceSymmetricKeyService reativeNiceSymmetricKeyService) {
        
        this.webClient = webClient;
        this.niceProperties = niceProperties;
        this.niceAesCbcCryptoService = niceAesCbcCryptoService;
        this.niceHmacIntegrityService = niceHmacIntegrityService;
        this.hasingService = hasingService;
        this.reativeNiceSymmetricKeyService = reativeNiceSymmetricKeyService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Mono<NiceCredential> issue() {
        
        NiceAuthRequest niceAuthRequest = niceProperties.generateNiceAuthRequest();

        return webClient.post()
                        .uri( niceProperties.requestUrl() )
                        .headers(headers -> {
                            headers.setAll( niceAuthRequest.header() );
                        })
                        .contentType( MediaType.APPLICATION_JSON )
                        .bodyValue( niceAuthRequest.body() )
                        .retrieve()
                        .bodyToMono( String.class )
                        .flatMap(response -> {
                            //해당 요청이 유효한지 검증
                            if( validateIssueRequest(response) ){

                                //요청 결과를 받아서 payload(NiceAuthResponsePayload)로 변환
                                NiceAuthResponsePayload responsePayload = convertNicePayload(response);

                                // payload에서 body 추출
                                NiceAuthResponseBody responseBody = responsePayload.dataBody();

                                // 암호화토큰요청 API를 통해 요청 및 응답 받은 값으로 대칭키에 필요한 DTO 생성
                                NiceKeyMaterial niceKey = NiceKeyMaterial.of( niceAuthRequest.body().dataBody(), responseBody );
                                
                                // DTO를 활용해 대칭키(솔트) 생성
                                NiceSymmetricSalt niceSymMetricSalt = generateSymmetricSalt( niceKey );

                                // payload에서 받은 body와 대칭키(솔트)로 NiceCredentialMaterial 생성
                                NiceCredentialMaterial niceCredentialMaterial = NiceCredentialMaterial.of( responseBody, niceSymMetricSalt );

                                return Mono.just( niceCredentialMaterial );
                            }
                            else{
                                throw new UnsupportedOperationException("client 아직 구현중입니다!");
                            }
                        })
                        .flatMap( niceCredentialMaterial -> 
                            //대칭키 Redis 저장
                            reativeNiceSymmetricKeyService.createSymmetricKey( NiceSymmetricKey.of(niceCredentialMaterial) )
                                                          .thenReturn( niceCredentialMaterial )
                        )
                        .flatMap( niceCredentialMaterial -> {

                                //값 추출(재활용)
                                final NiceAuthResponseBody responseBody = niceCredentialMaterial.niceAuthResponseBody();
                                
                                final NiceSymmetricSalt niceSymMetricSalt = niceCredentialMaterial.niceSymMetricSalt();

                                // 대칭키를 사용하여 각각 패턴에 맞게 암호화 진행
                                NiceCredentialFoundation niceCredentialFoundation = encryptedKeyMaterial( NiceCredentialMaterial.of( responseBody, niceSymMetricSalt ) );

                                // 최종적으로 NiceCredential 생성
                                NiceCredential niceCredential = generateNiceCredential( niceCredentialFoundation, responseBody );
                                
                                //대칭키 Redis 저장
                                reativeNiceSymmetricKeyService.createSymmetricKey( NiceSymmetricKey.of( responseBody, niceSymMetricSalt ) );

                                return Mono.just( niceCredential );
                            }
                        );
                        
    }


    @Override
    public NiceSymmetricSalt generateSymmetricSalt( NiceKeyMaterial niceKeyMaterial ) {
        final String content = niceKeyMaterial.reqDtim().trim() + niceKeyMaterial.reqNo().trim() + niceKeyMaterial.tokenVal().trim();
        
        String cipherText = hasingService.hash( content );

        return NiceSymmetricSalt.builder()
                                .key( cipherText.substring(0,16) )
                                .iv( cipherText.substring(cipherText.length()-16) )
                                .hmacKey( cipherText.substring(0,32) )
                                .build();
    }

    public NiceAuthResponsePayload convertNicePayload(final String response){
        try {
            return objectMapper.readValue(response, NiceAuthResponsePayload.class);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            throw new UnsupportedOperationException("provider 아직 구현중입니다! 1");
        }
    }

    @Override
    public NiceCredentialFoundation encryptedKeyMaterial( final NiceCredentialMaterial niceCredentialMaterial ) {
        try{
            final String plain = objectMapper.writeValueAsString( niceProperties.getRequestContext(niceCredentialMaterial.niceAuthResponseBody()) );
            
            final NiceSymmetricSalt niceSymMetricSalt = niceCredentialMaterial.niceSymMetricSalt();

            String aesCryptoPlain = niceAesCbcCryptoService.encrypt( plain, niceSymMetricSalt );
            String hmacCrpyoPlain = niceHmacIntegrityService.generateHmac( aesCryptoPlain, niceSymMetricSalt );

            return NiceCredentialFoundation.builder()
                                           .encryptedCipherText( aesCryptoPlain )
                                           .hmacEncryptedCipherText( hmacCrpyoPlain )
                                           .build();
        }
        catch(Exception exception){
            exception.printStackTrace();
            throw new UnsupportedOperationException("NiceRequestDto 아직 구현중입니다!");
        }
    }

    @Override
    public NiceCredential generateNiceCredential( NiceCredentialFoundation niceCredentialFoundation, NiceAuthResponseBody niceAuthResponseBody ) {
        return NiceCredential.builder()
                             .tokenVersionId( niceAuthResponseBody.tokenVersionId() )
                             .plainEncrypt( niceCredentialFoundation.encryptedCipherText() )
                             .plainHmacEncrypt( niceCredentialFoundation.hmacEncryptedCipherText() )
                             .build();
    }


    public Boolean validateIssueRequest(final String json){
        try {
            Integer status = objectMapper.readTree(json).path("dataHeader").get("GW_RSLT_CD").asInt();
            return status.equals(APIM.NO_ERROR.getGwRSLTCD());
        } catch (JsonProcessingException e) {
            throw new UnsupportedOperationException("provider 아직 구현중입니다! 0 ");
        }
    }



}
