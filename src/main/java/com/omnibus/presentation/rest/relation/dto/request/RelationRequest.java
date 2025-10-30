package com.omnibus.presentation.rest.relation.dto.request;

import com.omnibus.domain.relation.Relation;
import com.omnibus.domain.relation.constant.RelationName;
import com.omnibus.domain.relation.constant.Status;
import com.omnibus.infrastructure.annotation.VDUD;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonProperty;


public record RelationRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    RelationName relationName,

    @VDUD( 
    groups = {
        Create.class,
        Update.class
    })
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
    String targetId,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
        Patch.class
    })
    @JsonProperty(value = "relation")
    Status status

) {
    
    public Relation toEntity(){
        return Relation.builder()
                       .relationName(relationName)
                       .status(status)
                       .build();
    }
    
} 
