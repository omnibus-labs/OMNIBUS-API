package umonaz.omnibus.postit.port.in;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface GetPostItByUserIdService {

    /**
     * 조회자에게 보이는 특정 문의 포스트잇 목록 조회.
     */
    public List<PostIt> execute(final UUID doorId, final UUID viewerUserId);
}
