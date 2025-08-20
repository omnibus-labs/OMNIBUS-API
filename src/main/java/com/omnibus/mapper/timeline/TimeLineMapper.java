package com.omnibus.mapper.timeline;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import com.omnibus.domain.timelines.TimeLine;
import com.omnibus.dto.timeline.TimeLineRequest;


@Mapper(componentModel = "spring")
public interface TimeLineMapper {

    @Mappings({
        @Mapping(target = "date", expression = "java(timeLineRequest.getDate())"),
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "order", ignore = true),
        @Mapping(target = "assets", ignore = true)
    })
    TimeLine putMap(TimeLineRequest timeLineRequest);

    @Mappings({
        @Mapping(target = "assets", ignore = true),
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "order", ignore = true)
    })
    TimeLine patchMap(TimeLineRequest timeLineRequest);

    @Named("convertSetToList")
    default List<String> convertSetToList(Set<String> assets){
        return assets.stream().collect(Collectors.toList());
    }
    
} 
