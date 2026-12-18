package umonaz.omnibus.account.domain.credential;

import lombok.Builder;

@Builder
public record NiceSymmetricSalt(String key, String hmacKey) {}
