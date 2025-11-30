package umonaz.omnibus.door.rdb.service.command;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.door.rdb.service.command.param.PositionParam;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.global.annotation.VDUD;

@Builder
public record HandleCommand(
    @VDUD
    List<VariantParam> handleVariants,

    PositionParam position,

    Map<String, Double> size,

    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {
    public HandleCommand{
          if(Objects.isNull(handleVariants)){
              handleVariants = Collections.emptyList();
          }
          if(Objects.isNull(position)){
              position = PositionParam.initialize();
          }
          if(Objects.isNull(size)){
              size = Collections.emptyMap();
          }
          if(Objects.isNull(uiProperties)){
              uiProperties = Collections.emptyMap();
          }
    }
}
