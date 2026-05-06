package umonaz.omnibus.postits.usecase;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.mapper.PostitMapper;
import umonaz.omnibus.postit.port.in.EditPostitService;
import umonaz.omnibus.postit.port.out.PostitLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class EditPostitUseCase implements EditPostitService {

    private final PostitLoader postitLoader;
    private final PostitMapper postitMapper;

    @Override
    @Transactional
    public Postit patch(UUID postitId, PostitCommand postitCommand) {
        final Postit loadPostit = postitLoader.loadById( postitId ); 

        postitMapper.patchMap( loadPostit , postitCommand );

        return loadPostit;
    }

    @Override
    @Transactional
    public Postit archive(UUID postitId, UUID doorId) {
        return postitLoader.loadByIdAndDoorId( postitId, doorId ).archive();
    }


}
