package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface EditPostItService {

    public PostIt patch(UUID postItId, UUID userId, PostItCommand postitCommand);

    public void archive(final UUID postItId, final UUID userId);

    public void unarchive(final UUID postItId, final UUID doorId);
}
