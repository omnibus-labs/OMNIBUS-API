package umonaz.omnibus.auth.domain;

import lombok.Builder;

@Builder
public record PepperCommand(
    String ciHash,
    String diHash
){}
