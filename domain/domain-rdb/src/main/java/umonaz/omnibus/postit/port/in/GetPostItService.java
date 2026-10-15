package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface GetPostItService {

    /**
     * 조회자에게 보이는 포스트잇 단건 조회. 「문 주인에게만 공개」는 문 주인과 작성자에게만 보인다.
     */
    public PostIt execute(final UUID postItId, final UUID viewerUserId);
}
