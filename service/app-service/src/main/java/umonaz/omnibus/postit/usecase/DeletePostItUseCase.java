package umonaz.omnibus.postit.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.postit.port.in.DeletePostItService;
import umonaz.omnibus.postit.port.out.PostItDeleter;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeletePostItUseCase implements DeletePostItService {

    private final PostItLoader postitLoader;
    private final PostItDeleter postitDeleter;

    @Override
    @Transactional
    public void delete(final UUID postItId, final UUID requesterUserId) {
        postitDeleter.execute(postitLoader.loadDeletableById(postItId, requesterUserId));
    }
}
