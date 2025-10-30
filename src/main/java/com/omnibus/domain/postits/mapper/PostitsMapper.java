package com.omnibus.domain.postits.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.postits.Postits;
import com.omnibus.domain.postits.vo.Position;
import com.omnibus.presentation.rest.postits.dto.nested.request.PositionRequest;
import com.omnibus.presentation.rest.postits.dto.request.PostitsRequest;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PostitsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerDoor", ignore = true)
    @Mapping(target = "authorUser", ignore = true)
    void patchMap(@MappingTarget Postits postits, PostitsRequest postitsRequest);

    Position map(PositionRequest positionRequest);
} 