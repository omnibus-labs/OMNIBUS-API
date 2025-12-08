package umonaz.omnibus.doodle.facade;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.doodle.usecase.RegisterDoodleUseCase;

@Service
@RequiredArgsConstructor
public class DoodleFacade implements DoodleService{

    // usecase
    private final RegisterDoodleUseCase registerDoodleUseCase;

    @Override
    public Doodles createDoodle(String authorUserId, String ownerUserId, DoodleContentCommand doodlesCommand) {
        return registerDoodleUseCase.register(
                DoodleCommand.builder()
                             .authorUserId(authorUserId)
                             .ownerUserId(ownerUserId)
                             .doodleContentCommand(doodlesCommand)
                             .build()
        );
    }


}
