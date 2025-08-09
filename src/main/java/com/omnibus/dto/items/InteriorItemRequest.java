package com.omnibus.dto.items;

import static com.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.common.annotation.DefaultFieldContraint;
import com.omnibus.domain.items.InteriorItem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InteriorItemRequest(

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Update.class
        }
    )
    String id,

    @DefaultFieldContraint
    String category,

    @DefaultFieldContraint
    String name,

    @DefaultFieldContraint
    @JsonProperty(value = "image_url")
    String imageUrl,

    @DefaultFieldContraint
    Double width,

    @DefaultFieldContraint
    Double height,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @Min(value = 0, message ="최소 금액은 0원입니다. ",
        groups = {
            Create.class,
            Update.class,
            Patch.class
        }
    )
    Integer price
) {

    public InteriorItem toEntity(){
            return InteriorItem.builder()
            .name(name)
            .imageUrl(imageUrl)
            .width(width)
            .height(height)
            .price(price)
            .build();
    }
}
