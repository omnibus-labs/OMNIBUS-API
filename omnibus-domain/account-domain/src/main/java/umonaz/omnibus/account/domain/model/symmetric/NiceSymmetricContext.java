package umonaz.omnibus.account.domain.model.symmetric;

import lombok.Builder;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;

@Builder
public record NiceSymmetricContext(
    NiceSymmetricSalt niceSymmetricSalt,
    String requestNo
) {

    public static NiceSymmetricContext of(
        NiceSymmetricSalt niceSymmetricSalt,
        String requestNo
    ) {
        return NiceSymmetricContext.builder()
                                    .niceSymmetricSalt( niceSymmetricSalt )
                                    .requestNo( requestNo )
                                    .build();
    }
} 
