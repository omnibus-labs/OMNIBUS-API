package umonaz.omnibus.doodles.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.annotation.Saver;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.port.out.DoodleSaver;
import umonaz.omnibus.doodles.repository.DoodleRepository;

@Saver
@RequiredArgsConstructor
public class DoodleJpaSaver implements DoodleSaver{

    private final DoodleRepository doodleRepository;

    @Override
    public Doodles execute(Doodles doodles) {
        return doodleRepository.save(doodles);
    }

}
