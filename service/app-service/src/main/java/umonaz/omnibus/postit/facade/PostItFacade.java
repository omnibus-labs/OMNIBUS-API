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

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     *
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param postitsCommand(PostItsCommand)
     * @return PostIts
     */
    @Override
    public PostIt createPostIt(
            final String authorUserId, final String ownerUserId, final PostItCommand postitsCommand) {

        return registerPostItService.register(
                UUID.fromString(authorUserId), UUID.fromString(ownerUserId), postitsCommand);
    }

    /**
     * 특정 사용자의 문(My Door 또는 다른 사용자의 Door)에 붙어있는 포스트잇 목록을 조회
     * 이 정보는 기존의 '문 정보 조회' API 응답에 포함해서 한번에 같이 전달하는 것이 효율적임
     * @param doorId(String)
     * @return List<PostIts>
     */
    @Override
    public List<PostIt> findPostItsByDoorId(final String doorId, final UUID viewerUserId) {
        return getPostItByUserIdService.execute(UUID.fromString(doorId), viewerUserId);
    }

    /**
     * 포스트잇 조회
     *
     * @param postitId(String)
     * @return PostIts
     */
    @Override
    public PostIt findPostIt(final String postitId, final UUID viewerUserId) {
        return getPostItService.execute(UUID.fromString(postitId), viewerUserId);
    }

    /**
     * 내 문(My Door)에 붙어있는 특정 포스트잇 수정
     * @param postItId(String)
     * @param postItRequests(PostItsCommand)
     * @return PostIts
     */
    @Override
    public PostIt patchPostIt(final String postItId, final UUID userId, final PostItCommand postItRequests) {
        return editPostItService.patch(UUID.fromString(postItId), userId, postItRequests);
    }

    /**
     * 본인 문에 있는 특정 포스트잇을 보관한다.
     *
     * @param doorId
     * @param postItId
     */
    @Override
    public void archivePostIt(String postItId, String doorId) {
        editPostItService.archive(UUID.fromString(postItId), UUID.fromString(doorId));
    }

    /**
     * 본인 문에 있는 특정 포스트잇의 보관을 해제한다.
     *
     * @param doorId
     * @param postItId
     */
    @Override
    public void unarchivePostIt(String postItId, String doorId) {
        editPostItService.unarchive(UUID.fromString(postItId), UUID.fromString(doorId));
    }

    /**
     * 문 주인 또는 작성자가 포스트잇을 완전히 삭제한다.
     *
     * <p>보관(archive)과 달리 되돌릴 수 없다. 문 주인은 자기 문에 붙은 남의 포스트잇까지,
     * 작성자는 남의 문에 붙인 자기 포스트잇을 지운다.
     *
     * @param postItId(String)
     * @param loginUserId(UUID)
     */
    @Override
    public void deletePostIt(final String postItId, final UUID loginUserId) {
        deletePostItService.delete(UUID.fromString(postItId), loginUserId);
    }
}
