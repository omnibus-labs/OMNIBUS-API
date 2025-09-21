package com.omnibus.web.rest.door_decoration.dto.request;

import static com.omnibus.infra.validator.CrudGroup.*;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infra.exception.InternalServerErrorException;
import com.omnibus.web.rest.door_decoration.constant.DoorDecorationType;
import com.omnibus.web.rest.door_decoration.dto.request.nested.GradientRequest;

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
     GradientRequest gradient,

     String handleColorName,
     
     //handle
     Map<String, String> variants,

     Map<String, Double> position,

     Map<String, Double> size,

     @JsonProperty("ui_properties")
     Map<String, String> uiProperties,

     //signs
     String signAssetsId,

     Double width,

     Double aspectRatio
) {
    //initialize
    public DoorDecorationRequest{
        switch(type){

            //paint
            case PAINT:
                if(Objects.isNull(gradient)){
                    gradient = GradientRequest.initialize();
                }
                break;
            
            //handle
            case HANDLE:
                if(Objects.isNull(variants)){
                    variants = Collections.emptyMap();
                }
                if(Objects.isNull(position)){
                    position = Collections.emptyMap();
                }
                if(Objects.isNull(size)){
                    size = Collections.emptyMap();
                }
                if(Objects.isNull(uiProperties)){
                    uiProperties = Collections.emptyMap();
                }
                break;
            
            //sign
            case SIGN:
                if(Objects.isNull(signAssetsId)){
                    signAssetsId = new String();
                }
                if(Objects.isNull(width)){
                    width = 0.0;
                }
                if(Objects.isNull(aspectRatio)){
                    aspectRatio = 0.0;
                }
                break;
            
            default:
                throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [record dto]");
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
                            .handleColorName(handleColorName)
                            .gradient(gradient.toEntity())
                            .build();
            
            case HANDLE:
                return Handle.builder()
                             .name(name)
                             .isPaid(Objects.isNull(isPaid)? false : isPaid)
                             .price(price)
                             .position(position)
                             .size(size)
                             .uiProperties(uiProperties)
                             .build();
                             
            case SIGN:
                return Sign.builder()
                           .name(name)
                           .isPaid(Objects.isNull(isPaid)? false : isPaid)
                           .price(price)
                           .width(width)
                           .aspectRatio(aspectRatio)
                           .build();

            default:
                throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [record dto2]");
        }
    }

}
