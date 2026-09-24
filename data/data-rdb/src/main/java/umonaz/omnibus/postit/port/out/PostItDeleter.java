package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItDeleter {

    public void execute(final PostIt postIt);
}
