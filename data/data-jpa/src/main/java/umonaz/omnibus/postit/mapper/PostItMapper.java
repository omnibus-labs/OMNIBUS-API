package umonaz.omnibus.postit.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PostItMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerDoor", ignore = true)
    @Mapping(target = "authorUser", ignore = true)
    // visibleToPublic 은 ignore 하지 않는다.
    // 요청에 없으면 null 이고, nullValuePropertyMappingStrategy=IGNORE 가 기존 값을 유지한다.
    // 값이 오면 반영하되, 공개 -> 비공개 전환은 EditPostItUseCase 가 권한을 먼저 검증한다.
    void patchMap(@MappingTarget PostIt postIt, PostItCommand postitsCommand);

    Position map(PositionParam positionParam);
}
