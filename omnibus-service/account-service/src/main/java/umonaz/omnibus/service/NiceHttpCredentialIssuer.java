package umonaz.omnibus.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.credential.NiceCredential;
import umonaz.omnibus.account.domain.credential.NiceCredentialFoundation;
import umonaz.omnibus.account.domain.credential.NiceKeyMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymMetricKey;
import umonaz.omnibus.account.service.NiceCredentialIssuer;
import umonaz.omnibus.client.error.APIM;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.request.NiceAuthRequest;
import umonaz.omnibus.client.response.NiceAuthResponseBody;
import umonaz.omnibus.client.response.NiceAuthResponsePayload;

@Service
public class NiceHttpCredentialIssuer implements NiceCredentialIssuer{

    private final WebClient webClient;

    private final NiceProperties niceProperties;

    private final ObjectMapper objectMapper;
    
    public NiceHttpCredentialIssuer( WebClient webClient, NiceProperties niceProperties ){
        this.webClient = webClient;
        this.niceProperties = niceProperties;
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
                                
                                // DTO를 활용해 대칭키 생성
                                NiceSymMetricKey niceSymMetricKey = generateSymmetricKey( niceKey );

                                // 대칭키를 사용하여 각각 패턴에 맞게 암호화 진행
                                NiceCredentialFoundation niceCredentialFoundation = encryptedKeyMaterial( responseBody ,niceSymMetricKey );

                                // 최종적으로 NiceCredential 생성
                                NiceCredential niceCredential = generateNiceCredential( niceCredentialFoundation, responseBody );

                                return Mono.just( niceCredential );
                            }
                            else{
                                throw new UnsupportedOperationException("client 아직 구현중입니다!");
                            }
                        });
    }


    @Override
    public NiceSymMetricKey generateSymmetricKey(NiceKeyMaterial niceKeyMaterial) {
        try{
            final String content = niceKeyMaterial.reqDtim().trim() + niceKeyMaterial.reqNo().trim() + niceKeyMaterial.tokenVal().trim();

            MessageDigest md = MessageDigest.getInstance("SHA-256");
    
            md.update( content.getBytes(StandardCharsets.UTF_8) );
            
            String cipherText = Base64.getEncoder().encodeToString( md.digest() );
    
            return NiceSymMetricKey.builder()
                                   .key( cipherText.substring(0,16) )
                                   .iv( cipherText.substring(cipherText.length()-16) )
                                   .hmacKey( cipherText.substring(0,32) )
                                   .build();
        }
        catch(Exception exception){
            exception.getStackTrace();
            throw new UnsupportedOperationException("encryptSHA256 아직 구현중입니다!");
        }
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
    public NiceCredentialFoundation encryptedKeyMaterial( NiceAuthResponseBody niceAuthResponseBody, NiceSymMetricKey niceSymMetricKey ) {
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            final String plain = objectMapper.writeValueAsString( niceProperties.getRequestContext(niceAuthResponseBody) );

            SecretKey secretKey = new SecretKeySpec( niceSymMetricKey.key().getBytes(StandardCharsets.US_ASCII), "AES" );
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init( Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(niceSymMetricKey.iv().getBytes(StandardCharsets.US_ASCII)) );

            String plainEncrypt = Base64.getEncoder().encodeToString( cipher.doFinal(plain.trim().getBytes(StandardCharsets.UTF_8)) );
            
            Mac mac = Mac.getInstance("HmacSHA256");
            secretKey = new SecretKeySpec( niceSymMetricKey.hmacKey().getBytes(StandardCharsets.US_ASCII), "HmacSHA256" );
            mac.init(secretKey);

            String plainHmacEncrypt = Base64.getEncoder().encodeToString(mac.doFinal(plainEncrypt.getBytes(StandardCharsets.US_ASCII)));

            return NiceCredentialFoundation.builder()
                                           .encryptedCipherText( plainEncrypt )
                                           .hmacEncryptedCipherText( plainHmacEncrypt )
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
