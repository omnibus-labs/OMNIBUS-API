package umonaz.omnibus.doodle.port.in;

import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;

public interface SaveDoodleImageService {

    Asset execute(final DoodleImageCommand doodleImageCommand);
}
