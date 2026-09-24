package umonaz.omnibus.timeline.mapper;

import java.util.Objects;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;

/**
 * 이야기 엔티티의 필드 매핑.
 *
 * <p>이미지는 여기서 붙이지 않는다. 앞서는 {@code @AfterMapping} 훅이 자산 id 를 받아 직접 조회해 붙였는데, 이 자리에는 요청한 사용자가 없어
 * 소유자를 볼 수 없었다. 자산 id 만 알면 남이 올린 사진이 그대로 붙었다. 이미지를 붙이는 일은 사용자를 아는
 * {@code TimeLineService} 로 옮겼다.
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class TimeLineMapper {

    @Autowired
    private TimeLineRepository timeLineRepository;

    @Mapping(target = "date", expression = "java(timeLineCommand.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "images", ignore = true)
    public abstract void putMap(@MappingTarget TimeLine timeLine, TimeLineCommand timeLineCommand);

    @Mapping(target = "images", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    public abstract void patchMap(@MappingTarget TimeLine timeLine, TimeLineCommand timeLineCommand);

    @Mappings({@Mapping(target = "date", source = "date"), @Mapping(target = "order", source = "order")})
    public abstract void orderPutMap(@MappingTarget TimeLine timeLine, Long order, String date);

    @Mapping(target = "date", expression = "java(timeLineCommand.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "images", ignore = true)
    public abstract TimeLine map(TimeLineCommand timeLineCommand);

    @AfterMapping
    protected void attachCount(@MappingTarget TimeLine timeLine) {
        putCount(timeLine);
    }

    private void putCount(final TimeLine timeLine) {
        if (Objects.isNull(timeLine.getOrder())) {
            timeLine.setOrder(timeLineRepository.count());
        }
    }
}
