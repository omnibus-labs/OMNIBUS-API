package umonaz.omnibus.doodle.service;

import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public interface DoodleService {

    public Doodles createDoodle(
            final String authorUserId, final String ownerUserId, final DoodleContentCommand doodlesCommand);
}
