package umonaz.omnibus.door.rdb.service.command;

import static umonaz.omnibus.global.group.CrudGroup.*;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.service.command.constant.DoorDecorationType;
import umonaz.omnibus.door.rdb.service.command.param.PaintParam;
import umonaz.omnibus.door.rdb.service.command.param.SignParam;
import umonaz.omnibus.global.annotation.VDUD;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DoorDecorationCommand(
    
    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String name,

    @VDUD
    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String previewAssetsId,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    DoorDecorationType type,

    Boolean isPaid,

    @Min(
        value = 0,
        groups = {
            Create.class,
            Update.class,
            Patch.class
        },
        message = "가격의 최솟값은 0원입니다."
    )
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Integer price,

    /**
     * type에 따라 받는 값이 다름
     */

     //paint
     @JsonProperty("casePaint")
     PaintParam paintRequest,
     
     //handle
     @JsonProperty("caseHandle")
     HandleCommand handleRequest,

     //signs
     @JsonProperty("caseSign")
     SignParam signRequet
) {

    @JsonIgnore
    public boolean isSignRequestWithAssetPresent(){
        return Objects.nonNull(signRequet) && Objects.nonNull(signRequet.signAssetsId());
    }

    @JsonIgnore
    public boolean isHandleRequestWithVariantPresent(){
        return Objects.nonNull(handleRequest) && type.equals(DoorDecorationType.HANDLE) && Objects.nonNull(handleRequest.handleVariants()) && !handleRequest.handleVariants().isEmpty();
    }

    public DoorDecorationCommand{
        if(Objects.isNull(paintRequest)){
            paintRequest = PaintParam.builder().build();
        }
        if(Objects.isNull(handleRequest)){
            handleRequest = HandleCommand.builder().build();
        }
        if(Objects.isNull(signRequet)){
            signRequet = SignParam.builder().build();
        }
    }
    
    @JsonIgnore
    public DoorDecoration toEntity(){
        switch(type){
            //paint
            case PAINT:
                return Paint.builder()
                            .name(name)
                            .isPaid(Objects.isNull(isPaid)? false : isPaid)
                            .price(price)
                            .handleColorName(paintRequest.handleColorName())
                            .paintAspectRatio(paintRequest.aspectRatio())
                            .gradient(paintRequest.gradient().toEntity())
                            .build();
            
            case HANDLE:
                return Handle.builder()
                             .name(name)
                             .isPaid(Objects.isNull(isPaid)? false : isPaid)
                             .price(price)
                             .position(handleRequest.position().toEntity())
                             .size(handleRequest.size())
                             .uiProperties(handleRequest.uiProperties())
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
