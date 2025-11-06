package com.omnibus.presentation.rest.door_decoration.dto.request;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Patch;
import com.omnibus.infrastructure.common.CrudGroup.Update;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.presentation.rest.door_decoration.constant.DoorDecorationType;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.HandleRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.PaintRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.SignRequet;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DoorDecorationRequest(
    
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
     PaintRequest paintRequest,
     
     //handle
     @JsonProperty("caseHandle")
     HandleRequest handleRequest,

     //signs
     @JsonProperty("caseSign")
     SignRequet signRequet
) {

    @JsonIgnore
    public boolean isSignRequestWithAssetPresent(){
        return Objects.nonNull(signRequet) && Objects.nonNull(signRequet.signAssetsId());
    }

    @JsonIgnore
    public boolean isHandleRequestWithVariantPresent(){
        return Objects.nonNull(handleRequest) && type.equals(DoorDecorationType.HANDLE) && Objects.nonNull(handleRequest.variants()) && !handleRequest.variants().isEmpty();
    }

    public DoorDecorationRequest{
        if(Objects.isNull(paintRequest)){
            paintRequest = PaintRequest.builder().build();
        }
        if(Objects.isNull(handleRequest)){
            handleRequest = HandleRequest.builder().build();
        }
        if(Objects.isNull(signRequet)){
            signRequet = SignRequet.builder().build();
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
                throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [record dto2]");
        }
    }

}
