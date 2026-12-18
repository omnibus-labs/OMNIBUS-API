package umonaz.omnibus.postit.port.in;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface GetPostItByUserIdService {

    public List<PostIt> execute(final UUID doorId, final UUID viewerUserId);
}
