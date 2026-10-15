package umonaz.omnibus.postit.service;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItService {

    public PostIt findPostIt(final String postitId, final UUID viewerUserId);

    public List<PostIt> findPostItsByDoorId(final String doorId, final UUID viewerUserId);

    public PostIt createPostIt(final String authorUserId, final String ownerUserId, final PostItCommand postitsCommand);

    public PostIt patchPostIt(final String postItId, final UUID userId, final PostItCommand postItRequests);

    public void archivePostIt(final String postItId, final String doorId);

    public void unarchivePostIt(final String postItId, final String doorId);

    public void deletePostIt(final String postItId, final UUID loginUserId);
}
