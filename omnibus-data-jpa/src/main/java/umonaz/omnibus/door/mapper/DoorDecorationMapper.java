package umonaz.omnibus.door.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.door.rdb.core.vo.decoration.Gradient;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.service.command.DoorDecorationPatchCommand;
import umonaz.omnibus.door.rdb.service.command.field.PositionField;
import umonaz.omnibus.door.rdb.service.command.param.GradientParam;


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
