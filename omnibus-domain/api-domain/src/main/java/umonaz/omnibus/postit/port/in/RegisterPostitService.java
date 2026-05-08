package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface RegisterPostitService {

    public Postit register(UUID authorUserId, UUID ownerUserId, PostitCommand postitCommand);
}
