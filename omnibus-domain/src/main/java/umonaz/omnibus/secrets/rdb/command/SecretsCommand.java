package umonaz.omnibus.secrets.rdb.command;

import java.util.Set;

import lombok.Builder;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.rdb.entity.Secrets;

@Builder
public record SecretsCommand(
    String text,

    SecretsType type,

    PositionParam positionParam,
    
    Set<String> assetIds
) {

    public Secrets toEntity(){
        return Secrets.builder()
                      .text(text)
                      .type(type)
                      .position(positionParam.toEntity())
                      .build();
    }

}
