package umonaz.omnibus.doodle.port.in;

import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public interface RegisterDoodleService {

    public Doodles register(DoodleCommand doodleCommand);

}
