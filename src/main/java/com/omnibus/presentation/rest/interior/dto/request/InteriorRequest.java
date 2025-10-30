package com.omnibus.presentation.rest.interior.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.Wall;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.presentation.rest.interior.constant.InteriorType;
import com.omnibus.presentation.rest.interior.dto.request.nested.FloorRequest;
import com.omnibus.presentation.rest.interior.dto.request.nested.PropRequest;
import com.omnibus.presentation.rest.interior.dto.request.nested.WallRequest;

@Builder
public record InteriorRequest(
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
    InteriorType type,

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
    @JsonProperty("caseWall")
    WallRequest wallRequest,

    @JsonProperty("caseFloor")
    FloorRequest floorRequest,

    @JsonProperty("caseProp")
    PropRequest propRequest
) {

    public InteriorRequest{
        if(Objects.isNull(wallRequest)){
            wallRequest = WallRequest.builder().build();
        }
        if(Objects.isNull(floorRequest)){
            floorRequest = FloorRequest.builder().build();
        }
        if(Objects.isNull(propRequest)){
            propRequest = PropRequest.builder().build();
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
                            .aspectRatio(wallRequest.aspectRatio())
                            .gradient(wallRequest.gradientRequest().toEntity())
                            .uiProperties(wallRequest.uiProperties())
                            .build();
            
            case FLOOR:
                return Floor.builder()
                            .name(name)
                            .isPaid(Objects.isNull(isPaid)? false : isPaid)
                            .price(price)
                            .floorType(floorRequest.floorType())
                            .aspectRatio(floorRequest.aspectRatio())
                            .pattern(floorRequest.pattern())
                            .build();
                             
            case PROP:
                return Prop.builder()
                           .name(name)
                           .isPaid(Objects.isNull(isPaid)? false : isPaid)
                           .price(price)
                           .width(propRequest.width())
                           .aspectRatio(propRequest.aspectRatio())
                           .position(propRequest.positionRequest().toEntity())
                           .uiProperties(propRequest.uiProperties())
                           .layerOrder(propRequest.layerOrder())
                           .variant(Objects.isNull(propRequest.variantRequest())? null : propRequest.variantRequest().toEntity())
                           .build();

            default:
                throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [RD]");
        }
    }
} 
