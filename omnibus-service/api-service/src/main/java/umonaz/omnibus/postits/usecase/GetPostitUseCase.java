package umonaz.omnibus.postits.usecase;

import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.port.in.GetPostitService;
import umonaz.omnibus.postit.port.out.PostitLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetPostitUseCase implements GetPostitService {

    private final PostitLoader postitLoader;

    @Override
    @Transactional( readOnly = true )
    public Postit execute( UUID postitId) {
        return postitLoader.loadById( postitId );
    }

    

}
