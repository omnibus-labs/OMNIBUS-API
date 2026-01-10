package umonaz.omnibus.api.interior.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.api.interior.request.nested.FloorRequest;
import umonaz.omnibus.api.interior.request.nested.PropRequest;
import umonaz.omnibus.api.interior.request.nested.WallRequest;
import umonaz.omnibus.interior.rdb.command.InteriorCommand;
import umonaz.omnibus.interior.rdb.core.constant.InteriorType;
import umonaz.omnibus.validator.ValidUUID;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonProperty;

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

    @ValidUUID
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

    public InteriorCommand toCommand() {
        return InteriorCommand.builder()
                              .name(name)
                              .previewAssetsId(previewAssetsId)
                              .type(type)
                              .isPaid(isPaid)
                              .price(price)
                              .wallParam(
                                  wallRequest != null ? wallRequest.toParam() : null
                              )
                              .floorParam(
                                  floorRequest != null ? floorRequest.toParam() : null
                              )
                              .propParam(
                                  propRequest != null ? propRequest.toParam() : null
                              )
                              .build();
    }
    
} 
