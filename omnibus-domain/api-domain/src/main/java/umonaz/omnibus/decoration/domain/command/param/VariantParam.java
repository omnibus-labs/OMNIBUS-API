package umonaz.omnibus.decoration.domain.command.param;

import lombok.Builder;

@Builder
public record VariantParam(
    String slot,

    String imageId
) {} 
