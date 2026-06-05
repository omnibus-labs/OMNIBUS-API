package umonaz.omnibus.api.interior.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.OptionCommand;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record OptionRequest(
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
                Boolean isPaid,
        @Min(
                        value = 0,
                        groups = {Create.class, Update.class, Patch.class},
                        message = "가격의 최솟값은 0원입니다.")
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                Integer price) {

    public OptionCommand toCommand() {
        return OptionCommand.builder()
                .name(name)
                .previewAssetsId(previewAssetsId)
                .isPaid(isPaid)
                .price(price)
                .build();
    }
}
