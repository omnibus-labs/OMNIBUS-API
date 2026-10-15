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

    /**
     * 수정 요청을 저장된 비밀에 덮어쓴다.
     *
     * <p>명령의 필드 이름은 {@code positionParam} 인데 엔티티는 {@code position} 이다. 이름이 다르면
     * MapStruct 는 짝을 찾지 못하고, {@code unmappedTargetPolicy = IGNORE} 라 경고도 없이 그냥 건너뛴다.
     * 그래서 위치만 바꾼 수정 요청이 200 을 돌려주면서도 좌표는 예전 값 그대로 남아 있었다. 짝을 손으로
     * 지정해 둔다.
     *
     * <p>{@code nullValuePropertyMappingStrategy = IGNORE} 덕분에, 위치를 보내지 않은 수정 요청은
     * 기존 좌표를 지우지 않고 그대로 둔다.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(source = "positionParam", target = "position")
    void patchMap(@MappingTarget Secrets secrets, SecretsCommand secretsCommand);

    Position map(PositionParam position);
}
