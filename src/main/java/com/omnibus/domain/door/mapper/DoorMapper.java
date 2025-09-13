package com.omnibus.domain.door.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.DoorHandle;
import com.omnibus.domain.door.DoorPattern;
import com.omnibus.web.rest.door.dto.DecorationItemsResponse;
import com.omnibus.web.rest.door.dto.DoorDetailResponse;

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

}