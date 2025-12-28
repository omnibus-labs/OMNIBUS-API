package umonaz.omnibus.seed.common.constant.template;

import lombok.Getter;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
public enum HandleVariantTemplate {

    클래식_손잡이_VARIANT(
        "green",
        ImageDescriptor.HANDLE_0_GREEN
    );
    
    private final String slot;
    private final ImageDescriptor variantsDescriptors;

    HandleVariantTemplate( String slot, ImageDescriptor variantsDescriptors ) {
        this.slot = slot;
        this.variantsDescriptors = variantsDescriptors;
    }

}
