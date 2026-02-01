package umonaz.omnibus.timeline.mapper;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;


@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class TimeLineMapper {

    @Autowired
    private AssetLoader assetLoader;

    @Autowired
    private TimeLineRepository timeLineRepository;

    @Mapping(target = "date", expression = "java(timeLineCommand.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "images", ignore = true)
    public abstract void putMap(@MappingTarget TimeLine timeLine ,TimeLineCommand timeLineCommand);

    @Mapping(target = "images", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    public abstract void patchMap(@MappingTarget TimeLine timeLine,TimeLineCommand timeLineCommand);
    
    @Mappings({
        @Mapping(target = "date", source = "date"),
        @Mapping(target = "order", source = "order")
    })
    public abstract void orderPutMap(@MappingTarget TimeLine timeLine, Long order, String date);

    @Mapping(target = "date", expression = "java(timeLineCommand.getDate())")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "images", ignore = true)
    public abstract TimeLine map(TimeLineCommand timeLineCommand);

    @AfterMapping
    protected void attachAssets( @MappingTarget TimeLine timeLine, TimeLineCommand timeLineCommand ){
        putImages( timeLine, timeLineCommand.assets() );
    }

    @AfterMapping
    protected void attachCount( @MappingTarget TimeLine timeLine ){
        putCount( timeLine );
    }

    private void putCount( final TimeLine timeLine){
        if( Objects.isNull(timeLine.getOrder()) ){
            timeLine.setOrder( timeLineRepository.count() );
        }
    }

    private void putImages( final TimeLine timeLine, final Set<String> assetIds ){
        if( Objects.nonNull(assetIds) && !assetIds.isEmpty() ){
            List<Asset> assets = loadAssets( assetIds );
            timeLine.attachAssets(assets);
        }
    }

    private List<Asset> loadAssets( final Set<String> assetIds ){
        return assetLoader.loadByIds( assetIds.stream()
                                              .map( id -> java.util.UUID.fromString(id) )
                                              .toList()
                                    );
    }
} 
