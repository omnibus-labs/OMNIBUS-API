package umonaz.omnibus.account.domain.credential;

import lombok.Builder;
import umonaz.omnibus.client.response.NiceAuthUrlResponse;
import umonaz.omnibus.client.response.NiceTokenResponse;

@Builder
public record NiceKeyMaterial(String ticket, String transactionId, int iterators) {

    public static NiceKeyMaterial of(NiceTokenResponse tokenResponse, NiceAuthUrlResponse authUrlResponse) {
        return NiceKeyMaterial.builder()
                .ticket(tokenResponse.ticket())
                .transactionId(authUrlResponse.transactionId())
                .iterators(tokenResponse.iterators())
                .build();
    }
}
