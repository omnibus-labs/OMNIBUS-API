package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface RegisterPostItService {

    public PostIt register(UUID authorUserId, UUID ownerUserId, PostItCommand postitCommand);
}
