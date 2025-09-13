package com.omnibus.web.rest.secrets.dto;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.domain.secrets.constant.SecretsType;
import com.omnibus.infra.validator.CrudGroup.Create;
import com.omnibus.web.rest.secrets.nested.Position;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SecretsRequest(
    String text,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
    })
    SecretsType type,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
    })
    Position position,
    
    @JsonDeserialize(as = LinkedHashSet.class)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Create.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Create.class)
    Set<String> assetIds
) {

    public Secrets toEntity(){
        return Secrets.builder()
                      .text(text)
                      .type(type)
                      .position(position.toEntity())
                      .build();
    }

}
