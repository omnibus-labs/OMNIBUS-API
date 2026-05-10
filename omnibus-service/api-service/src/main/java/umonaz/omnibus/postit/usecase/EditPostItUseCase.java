package umonaz.omnibus.postit.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.mapper.PostItMapper;
import umonaz.omnibus.postit.port.in.EditPostItService;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class EditPostItUseCase implements EditPostItService {

    private final PostItLoader postitLoader;
    private final PostItMapper postitMapper;

    @Override
    @Transactional
    public PostIt patch(UUID postItId, UUID userId, PostItCommand postitCommand) {
        final PostIt loadPostIt = postitLoader.loadByIdAndAuthorDoorId(postItId, userId);

        postitMapper.patchMap(loadPostIt, postitCommand);

        return loadPostIt;
    }

    @Override
    @Transactional
    public void archive(UUID postitId, UUID doorId) {
        postitLoader.loadByIdAndDoorId(postitId, doorId).archive();
    }
}
