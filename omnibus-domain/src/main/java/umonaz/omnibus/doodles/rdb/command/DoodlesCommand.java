package umonaz.omnibus.doodles.rdb.command;

import java.util.List;
import lombok.Builder;
import umonaz.omnibus.doodles.rdb.Doodles;
import umonaz.omnibus.doodles.rdb.command.param.DoodleContentParam;

@Builder
public record DoodlesCommand(

    List<DoodleContentParam> doodleLines
) {

    public Doodles toEntity(){
        return Doodles.builder().doodleContents(DoodleContentParam.of(doodleLines)).build();
    }
    
} 
