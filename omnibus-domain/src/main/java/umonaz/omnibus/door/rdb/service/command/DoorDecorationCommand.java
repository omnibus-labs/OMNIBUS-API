package umonaz.omnibus.door.rdb.service.command;

import java.util.Objects;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.service.command.constant.DoorDecorationType;
import lombok.Builder;

@Builder
public record DoorDecorationCommand(
    
    String name,

    String previewAssetsId,

    DoorDecorationType type,

    Boolean isPaid,

    Integer price,

    /**
     * type에 따라 받는 값이 다름
     */

     //paint
     PaintCommand paintCommand,
     
     //handle
     HandleCommand handleCommand,

     //signs
     SignCommand signRequet
) {

    public boolean isSignCommandWithAssetPresent(){
        return Objects.nonNull(signRequet) && Objects.nonNull(signRequet.signAssetsId());
    }

    public boolean isHandleCommandWithVariantPresent(){
        return Objects.nonNull(handleCommand) && type.equals(DoorDecorationType.HANDLE) && Objects.nonNull(handleCommand.handleVariants()) && !handleCommand.handleVariants().isEmpty();
    }

    public DoorDecorationCommand{
        if(Objects.isNull(paintCommand)){
            paintCommand = PaintCommand.builder().build();
        }
        if(Objects.isNull(handleCommand)){
            handleCommand = HandleCommand.builder().build();
        }
        if(Objects.isNull(signRequet)){
            signRequet = SignCommand.builder().build();
        }
    }
    
    public DoorDecoration toEntity(){
        switch(type){
            //paint
            case PAINT:
                return Paint.builder()
                            .name(name)
                            .isPaid(Objects.isNull(isPaid)? false : isPaid)
                            .price(price)
                            .handleColorName(paintCommand.handleColorName())
                            .paintAspectRatio(paintCommand.aspectRatio())
                            .gradient(paintCommand.gradient().toEntity())
                            .build();
            
            case HANDLE:
                return Handle.builder()
                             .name(name)
                             .isPaid(Objects.isNull(isPaid)? false : isPaid)
                             .price(price)
                             .position(handleCommand.position().toEntity())
                             .size(handleCommand.size())
                             .uiProperties(handleCommand.uiProperties())
                             .build();
                             
            case SIGN:
                return Sign.builder()
                           .name(name)
                           .isPaid(Objects.isNull(isPaid)? false : isPaid)
                           .price(price)
                           .width(signRequet.width())
                           .position(signRequet.position().toEntity())
                           .aspectRatio(signRequet.aspectRatio())
                           .build();

            default:
                throw new UnsupportedOperationException("예기치 못한 오류가 발생했어요. [record dto2]");
        }
    }

}
