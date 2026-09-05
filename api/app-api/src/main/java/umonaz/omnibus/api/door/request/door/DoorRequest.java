package umonaz.omnibus.api.door.request.door;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.api.door.request.door.nested.CurrentHandleRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentPaintRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentSignRequest;
import umonaz.omnibus.door.domain.command.DoorCommand;

/**
 * 문 꾸미기 저장 요청.
 *
 * <p>중첩 필드에 {@code @Valid} 를 단 것은 그것이 없으면 {@code paintId} · {@code handleId} · {@code signId} 에 걸어 둔
 * 검증이 한 번도 실행되지 않기 때문이다. Bean Validation 은 중첩 객체로 스스로 내려가지 않는다. 그래서 UUID 형식이
 * 아닌 아이디가 그대로 통과해 {@code UUID.fromString} 에서 터졌고, 사용자에게는 400 이 아니라 500 으로 보였다.
 */
@Builder
public record DoorRequest(
        @Valid @JsonProperty("currentPaint") CurrentPaintRequest currentPaintRequest,
        @Valid @JsonProperty("currentHandle") CurrentHandleRequest currentHandleRequest,
        @Valid @JsonDeserialize(as = LinkedHashSet.class) @JsonProperty("currentSign")
                Set<CurrentSignRequest> currentSignRequest) {

    /**
     * 보내지 않은 필드는 커맨드에서도 비워 둔다.
     *
     * <p>표지판 목록만은 「보내지 않음」과 「빈 배열」을 갈라야 한다. 앞은 부분 수정이라 문에 붙은 표지판을 그대로 두고,
     * 뒤는 전부 떼겠다는 지시다. 예전에는 둘 다 빈 집합으로 접어 버려 구분이 사라졌고, 표지판을 마지막 한 장까지
     * 떼고 저장해도 문에 그대로 남았다.
     *
     * <p>{@link LinkedHashSet} 으로 모으는 것은 앱이 보낸 순서를 그대로 두기 위해서다. {@code Collectors.toSet} 은
     * 순서를 보장하지 않아, 표지판을 여러 장 붙인 문의 겹침 순서가 저장할 때마다 달라진다.
     */
    public DoorCommand toCommand() {
        return DoorCommand.builder()
                .currentPaintParam(Objects.isNull(currentPaintRequest) ? null : currentPaintRequest.toParam())
                .currentHandleParam(Objects.isNull(currentHandleRequest) ? null : currentHandleRequest.toParam())
                .currentSignParam(
                        Objects.isNull(currentSignRequest)
                                ? null
                                : currentSignRequest.stream()
                                        .map(CurrentSignRequest::toParam)
                                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .build();
    }
}
