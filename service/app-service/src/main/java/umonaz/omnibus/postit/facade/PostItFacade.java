package umonaz.omnibus.postit.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.in.DeletePostItService;
import umonaz.omnibus.postit.port.in.EditPostItService;
import umonaz.omnibus.postit.port.in.GetPostItByUserIdService;
import umonaz.omnibus.postit.port.in.GetPostItService;
import umonaz.omnibus.postit.port.in.RegisterPostItService;
import umonaz.omnibus.postit.service.PostItService;
import umonaz.omnibus.users.port.in.GetUserService;

@Component
@RequiredArgsConstructor
public class PostItFacade implements PostItService {

    // usecase
    private final GetPostItService getPostItService;
    private final GetPostItByUserIdService getPostItByUserIdService;

    private final RegisterPostItService registerPostItService;
    private final EditPostItService editPostItService;
    private final DeletePostItService deletePostItService;

    private final GetUserService getUserService;

    @Override
    public PostIt createPostIt(
            final String authorUserId, final String ownerUserId, final PostItCommand postitsCommand) {

        return registerPostItService.register(
                UUID.fromString(authorUserId), UUID.fromString(ownerUserId), postitsCommand);
    }

    @Override
    public List<PostIt> findPostItsByDoorId(final String doorId, final UUID viewerUserId) {
        return getPostItByUserIdService.execute(UUID.fromString(doorId), viewerUserId);
    }

    @Override
    public PostIt findPostIt(final String postitId, final UUID viewerUserId) {
        return getPostItService.execute(UUID.fromString(postitId), viewerUserId);
    }

    @Override
    public PostIt patchPostIt(final String postItId, final UUID userId, final PostItCommand postItRequests) {
        return editPostItService.patch(UUID.fromString(postItId), userId, postItRequests);
    }

    @Override
    public void archivePostIt(String postItId, String doorId) {
        editPostItService.archive(UUID.fromString(postItId), UUID.fromString(doorId));
    }

    @Override
    public void unarchivePostIt(String postItId, String doorId) {
        editPostItService.unarchive(UUID.fromString(postItId), UUID.fromString(doorId));
    }

    @Override
    public void deletePostIt(final String postItId, final UUID loginUserId) {
        deletePostItService.delete(UUID.fromString(postItId), loginUserId);
    }
}
