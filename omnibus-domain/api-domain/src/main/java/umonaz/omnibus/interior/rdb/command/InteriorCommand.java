package umonaz.omnibus.interior.rdb.command;

import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.FloorParam;
import umonaz.omnibus.interior.rdb.command.param.PropParam;
import umonaz.omnibus.interior.rdb.command.param.WallParam;
import umonaz.omnibus.interior.rdb.core.constant.InteriorType;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import java.util.Objects;

@Builder
public record InteriorCommand(
    
    String name,

    String previewAssetsId,

    InteriorType type,

    Boolean isPaid,


    Integer price,

    /**
     * type에 따라 받는 값이 다름
     */
    WallParam wallParam,

    FloorParam floorParam,

    PropParam propParam
) {

    public InteriorCommand{
        if(Objects.isNull(wallParam)){
            wallParam = WallParam.builder().build();
        }
        if(Objects.isNull(floorParam)){
            floorParam = FloorParam.builder().build();
        }
        if(Objects.isNull(propParam)){
            propParam = PropParam.builder().build();
        }
    }
    
    public Interior toEntity(){
        switch(type){
            //paint
            case WALL:
                return Wall.builder()
                            .name(name)
                            .isPaid(Objects.isNull(isPaid)? false : isPaid)
                            .price(price)
                            .aspectRatio(wallParam.aspectRatio())
                            .gradient(wallParam.gradientParam().toEntity())
                            .uiProperties(wallParam.uiProperties())
                            .build();
            
            case FLOOR:
                return Floor.builder()
                            .name(name)
                            .isPaid(Objects.isNull(isPaid)? false : isPaid)
                            .price(price)
                            .floorType(floorParam.floorType())
                            .aspectRatio(floorParam.aspectRatio())
                            .pattern(floorParam.pattern())
                            .build();
                             
            case PROP:
                return Prop.builder()
                           .name(name)
                           .isPaid(Objects.isNull(isPaid)? false : isPaid)
                           .price(price)
                           .width(propParam.width())
                           .aspectRatio(propParam.aspectRatio())
                           .position(propParam.positionParam().toEntity())
                           .uiProperties(propParam.uiProperties())
                           .layerOrder(propParam.layerOrder())
                           .variant(Objects.isNull(propParam.variantParam())? null : propParam.variantParam().toEntity())
                           .build();

            default:
                throw new UnsupportedOperationException("예기치 못한 오류가 발생했어요. [RD]");
        }
    }
} 
