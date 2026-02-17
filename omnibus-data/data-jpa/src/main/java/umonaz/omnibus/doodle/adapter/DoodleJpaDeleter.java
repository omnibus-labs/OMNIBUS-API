package umonaz.omnibus.doodle.adapter;

import java.util.Collection;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Updater;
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
           throw new UnsupportedOperationException("낙서를 지우는 도중 오류가 발생했어요.");
        }
    }

    @Override
    public boolean execute(Collection<UUID> doodleIds) {
        try{
           doodleRepository.deleteAllById(doodleIds);
           return true;
        }
        catch(Exception e){
           throw new UnsupportedOperationException("낙서를 지우는 도중 오류가 발생했어요.");
        }
    }

}
