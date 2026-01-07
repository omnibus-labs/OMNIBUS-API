package umonaz.omnibus.seed.common.constant.template;

import lombok.Getter;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
public enum HandleVariantTemplate {

    클래식_손잡이_1_VARIANT(
        "green",
        ImageDescriptor.HANDLE_0_GREEN
    ),
    클래식_손잡이_2_VARIANT(
        "purple",
        ImageDescriptor.HANDLE_0_PURPLE
    ),
    클래식_손잡이_3_VARIANT(
        "wood",
        ImageDescriptor.HANDLE_0_WOOD
    ),

    모던바_손잡이_1_VARIANT(
        "green",
        ImageDescriptor.HANDLE_1_GREEN
    ),
    모던바_손잡이_2_VARIANT(
        "purple",
        ImageDescriptor.HANDLE_1_PURPLE
    ),
    모던바_손잡이_3_VARIANT(
        "wood",
        ImageDescriptor.HANDLE_1_WOOD
    ),

    작은_손잡이_1_VARIANT(
        "green",
        ImageDescriptor.HANDLE_2_GREEN
    ),
    작은_손잡이_2_VARIANT(
        "purple",
        ImageDescriptor.HANDLE_2_PURPLE
    ),
    작은_손잡이_3_VARIANT(
        "wood",
        ImageDescriptor.HANDLE_2_WOOD
    ),

    장식_손잡이_1_VARIANT(
        "green",
        ImageDescriptor.HANDLE_3_GREEN
    ),
    장식_손잡이_2_VARIANT(
        "purple",
        ImageDescriptor.HANDLE_3_PURPLE
    ),
    장식_손잡이_3_VARIANT(
        "wood",
        ImageDescriptor.HANDLE_3_WOOD
    );

    private final String slot;
    private final ImageDescriptor imageDescriptor;

    HandleVariantTemplate( String slot, ImageDescriptor imageDescriptor ) {
        this.slot = slot;
        this.imageDescriptor = imageDescriptor;
    }
}
