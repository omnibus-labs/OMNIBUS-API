package umonaz.omnibus.postit.adapter;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.PostItNotFoundException;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.postit.repository.PostItRepository;

@Loader
@RequiredArgsConstructor
public class PostItJpaLoader implements PostItLoader {

    private final PostItRepository postitRepository;

    @Override
    public PostIt loadVisibleById(final UUID postItId, final UUID viewerUserId) {
        return postitRepository
                .findVisibleById(postItId, viewerUserId)
                .orElseThrow(() -> new PostItNotFoundException("해당 포스트잇은 없습니다."));
    }

    @Override
    public PostIt loadByIdAndDoorId(final UUID postitId, final UUID doorId) {
        return postitRepository
                .findByIdAndOwnerDoor_Id(postitId, doorId)
                .orElseThrow(() -> new PostItNotFoundException("해당 포스트잇은 없습니다."));
    }

    @Override
    public List<PostIt> loadVisibleByDoorId(final UUID doorId, final UUID viewerUserId) {
        return postitRepository.findVisibleByOwnerDoorId(doorId, viewerUserId);
    }

    @Override
    public PostIt loadDeletableById(final UUID postItId, final UUID requesterUserId) {
        return postitRepository
                .findDeletableById(postItId, requesterUserId)
                .orElseThrow(() -> new PostItNotFoundException("해당 포스트잇은 없습니다."));
    }

    @Override
    public PostIt loadEditableById(final UUID postItId, final UUID requesterUserId) {
        return postitRepository
                .findEditableById(postItId, requesterUserId)
                .orElseThrow(() -> new PostItNotFoundException("해당 포스트잇은 없습니다."));
    }

    @Override
    public List<DoorPosition> loadPositionsByDoorIds(final List<UUID> doorIds) {
        if (doorIds.isEmpty()) {
            return Collections.emptyList();
        }
        return postitRepository.findPositionsByDoorIds(doorIds);
    }
}
