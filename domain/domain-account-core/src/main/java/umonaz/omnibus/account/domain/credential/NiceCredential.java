package umonaz.omnibus.account.domain.credential;

import lombok.Builder;

@Builder
public record NiceCredential(String transactionId, String authUrl) {}
