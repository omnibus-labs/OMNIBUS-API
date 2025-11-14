package com.omnibus.domain.door.decoration.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.Paint;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.domain.door.decoration.vo.Gradient;
import com.omnibus.domain.door.decoration.vo.Position;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.GradientRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.PositionRequest;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DoorDecorationMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    void paintPatchMap(@MappingTarget Paint paint, DoorDecorationPatchRequest DoorDecorationRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "position", source = "handlePosition")
    void handlePatchMap(@MappingTarget Handle handle,  DoorDecorationPatchRequest DoorDecorationRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "asset", ignore = true)
    @Mapping(target = "position", source = "signPosition")
    @Mapping(target = "width", source = "signWidth")
    @Mapping(target = "aspectRatio", source = "signAspectRatio")
    void signPatchMap(@MappingTarget Sign sign, DoorDecorationPatchRequest DoorDecorationRequest); 

    Gradient map(GradientRequest gradientRequest);

    Position map(PositionRequest positionRequest);
}
