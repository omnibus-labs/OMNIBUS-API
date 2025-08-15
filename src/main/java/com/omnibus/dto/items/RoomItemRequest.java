package com.omnibus.dto.items;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.common.CrudGroup.Create;
import com.omnibus.common.CrudGroup.Update;
import com.omnibus.domain.items.RoomItem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoomItemRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Update.class
        }
    )
    String id,

    @NotBlank(message = "값이 빈 값입니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @JsonProperty("interior_item_id")
    String interioirItemId,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @JsonProperty("position_x")
    Double positionY,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @JsonProperty("position_y")
    Double positionX,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    Double scale,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @JsonProperty("z_Index")
    Integer zIndex
) {

    public RoomItem toEntity(){
        return RoomItem.builder()
            .id(UUID.fromString(id))
            .positionY(positionY)
            .positionX(positionX)
            .scale(scale)
            .zIndex(zIndex)
            .build();
            
    }
}