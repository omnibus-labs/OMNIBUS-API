package com.omnibus.presentation.rest.door.decoration.dto.request.nested;

import com.omnibus.core.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Update;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
) {} 
