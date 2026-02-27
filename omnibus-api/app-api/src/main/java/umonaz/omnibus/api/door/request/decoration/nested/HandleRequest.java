package umonaz.omnibus.api.door.request.decoration.nested;

import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.HandleCommand;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record HandleRequest(
    @ValidUUID
    List<VariantRequest> handleVariants,

    PositionRequest position,

    Map<String, Double> size,

    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {
    
    public HandleCommand toCommand() {
        return HandleCommand.builder()
                            .handleVariants(
                                handleVariants.stream()
                                              .map(handleVariant -> handleVariant.toParam())
                                              .toList()
                            )
                            .position(position.toField())
                            .size(size)
                            .uiProperties(uiProperties)
                            .build();
    }
}
