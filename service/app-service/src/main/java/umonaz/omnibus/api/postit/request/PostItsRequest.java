package umonaz.omnibus.api.postit.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.constant.Color;

@Builder
public record PostItsRequest(
        @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String message,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                Color color,
        // @Valid 가 있어야 PositionRequest 안의 제약(필수·0~1 범위)이 함께 검사된다.
        // 없으면 중첩 객체는 통째로 건너뛰어 dx/dy 가 비어 있거나 문 밖인 값도 그대로 통과한다.
        @Valid
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                PositionRequest positionRequest,
        List<HiddenRangeForPostItRequest> hiddenRanges,
        Boolean visibleToPublic) {

    public PostItsRequest {
        // hiddenRanges 도 null 을 그대로 둔다.
        // 빈 목록으로 채우면 「보내지 않음」과 「가림을 전부 지움」이 같은 값이 되어, 가리기를 건드리지 않는
        // 수정 요청이 기존 가림 구간을 통째로 지운다. 생성 시 빈 목록 처리는 PostItCommand.toEntity() 가 한다.
        //
        // visibleToPublic 도 마찬가지다.
        // 여기서 true 로 채우면 수정 요청이 이 필드를 생략했는지 알 수 없어져, 비공개 포스트잇이 공개로 뒤집힌다.
        // 생성 시 기본값(true)은 PostItCommand.toEntity() 에서 적용한다.
    }

    /**
     * 요청을 명령으로 옮긴다.
     *
     * <p>positionRequest 가 없으면 위치 없는 명령이 된다. 생성(Create)에서는 @NotNull 이 먼저 걸러 주므로
     * 여기까지 null 이 오는 것은 수정(Patch) 뿐이고, 수정에서 생략은 「이 필드는 건드리지 않는다」는 뜻이다.
     * 예전에는 여기서 곧바로 toField() 를 불러, 위치를 뺀 수정 요청이 500 으로 떨어졌다.
     */
    public PostItCommand toCommand() {
        return PostItCommand.builder()
                .message(message)
                .color(color)
                .positionParam(Objects.isNull(positionRequest) ? null : positionRequest.toField())
                .hiddenRangeParams(
                        Objects.isNull(hiddenRanges)
                                ? null
                                : hiddenRanges.stream()
                                        .map(HiddenRangeForPostItRequest::toParam)
                                        .toList())
                .visibleToPublic(visibleToPublic)
                .build();
    }
}
