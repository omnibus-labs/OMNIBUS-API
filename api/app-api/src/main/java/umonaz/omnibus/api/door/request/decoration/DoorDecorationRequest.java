package umonaz.omnibus.api.door.request.decoration;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.api.door.request.decoration.nested.HandleRequest;
import umonaz.omnibus.api.door.request.decoration.nested.PaintRequest;
import umonaz.omnibus.api.door.request.decoration.nested.SignRequet;
import umonaz.omnibus.decoration.domain.command.DoorDecorationCommand;
import umonaz.omnibus.decoration.domain.command.constant.DoorDecorationType;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record DoorDecorationRequest(
        @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String name,
        @ValidUUID
                @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String previewAssetsId,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                DoorDecorationType type,
        Boolean isPaid,
        @Min(
                        value = 0,
                        groups = {Create.class, Update.class, Patch.class},
                        message = "가격의 최솟값은 0원입니다.")
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                Integer price,

        /**
         * type에 따라 받는 값이 다름
         */

        // paint
        @JsonProperty("casePaint") PaintRequest paintRequest,

        // handle
        @JsonProperty("caseHandle") HandleRequest handleRequest,

        // signs
        @JsonProperty("caseSign") SignRequet signRequet) {

    @JsonIgnore
    public DoorDecorationCommand toCommand() {
        return DoorDecorationCommand.builder()
                .name(name)
                .previewAssetsId(previewAssetsId)
                .type(type)
                .isPaid(isPaid)
                .price(price)
                .paintCommand(paintRequest.toCommand())
                .handleCommand(handleRequest.toCommand())
                .signRequet(signRequet.toCommand())
                .build();
    }
}
