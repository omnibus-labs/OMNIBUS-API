package umonaz.omnibus.postit.service;

import java.util.List;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface PostitService {

    public Postit findPostit( final String postitId );

    public List<Postit> findPostitsByDoorId(final String userId );

    public Postit createPostit( final String authorUserId,final String ownerUserId ,final PostitCommand postitsCommand );

    public Postit patchPostit( final String postitId,PostitCommand postitsRequest );

    public Postit archivePostit( final String postitId, final String doorId );
}
