package umonaz.omnibus.doodles;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodles.rdb.Doodles;
import umonaz.omnibus.doodles.repository.DoodlesRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class DoodleService {

    private final DoodlesRepository doodlesRepository;

    public Doodles createDoodle(Doodles doodles){
        return doodlesRepository.save(doodles);
    }

    public List<Doodles> createDoodles(List<Doodles> doodles){
        return doodlesRepository.saveAll(doodles);
    }
    
}
