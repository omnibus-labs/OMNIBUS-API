package umonaz.omnibus.postit.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.out.PostItDeleter;
import umonaz.omnibus.postit.repository.PostItRepository;

@Deleter
@RequiredArgsConstructor
public class PostItJpaDeleter implements PostItDeleter {

    private final PostItRepository postitRepository;

    @Override
    public void execute(final PostIt postIt) {
        postitRepository.delete(postIt);
    }
}
