package umonaz.omnibus.decoration.domain.command;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.field.PositionField;
import umonaz.omnibus.decoration.domain.command.param.GradientParam;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;

@Builder
public record DoorDecorationPatchCommand(
        String name,
        Boolean isPaid,
        String previewAssetsId,
        Integer price,
        /**
         * type에 따라 받는 값이 다름
         */

        // paint
        GradientParam gradient,
        String handleColorName,
        Double paintAspectRatio,

        // handle
        List<VariantParam> handleVariants,
        PositionField handlePosition,
        Map<String, Double> size,
        Map<String, String> uiProperties,
        String signAssetsId,
        Double signWidth,
        PositionField signPosition,
        Double signAspectRatio) {

    public boolean isAssetPresent() {
        return Objects.nonNull(previewAssetsId);
    }

    public boolean isVariantPresent() {
        return Objects.nonNull(handleVariants) && !handleVariants.isEmpty();
    }

    public boolean isSignAssetPresent() {
        return Objects.nonNull(signAssetsId);
    }
}
