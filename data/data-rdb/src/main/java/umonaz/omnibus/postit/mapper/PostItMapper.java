package umonaz.omnibus.postit.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PostItMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerDoor", ignore = true)
    @Mapping(target = "authorUser", ignore = true)
    // position 은 일부러 매핑하지 않는다.
    // 이 경로는 작성자 전용이고, 작성자는 위치를 옮길 수 없다(postIt-006). 문 주인의 위치 변경은
    // EditPostItUseCase 가 PostIt.moveTo() 로 따로 처리한다. 여기에 매핑을 열면 두 경로가 같은 코드를
    // 공유하게 되어 「문 주인 요청에는 위치 말고 아무것도 없다」는 보장이 검증 한 줄에만 기대게 된다.
    @Mapping(target = "position", ignore = true)
    // hiddenRanges 와 visibleToPublic 은 ignore 하지 않는다.
    // 요청에 없으면 null 이고, nullValuePropertyMappingStrategy=IGNORE 가 기존 값을 유지한다.
    // 값이 오면 반영한다 — 빈 목록은 「가림을 전부 지운다」는 뜻이라 그대로 반영되어야 한다.
    // 공개 -> 비공개 전환은 EditPostItUseCase 가 권한을 먼저 검증한다.
    @Mapping(target = "hiddenRanges", source = "hiddenRangeParams")
    void patchMap(@MappingTarget PostIt postIt, PostItCommand postitsCommand);

    Position map(PositionParam positionParam);

    HiddenRange map(HiddenRangeParam hiddenRangeParam);
}
