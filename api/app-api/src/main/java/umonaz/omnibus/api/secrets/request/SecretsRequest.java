package umonaz.omnibus.api.secrets.request;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.api.secrets.request.nested.PositionRequest;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record SecretsRequest(
        /**
         * 비밀에 남길 글.
         *
         * <p>{@code secrets.text} 는 {@code varchar(255)} 다. 길이를 재지 않으면 넘치는 글이 저장하는 순간 터져 400 이 아니라 500 이
         * 된다. 이미지 없이 글만 남기는 저장이 열리면서 이 필드가 본문의 전부가 되는 경우가 생겼다.
         */
        @Size(
                        max = 255,
                        message = "비밀 내용은 255자 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                String text,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {
                            Create.class,
                        })
                SecretsType type,
        // @Valid 가 있어야 PositionRequest 안의 제약(필수·좌표 범위)이 함께 검사된다.
        // 없으면 중첩 객체는 통째로 건너뛰어 dx/dy 가 비어 있거나 방 밖인 값도 그대로 통과한다.
        @Valid
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {
                            Create.class,
                        })
                PositionRequest position,
        /**
         * 비밀에 붙일 이미지. 이미지 없이 텍스트만 남기는 것이 정상 사용이라 필수가 아니다.
         *
         * <p>앞서는 {@code @NotNull} · {@code @NotEmpty} 가 걸려 있어 {@code "assetIds": []} 가 400 이었다. 서비스는 처음부터 빈
         * 목록을 지원하고 있었고({@code SecretService#createSecrets}), 같은 모양인 이야기 저장({@code POST /api/timeline})도 이미지 없이
         * 통과한다. 검증만 앱·서비스와 어긋나 있었다.
         *
         * <p>보내지 않은 것과 빈 배열은 다르다 — 전자는 「이 필드는 건드리지 않는다」, 후자는 「붙은 이미지를 비운다」다. 두 뜻을 서비스가 가려 읽으므로
         * 여기서 하나로 접지 않는다.
         *
         * <p>값이 있을 때만 형식을 본다. 그룹을 등록·수정 양쪽에 거는 이유는 두 컨트롤러가 각각 {@code @Validated(Create.class)} ·
         * {@code @Validated(Patch.class)} 로 검증하기 때문이다. 그룹을 적지 않은 제약은 {@code Default} 그룹에만 속해 어느 쪽에서도
         * 실행되지 않는다.
         */
        @JsonDeserialize(as = LinkedHashSet.class) // 앱이 보낸 순서 유지
                @ValidUUID(groups = {Create.class, Patch.class})
                Set<String> assetIds) {

    public SecretsCommand toCommand() {
        return SecretsCommand.builder()
                .text(text)
                .type(type)
                .positionParam(position != null ? position.toParam() : null)
                .assetIds(assetIds)
                .build();
    }
}
