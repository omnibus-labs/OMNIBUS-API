package umonaz.omnibus.door.request.decoration.nested;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.global.annotation.VDUD;

import static umonaz.omnibus.global.group.CrudGroup.*;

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

    @VDUD
    String imageId
) {

    public VariantParam toParam() {
        return VariantParam.builder()
                           .slot(slot)
                           .imageId(imageId)
                           .build();
    } 
} 
