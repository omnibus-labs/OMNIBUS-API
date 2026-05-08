package umonaz.omnibus.account.domain.service;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.credential.NiceCredential;
import umonaz.omnibus.account.domain.credential.NiceCredentialFoundation;
import umonaz.omnibus.account.domain.credential.NiceCredentialMaterial;
import umonaz.omnibus.account.domain.credential.NiceKeyMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

public interface NiceCredentialIssuer {

    // 나이스 자격(인증)을 발급받기 위한 메소드
    public Mono<NiceCredential> issue();

    /**
     * 암호화토큰요청_API 요청, 응답값을 이용해 대칭키(솔트) 생성
     */
    public NiceSymmetricSalt generateSymmetricSalt(NiceKeyMaterial niceKeyMaterial);

    /**
     *  요청 데이터(reqData)의 JSON 구성
     */
    public NiceCredentialFoundation encryptedKeyMaterial(final NiceCredentialMaterial niceCredentialMaterial);

    /**
     * 본인인증 인증 폼 모델 생성
     */
    public NiceCredential generateNiceCredential(
            final NiceCredentialFoundation niceCredentialFoundation, final NiceAuthResponseBody niceAuthResponseBody);
}
