package umonaz.omnibus.api.door.request.decoration.nested;


import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.SignCommand;

@Builder
public record SignRequet(
    String signAssetsId,

    Double width,

    PositionRequest position,

    Double aspectRatio
) {
    
    public SignCommand toCommand() {
        return SignCommand.builder()
                        .signAssetsId(signAssetsId)
                        .width(width)
                        .position(position.toField())
                        .aspectRatio(aspectRatio)
                        .build();
    }

}

