package umonaz.omnibus.postit.usecase;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.in.GetPostItByUserIdService;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetPostItByUserIdUseCase implements GetPostItByUserIdService {

    private final PostItLoader postitLoader;

    @Override
    @Transactional(readOnly = true)
    public List<PostIt> execute(final UUID doorId, final UUID viewerUserId) {
        return postitLoader.loadVisibleByDoorId(doorId, viewerUserId);
    }
}
