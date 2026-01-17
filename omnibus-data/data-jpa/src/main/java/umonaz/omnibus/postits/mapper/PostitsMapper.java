package umonaz.omnibus.postits.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.postits.rdb.command.PostitsCommand;
import umonaz.omnibus.postits.rdb.command.param.PositionParam;
import umonaz.omnibus.postits.rdb.core.vo.Position;
import umonaz.omnibus.postits.rdb.entity.Postits;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PostitsMapper{

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerDoor", ignore = true)
    @Mapping(target = "authorUser", ignore = true)
    void patchMap(@MappingTarget Postits postits, PostitsCommand postitsCommand);

    Position map(PositionParam positionParam);
} 