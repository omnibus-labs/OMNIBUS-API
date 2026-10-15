package umonaz.omnibus.interior.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.interior.rdb.command.InteriorPatchCommand;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InteriorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "uiProperties", source = "wallUiProperties")
    @Mapping(target = "gradient", source = "wallGradientField")
    @Mapping(target = "aspectRatio", source = "wallAspectRatio")
    void wallPatchMap(@MappingTarget Wall wall, InteriorPatchCommand interiorPatchCommand);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "floorType", source = "floorType")
    @Mapping(target = "pattern", source = "floorPattern")
    @Mapping(target = "aspectRatio", source = "floorAspectRatio")
    void floorPatchMap(@MappingTarget Floor floor, InteriorPatchCommand interiorPatchCommand);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "width", source = "propWidth")
    @Mapping(target = "aspectRatio", source = "propAspectRatio")
    @Mapping(target = "uiProperties", source = "propUiProperties")
    void propPatchMap(@MappingTarget Prop prop, InteriorPatchCommand interiorPatchCommand);
}
