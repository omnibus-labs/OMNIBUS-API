package com.omnibus.domain.doorDecoration.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.doorDecoration.Handle;
import com.omnibus.domain.doorDecoration.Paint;
import com.omnibus.domain.doorDecoration.Sign;
import com.omnibus.domain.doorDecoration.nested.Gradient;
import com.omnibus.domain.doorDecoration.nested.Position;
import com.omnibus.web.rest.door.dto.request.DoorDecorationPatchRequest;
import com.omnibus.web.rest.door.dto.request.nested.GradientRequest;
import com.omnibus.web.rest.door.dto.request.nested.PositionRequest;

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
    void handlePatchMap(@MappingTarget Handle handle,  DoorDecorationPatchRequest DoorDecorationRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "assetUrl", ignore = true)
    void signPatchMap(@MappingTarget Sign sign, DoorDecorationPatchRequest DoorDecorationRequest); 

    Gradient map(GradientRequest gradientRequest);

    Position map(PositionRequest positionRequest);
}
