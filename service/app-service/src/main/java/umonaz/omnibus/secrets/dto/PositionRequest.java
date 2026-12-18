package umonaz.omnibus.secrets.dto;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;

@Builder
public record PositionRequest(
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "비밀이 방 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                Double dx,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "비밀이 방 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                Double dy) {

    public static final double MIN_VISIBLE_RATIO = 0.05;

    public static final String MAX_ANCHOR = "0.95";

    public PositionParam toParam() {
        return PositionParam.builder().dx(dx).dy(dy).build();
    }
}
