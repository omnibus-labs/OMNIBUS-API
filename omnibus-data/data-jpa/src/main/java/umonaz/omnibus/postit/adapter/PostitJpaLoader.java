package umonaz.omnibus.postit.adapter;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.exception.PostitNotFoundException;
import umonaz.omnibus.postit.port.out.PostitLoader;
import umonaz.omnibus.postit.repository.PostitRepository;

@Loader
@RequiredArgsConstructor
public class PostitJpaLoader implements PostitLoader{

    private final PostitRepository postitRepository;

    @Override
    public Postit loadById(UUID postitId) {
        return postitRepository.findById(postitId)
                               .orElseThrow(() -> new PostitNotFoundException("해당 포스트잇은 없습니다."));
    }


    @Override
    public Postit loadByIdAndDoorId(final UUID postitId, final UUID doorId ){
        return postitRepository.findByIdAndOwnerDoor_Id( postitId, doorId )
                               .orElseThrow(() -> new PostitNotFoundException("해당 포스트잇은 없습니다."));
    }

    @Override
    public List<Postit> loadByDoorId(UUID doorId) {
        return postitRepository.findByOwnerDoor_Id(doorId);
    }

}
