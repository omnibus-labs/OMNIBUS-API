package umonaz.omnibus.account.domain.credential;

import lombok.Builder;

/**
 * 5-1) 요청 데이터(reqData)의 JSON 구성					
 * 암호화는 AES128/CBC/PKCS7 패딩 후, Base64 Encoding으로 사용(java jce 이용 시 PKCS5 표기)					
 */
@Builder
public record NiceCredentialFoundation(
    String encryptedCipherText,
    String hmacEncryptedCipherText
) {
}