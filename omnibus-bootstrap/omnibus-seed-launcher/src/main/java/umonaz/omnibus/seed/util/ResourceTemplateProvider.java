package umonaz.omnibus.seed.util;

import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.common.constant.template.HandleTemplate;
import umonaz.omnibus.seed.common.constant.template.PaintTemplate;
import umonaz.omnibus.seed.common.constant.template.PropTemplate;
import umonaz.omnibus.seed.common.constant.template.ResourceTemplate;
import umonaz.omnibus.seed.common.constant.template.SignTemplate;

public final class ResourceTemplateProvider {

    public final static ResourceTemplate ofInstant( final String fileName ){
        ImageDescriptor imageDescriptor = ImageDescriptor.of( fileName );
        return switch( imageDescriptor.getImageType() ){
            case PAINT: yield PaintTemplate.of( fileName );
            case HANDLE: yield HandleTemplate.of( fileName );
            case SIGN: yield SignTemplate.of( fileName );
            case PROP: yield PropTemplate.of( fileName );
            default: yield null;
        };
    } 
}
