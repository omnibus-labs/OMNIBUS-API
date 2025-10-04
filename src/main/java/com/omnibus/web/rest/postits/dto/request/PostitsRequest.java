package com.omnibus.web.rest.postits.dto.request;

import com.omnibus.web.rest.postits.dto.nested.request.PositionRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import static com.omnibus.infra.validator.CrudGroup.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.omnibus.domain.postits.Postits;
import com.omnibus.infra.validator.CrudGroup.Create;
import com.omnibus.infra.validator.CrudGroup.Update;

@Builder
public record PostitsRequest(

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
    String message,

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
    String color,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    PositionRequest positionRequest,

    List<Map<String, Object>> hiddenRanges
) {
    
    public Postits toEntity(){
        return Postits.builder()
                      .message(message)
                      .color(color)
                      .position(positionRequest.toEntity())
                      .hiddenRanges(
                        Objects.isNull(hiddenRanges)?
                        Collections.emptyList():
                        hiddenRanges 
                      )
                      .build();
    }
}
