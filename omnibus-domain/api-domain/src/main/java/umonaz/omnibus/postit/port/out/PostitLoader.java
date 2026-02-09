package umonaz.omnibus.postit.port.out;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface PostitLoader {

    public Postit loadById( final UUID postitId );

    public List<Postit> loadByUserId( final UUID userId );
}