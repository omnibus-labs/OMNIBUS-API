package com.omnibus.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.Door;
import com.omnibus.dto.feed.FeedDoorsResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface FeedMapper {

    @Mapping(target = "userId", expression = "java(door.getUser().getId().toString())")
    @Mapping(source = "color", target = "color")
    @Mapping(source = "pattern.imageUrl", target = "patternImageUrl")
    @Mapping(source = "handle.imageUrl", target = "handleImageUrl")
    FeedDoorsResponse.DoorInfo toDoorInfo(Door door);
}