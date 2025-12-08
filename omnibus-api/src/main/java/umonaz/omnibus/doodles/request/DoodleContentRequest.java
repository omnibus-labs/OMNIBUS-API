package umonaz.omnibus.doodles.request;


import java.util.List;
import java.util.Map;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record DoodleContentRequest(
    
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
    List<Map<String,Double>> path,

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
    Double width
) {

    public DoodleContentParam toCommand() {
        return DoodleContentParam.builder()
                                 .path(path)
                                 .color(color)
                                 .width(width)
                                 .build();
    }
} 
