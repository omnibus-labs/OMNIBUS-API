package umonaz.omnibus.postit.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.port.out.PostitSaver;
import umonaz.omnibus.postit.repository.PostitRepository;

@Saver
@RequiredArgsConstructor
public class PostitJpaSaver implements PostitSaver {

    private final PostitRepository postitRepository;

    @Override
    public Postit execute(Postit postit) {
        return postitRepository.save(postit);
    }

}
