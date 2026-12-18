package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface GetPostItService {

    public PostIt execute(final UUID postItId, final UUID viewerUserId);
}
