package com.omnibus.domain.interior.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.Wall;
import com.omnibus.presentation.rest.interior.dto.request.InteriorPatchRequest;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface InteriorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "uiProperties", source = "wallUiProperties")
    @Mapping(target = "gradient", source = "wallGradientRequest")
    @Mapping(target = "aspectRatio", source = "wallAspectRatio")
    void wallPatchMap(@MappingTarget Wall wall, InteriorPatchRequest interiorPatchRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "floorType", source = "floorType")
    @Mapping(target = "pattern", source = "floorPattern")
    @Mapping(target = "aspectRatio", source = "floorAspectRatio")
    void floorPatchMap(@MappingTarget Floor floor, InteriorPatchRequest interiorPatchRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "width", source = "propWidth")
    @Mapping(target = "aspectRatio", source = "propAspectRatio")
    @Mapping(target = "uiProperties", source = "propUiProperties")
    void propPatchMap(@MappingTarget Prop prop, InteriorPatchRequest interiorPatchRequest);
}
