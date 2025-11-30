package umonaz.omnibus.interior.rdb.command.param.Field;
import lombok.Builder;

@Builder
public record OptionField(

    String name,

    String previewAssetsId,

    Boolean isPaid,

    Integer price
) {
} 
