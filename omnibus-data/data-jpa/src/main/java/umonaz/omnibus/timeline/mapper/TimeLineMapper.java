package umonaz.omnibus.timeline.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;


@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TimeLineMapper {

    @Mapping(target = "date", expression = "java(timeLineCommand.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "assets", ignore = true)
    void putMap(@MappingTarget TimeLine timeLine ,TimeLineCommand timeLineCommand);

    @Mapping(target = "assets", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    void patchMap(@MappingTarget TimeLine timeLine,TimeLineCommand timeLineCommand);
    
    @Mappings({
        @Mapping(target = "date", source = "date"),
        @Mapping(target = "order", source = "order")
    })
    void orderPutMap(@MappingTarget TimeLine timeLine, Long order, String date);

} 
