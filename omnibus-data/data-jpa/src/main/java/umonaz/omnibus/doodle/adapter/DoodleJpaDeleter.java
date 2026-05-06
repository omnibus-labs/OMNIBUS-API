package umonaz.omnibus.doodle.adapter;

import java.util.Collection;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Updater;
import umonaz.omnibus.doodle.exception.DoodleDeleteFailedException;
import umonaz.omnibus.doodle.port.out.DoodleWriterPort;
import umonaz.omnibus.doodle.repository.DoodleRepository;

@Updater
@RequiredArgsConstructor
public class DoodleJpaDeleter implements DoodleWriterPort.Deleter {

    private final DoodleRepository doodleRepository;

    @Override
    public boolean execute(UUID doodleId) {
        try{
           doodleRepository.deleteById(doodleId);
           return true;
        }
        catch(Exception e){
           throw new DoodleDeleteFailedException();
        }
    }

    @Override
    public boolean execute(Collection<UUID> doodleIds) {
        try{
           doodleRepository.deleteAllById(doodleIds);
           return true;
        }
        catch(Exception e){
           throw new DoodleDeleteFailedException();
        }
    }

}
