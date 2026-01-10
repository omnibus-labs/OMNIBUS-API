package umonaz.omnibus.account.service;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.credential.NiceCredential;
import umonaz.omnibus.account.domain.credential.NiceCredentialFoundation;
import umonaz.omnibus.account.domain.credential.NiceKeyMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymMetricKey;
import umonaz.omnibus.client.response.NiceAuthResponseBody;
import umonaz.omnibus.client.response.NiceAuthResponsePayload;

public interface NiceCredentialIssuer {

    //나이스 자격(인증)을 발급받기 위한 메소드
    public Mono<NiceCredential> issue();

    /**
     * 암호화토큰요청_API 요청, 응답값을 이용해 대칭키 생성
    */
    public NiceSymMetricKey generateSymmetricKey( NiceKeyMaterial niceKeyMaterial );

    /**
     *  요청 데이터(reqData)의 JSON 구성		
     */
    public NiceCredentialFoundation encryptedKeyMaterial( final NiceAuthResponseBody niceAuthResponseBody, final NiceSymMetricKey niceSymMetricKey );

    /**
    * 본인인증 인증 폼 모델 생성
    */
    public NiceCredential generateNiceCredential( final NiceCredentialFoundation niceCredentialFoundation, final NiceAuthResponseBody niceAuthResponseBody );
} 