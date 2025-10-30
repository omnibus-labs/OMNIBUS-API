package com.omnibus.domain.timeline.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineRequest;


@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TimeLineMapper {

    @Mapping(target = "date", expression = "java(timeLineRequest.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "assets", ignore = true)
    void putMap(@MappingTarget TimeLine timeLine ,TimeLineRequest timeLineRequest);

    @Mapping(target = "assets", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    void patchMap(@MappingTarget TimeLine timeLine,TimeLineRequest timeLineRequest);
    
    @Mappings({
        @Mapping(target = "date", source = "date"),
        @Mapping(target = "order", source = "order")
    })
    void orderPutMap(@MappingTarget TimeLine timeLine, Long order, String date);

} 
