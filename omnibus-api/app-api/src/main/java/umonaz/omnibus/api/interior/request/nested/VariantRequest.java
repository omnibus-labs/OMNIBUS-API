package umonaz.omnibus.api.interior.request.nested;

import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.VariantParam;

@Builder
public record VariantRequest(

    String type,

    String defaultOptionName
) {
    
    public VariantParam toParam() {
        return VariantParam.builder()
                           .type(type)
                           .defaultOptionName(defaultOptionName)
                           .build();
    }
    
} 
