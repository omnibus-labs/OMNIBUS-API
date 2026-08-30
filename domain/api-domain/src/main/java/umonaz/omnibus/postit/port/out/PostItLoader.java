package umonaz.omnibus.postit.port.out;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItLoader {

    public PostIt loadByIdAndDoorId(final UUID postitId, final UUID doorId);

    /**
     * 조회자에게 보이는 포스트잇 단건 조회.
     *
     * <p>「문 주인에게만 공개」인 포스트잇은 문 주인과 작성자에게만 보이며, 그 외에는 없는 것으로 취급한다.
     * 공개 범위를 무시하는 단건 조회는 제공하지 않는다. 조회자 없이 읽으면 비공개 포스트잇이 그대로 새어나가기 때문이다.
     */
    public PostIt loadVisibleById(final UUID postItId, final UUID viewerUserId);

    /**
     * 조회자에게 보이는 특정 문의 포스트잇 목록 조회.
     *
     * <p>「문 주인에게만 공개」인 포스트잇은 문 주인과 작성자에게만 포함된다.
     */
    public List<PostIt> loadVisibleByDoorId(final UUID doorId, final UUID viewerUserId);

    /**
     * 삭제 권한이 있는 사용자 기준 단건 조회.
     *
     * <p>문 주인이거나 작성자가 아니면 없는 것으로 취급한다. 권한 검사를 조회 조건에 넣어
     * 호출부가 별도 검증 없이 미존재(postIt-001)로 끝내게 한다.
     */
    public PostIt loadDeletableById(final UUID postItId, final UUID requesterUserId);

    /**
     * 수정 권한이 있는 사용자 기준 단건 조회.
     *
     * <p>문 주인이거나 작성자가 아니면 없는 것으로 취급한다({@link #loadDeletableById} 와 같은 판정이다).
     * 무엇을 고칠 수 있는지는 역할마다 다르고, 그 판단은 읽어 온 뒤 도메인에서 한다 —
     * 문 주인은 위치만, 작성자는 위치 말고 나머지다.
     *
     * <p>삭제 쪽과 조회를 합치지 않은 것은 함께 읽어야 할 것이 다르기 때문이다. 삭제는 응답을 만들지 않지만
     * 수정은 수정 결과를 그대로 돌려주므로 작성자·프로필·문까지 한 번에 읽어야 한다.
     */
    public PostIt loadEditableById(final UUID postItId, final UUID requesterUserId);

    /**
     * 여러 문에 붙어 있는 포스트잇의 좌표만 읽는다.
     *
     * <p>전단지 부착 배치가 새 자리를 고를 때 겹침을 피하려고 쓴다. 공개 범위를 보지 않는 것은 여기서 좌표가
     * 밖으로 나가지 않기 때문이다. 비공개 포스트잇이라도 문 위의 자리는 차지하고 있으므로, 걸러 내면 그 위에
     * 전단지가 겹쳐 붙는다.
     */
    public List<DoorPosition> loadPositionsByDoorIds(final List<UUID> doorIds);
}
