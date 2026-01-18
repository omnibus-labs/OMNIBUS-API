package umonaz.omnibus.account.domain.credential;

import lombok.Builder;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

@Builder
public record NiceCredentialMaterial(
    NiceAuthResponseBody niceAuthResponseBody,
    NiceSymmetricSalt niceSymMetricSalt
) {

    public static NiceCredentialMaterial of(
        NiceAuthResponseBody niceAuthResponseBody,
        NiceSymmetricSalt niceSymMetricSalt
    ) {
        return NiceCredentialMaterial.builder()
                                     .niceAuthResponseBody( niceAuthResponseBody )
                                     .niceSymMetricSalt( niceSymMetricSalt )
                                     .build();
    }
}
