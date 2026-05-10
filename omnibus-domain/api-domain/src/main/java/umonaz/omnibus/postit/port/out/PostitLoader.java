package umonaz.omnibus.postit.port.out;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItLoader {

    public PostIt loadById(final UUID postitId);

    public PostIt loadByIdAndDoorId(final UUID postitId, final UUID doorId);

    public PostIt loadByIdAndAuthorDoorId(final UUID postItId, final UUID userId);

    public List<PostIt> loadByDoorId(final UUID userId);
}
