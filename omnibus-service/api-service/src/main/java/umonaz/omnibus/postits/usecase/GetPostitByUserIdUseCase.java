package umonaz.omnibus.postits.usecase;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.port.in.GetPostitByUserIdService;
import umonaz.omnibus.postit.port.out.PostitLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetPostitByUserIdUseCase implements GetPostitByUserIdService{

    private final PostitLoader postitLoader;

    @Override
    @Transactional( readOnly = true )
    public List<Postit> execute(UUID userId) {
        return postitLoader.loadByDoorId( userId );
    }

}
