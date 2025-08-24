package com.omnibus.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.Door;
import com.omnibus.domain.DoorHandle;
import com.omnibus.domain.DoorPattern;
import com.omnibus.dto.door.DecorationItemsResponse;
import com.omnibus.dto.door.DoorDetailResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DoorMapper {

    @Mapping(target = "userId", expression = "java(door.getUser().getId().toString())")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "user.publicIdentifier", target = "userCode")
    @Mapping(source = "user.profileImageUrl", target = "profileImageUrl")
    @Mapping(source = "color", target = "color")
    @Mapping(target = "patternId", expression = "java(door.getPattern() != null ? door.getPattern().getId().toString() : null)")
    @Mapping(target = "handleId", expression = "java(door.getHandle() != null ? door.getHandle().getId().toString() : null)")
    @Mapping(target = "doodles", ignore = true)
    @Mapping(target = "postits", ignore = true)
    @Mapping(target = "ads", ignore = true)
    DoorDetailResponse toDoorDetailResponse(Door door);

    @Mapping(target = "id", expression = "java(pattern.getId().toString())")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "price", target = "price")
    DecorationItemsResponse.PatternItem toPatternItem(DoorPattern pattern);

    @Mapping(target = "id", expression = "java(handle.getId().toString())")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "price", target = "price")
    DecorationItemsResponse.HandleItem toHandleItem(DoorHandle handle);
}