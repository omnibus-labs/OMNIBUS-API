package umonaz.omnibus.door.dto;

import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.PaintCommand;

@Builder
public record PaintRequest(GradientRequest gradient, String handleColorName, Double aspectRatio) {

    public PaintCommand toCommand() {
        return PaintCommand.builder()
                .gradient(gradient.toCommand())
                .handleColorName(handleColorName)
                .aspectRatio(aspectRatio)
                .build();
    }
}
