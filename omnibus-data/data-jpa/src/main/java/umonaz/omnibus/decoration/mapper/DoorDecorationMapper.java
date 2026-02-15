package umonaz.omnibus.decoration.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.decoration.domain.command.field.PositionField;
import umonaz.omnibus.decoration.domain.command.param.GradientParam;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.Gradient;
import umonaz.omnibus.decoration.domain.model.vo.Position;


@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DoorDecorationMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    void paintPatchMap(@MappingTarget Paint paint, DoorDecorationPatchCommand DoorDecorationCommand);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "position", source = "handlePosition")
    void handlePatchMap(@MappingTarget Handle handle,  DoorDecorationPatchCommand DoorDecorationCommand);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "asset", ignore = true)
    @Mapping(target = "position", source = "signPosition")
    @Mapping(target = "width", source = "signWidth")
    @Mapping(target = "aspectRatio", source = "signAspectRatio")
    void signPatchMap(@MappingTarget Sign sign, DoorDecorationPatchCommand DoorDecorationCommand); 

    Gradient map(GradientParam gradientCommand);

    Position map(PositionField positionParam);
}
