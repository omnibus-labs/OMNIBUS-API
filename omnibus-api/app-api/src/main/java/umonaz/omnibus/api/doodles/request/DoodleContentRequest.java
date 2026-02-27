package umonaz.omnibus.api.doodles.request;


import static umonaz.omnibus.common.CrudGroup.*;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;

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
    List<PathRequest> path,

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
                                 .path(
                                    path.stream()
                                        .map( PathRequest::toField )
                                        .toList()
                                    )
                                 .color(color)
                                 .width(width)
                                 .build();
    }
} 
