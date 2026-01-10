package umonaz.omnibus.interior.rdb.command.param;

import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;

@Builder
public record VariantParam(

    String type,

    String defaultOptionName
) {
    

    public InteriorVariant toEntity(){
        return InteriorVariant.builder()
                      .type(type)
                      .defaultOptionName(defaultOptionName)
                      .build();
    }
} 
