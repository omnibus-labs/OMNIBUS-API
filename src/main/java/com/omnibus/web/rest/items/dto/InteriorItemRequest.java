package com.omnibus.web.rest.items.dto;

import static com.omnibus.infra.validator.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.items.InteriorItem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InteriorItemRequest(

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
    String category,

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
    String name,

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
    @JsonProperty(value = "image_url")
    String imageUrl,


    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    Double width,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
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
