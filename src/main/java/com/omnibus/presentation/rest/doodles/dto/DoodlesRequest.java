package com.omnibus.presentation.rest.doodles.dto;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.List;
import com.omnibus.domain.doodles.Doodles;
import com.omnibus.presentation.rest.doodles.dto.nested.DoodleContentRequest;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DoodlesRequest(

    @NotEmpty(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
        Create.class,
        Update.class
    })
    List<DoodleContentRequest> doodleLines
) {

    public Doodles toEntity(){
        return Doodles.builder().doodleContents(DoodleContentRequest.of(doodleLines)).build();
    }
    
} 
