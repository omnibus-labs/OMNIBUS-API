package umonaz.omnibus.api.door.request.decoration.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;
import umonaz.omnibus.validator.ValidUUID;

public record VariantRequest(
    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String slot,

    @ValidUUID
    String imageId
) {

    public VariantParam toParam() {
        return VariantParam.builder()
                           .slot(slot)
                           .imageId(imageId)
                           .build();
    } 
} 
