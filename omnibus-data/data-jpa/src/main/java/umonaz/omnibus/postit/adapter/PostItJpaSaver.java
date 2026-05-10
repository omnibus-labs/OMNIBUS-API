package umonaz.omnibus.postit.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.postit.repository.PostItRepository;

@Saver
@RequiredArgsConstructor
public class PostItJpaSaver implements PostItSaver {

    private final PostItRepository postitRepository;

    @Override
    public PostIt execute(PostIt postIt) {
        return postitRepository.save(postIt);
    }
}
