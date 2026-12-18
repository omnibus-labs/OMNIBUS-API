package umonaz.omnibus.secrets.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;
import umonaz.omnibus.secrets.rdb.core.vo.Position;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SecretsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(source = "positionParam", target = "position")
    void patchMap(@MappingTarget Secrets secrets, SecretsCommand secretsCommand);

    Position map(PositionParam position);
}
