package umonaz.omnibus.postits.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import umonaz.omnibus.postits.domain.command.PostitsCommand;
import umonaz.omnibus.postits.domain.command.param.PositionParam;
import umonaz.omnibus.postits.domain.model.entity.Postit;
import umonaz.omnibus.postits.domain.model.vo.Position;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PostitsMapper{

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerDoor", ignore = true)
    @Mapping(target = "authorUser", ignore = true)
    void patchMap(@MappingTarget Postit postits, PostitsCommand postitsCommand);

    Position map(PositionParam positionParam);
} 