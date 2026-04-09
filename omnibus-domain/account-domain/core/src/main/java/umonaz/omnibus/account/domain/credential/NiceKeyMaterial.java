package umonaz.omnibus.account.domain.credential;

import lombok.Builder;
import umonaz.omnibus.client.request.data.NiceAuthRequestBody;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

/**
 * 암호화토큰요청 API를 통해 요청 및 응답 받은 값으로 대칭키 생성에 필요한 DTO
 * 대칭키와 무결성키는 암호화토큰요청_API에서 요청(req_dtim, req_no) 및 응답(token_val)값을 SHA-256 암호화방식을 활용해 생성					
 */
@Builder
public record NiceKeyMaterial(
    String reqDtim,
    String reqNo,
    String tokenVal
) {
     public static NiceKeyMaterial of( NiceAuthRequestBody niceAuthRequestBody , NiceAuthResponseBody niceAuthResponseBody ){
        return NiceKeyMaterial.builder()
                              .reqDtim( niceAuthRequestBody.reqDtim() )
                              .reqNo( niceAuthRequestBody.reqNo() )
                              .tokenVal( niceAuthResponseBody.tokenVal() )
                              .build();
    }
} 