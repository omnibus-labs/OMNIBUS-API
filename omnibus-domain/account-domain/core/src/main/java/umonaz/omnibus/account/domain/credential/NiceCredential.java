package umonaz.omnibus.account.domain.credential;

import lombok.Builder;

/**
 * 본인인증 인증 폼 모델
 */
@Builder
public record NiceCredential(
    String tokenVersionId,
    String plainEncrypt,
    String plainHmacEncrypt
) {
} 