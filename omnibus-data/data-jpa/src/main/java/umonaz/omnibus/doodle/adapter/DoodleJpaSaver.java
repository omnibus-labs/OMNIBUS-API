package umonaz.omnibus.doodle.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.port.out.DoodleWriterPort;
import umonaz.omnibus.doodle.repository.DoodleRepository;

@Saver
@RequiredArgsConstructor
public class DoodleJpaSaver implements DoodleWriterPort.Saver{

    private final DoodleRepository doodleRepository;

    @Override
    public Doodles execute(Doodles doodles) {
        return doodleRepository.save(doodles);
    }

}
