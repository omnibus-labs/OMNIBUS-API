package umonaz.omnibus.seed.util;

import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.common.constant.template.*;

public final class ResourceTemplateProvider {

    public static final ResourceTemplate ofInstant(final String fileName) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of(fileName);
        return switch (imageDescriptor.getImageType()) {
            case PAINT:
                yield PaintTemplate.of(fileName);
            case HANDLE:
                yield HandleTemplate.of(fileName);
            case SIGN:
                yield SignTemplate.of(fileName);
            case WALL:
                yield WallTemplate.of(fileName);
            case FLOOR:
                yield FloorTemplate.of(fileName);
            case PROP:
                yield PropTemplate.of(fileName);
            default:
                yield null;
        };
    }
}
