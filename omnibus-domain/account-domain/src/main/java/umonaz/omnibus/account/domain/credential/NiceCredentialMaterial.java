package umonaz.omnibus.account.domain.credential;

import lombok.Builder;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

@Builder
public record NiceCredentialMaterial(
    NiceAuthResponseBody niceAuthResponseBody,
    NiceSymmetricSalt niceSymMetricSalt,
    NiceProperties niceProperties
) {

    public static NiceCredentialMaterial of(
        NiceAuthResponseBody niceAuthResponseBody,
        NiceSymmetricSalt niceSymMetricSalt,
        NiceProperties niceProperties
    ) {
        return NiceCredentialMaterial.builder()
                                     .niceAuthResponseBody( niceAuthResponseBody )
                                     .niceSymMetricSalt( niceSymMetricSalt )
                                     .niceProperties( niceProperties )
                                     .build();
    }
}
