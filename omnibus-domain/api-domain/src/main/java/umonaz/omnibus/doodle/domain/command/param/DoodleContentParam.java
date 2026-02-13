package umonaz.omnibus.doodle.domain.command.param;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.doodle.domain.command.field.PathField;
import umonaz.omnibus.doodle.domain.model.vo.DoodleContent;

@Builder
public record DoodleContentParam(
    
    List<PathField> path,

    String color,

    Double width
) {

    public static List<DoodleContent> of(List<DoodleContentParam> doodleContentRequests){
        return doodleContentRequests.stream()
                                    .map(doodleContentRequest -> doodleContentRequest.toEntity())
                                    .collect(Collectors.toList());
    }

    public DoodleContent toEntity(){
        return DoodleContent.builder()
                            .path(
                                path.stream()
                                    .map( p -> p.toEntity() )
                                    .collect(Collectors.toList())
                            )
                            .color(color)
                            .width(width)
                            .build();
    }
} 
