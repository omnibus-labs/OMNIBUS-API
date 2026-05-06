package umonaz.omnibus.postit.port.out;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface PostitLoader {

    public Postit loadById( final UUID postitId );

    public Postit loadByIdAndDoorId(final UUID postitId, final UUID doorId );

    public List<Postit> loadByDoorId(final UUID userId );

}