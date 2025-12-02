package umonaz.omnibus.door.rdb.service.command.param;

import lombok.Builder;

@Builder
public record VariantParam(
    String slot,

    String imageId
) {} 
