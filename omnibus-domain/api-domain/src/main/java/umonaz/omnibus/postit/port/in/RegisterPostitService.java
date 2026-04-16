package umonaz.omnibus.postit.port.in;

import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.users.domain.model.entity.Users;

import java.util.UUID;

public interface RegisterPostitService {

    public Postit register(UUID authorUserId, UUID ownerUserId, PostitCommand postitCommand );
}
