package umonaz.omnibus.postit.port.out;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItLoader {

    public PostIt loadByIdAndDoorId(final UUID postitId, final UUID doorId);

    public PostIt loadVisibleById(final UUID postItId, final UUID viewerUserId);

    public List<PostIt> loadVisibleByDoorId(final UUID doorId, final UUID viewerUserId);

    public PostIt loadDeletableById(final UUID postItId, final UUID requesterUserId);

    public PostIt loadEditableById(final UUID postItId, final UUID requesterUserId);

    public List<DoorPosition> loadPositionsByDoorIds(final List<UUID> doorIds);
}
