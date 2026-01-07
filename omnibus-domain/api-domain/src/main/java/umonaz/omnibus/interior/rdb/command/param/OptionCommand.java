package umonaz.omnibus.interior.rdb.command.param;
import lombok.Builder;

@Builder
public record OptionCommand(

    String name,

    String previewAssetsId,

    Boolean isPaid,

    Integer price
) {
} 
