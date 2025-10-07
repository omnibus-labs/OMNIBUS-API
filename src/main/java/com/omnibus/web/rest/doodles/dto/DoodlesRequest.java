package com.omnibus.web.rest.doodles.dto;

import java.util.List;
import com.omnibus.domain.doodles.Doodles;
import com.omnibus.web.rest.doodles.dto.nested.DoodleContentRequest;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import static com.omnibus.infra.common.CrudGroup.*;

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
