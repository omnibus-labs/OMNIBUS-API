package umonaz.omnibus.account.domain.credential;

import org.springframework.data.redis.core.RedisHash;

import lombok.Builder;

/**
 * 암호화토큰요청_API 요청, 응답값 이용 req_dtim.trim() + req_no.trim() + token_val.trim() 후, Sha256 및 base64 encoding하여 앞에서부터 16byte가 데이터암호화할 대칭키(key)
 * 암호화토큰요청_API 요청, 응답값 이용 req_dtim.trim() + req_no.trim() + token_val.trim() 후, Sha256 및 base64 encoding하여 뒤에서부터 16byte가 데이터암호화할 Initail Vector(iv) 
 * 암호화토큰요청_API 요청, 응답값 이용 req_dtim.trim() + req_no.trim() + token_val.trim() 후, Sha256 및 base64 encoding하여 앞에서부터 32byte가 암호화값 위변조 체크용(hmac_key)
 */
@RedisHash( value =  "nice:")
@Builder
public record NiceSymmetricSalt(
    String key,
    String iv,
    String hmacKey
) {
} 