package umonaz.omnibus.decoration.domain.command;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.field.PositionField;
import umonaz.omnibus.decoration.domain.command.param.VariantParam;

@Builder
public record HandleCommand(
    List<VariantParam> handleVariants,

    PositionField position,

    Map<String, Double> size,

    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {
    public HandleCommand{
          if(Objects.isNull(handleVariants)){
              handleVariants = Collections.emptyList();
          }
          if(Objects.isNull(position)){
              position = PositionField.initialize();
          }
          if(Objects.isNull(size)){
              size = Collections.emptyMap();
          }
          if(Objects.isNull(uiProperties)){
              uiProperties = Collections.emptyMap();
          }
    }
}
