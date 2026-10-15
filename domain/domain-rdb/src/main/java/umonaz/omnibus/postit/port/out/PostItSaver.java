package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItSaver {

    public PostIt execute(final PostIt postIt);
}
