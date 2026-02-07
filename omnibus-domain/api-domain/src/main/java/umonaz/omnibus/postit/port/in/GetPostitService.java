package umonaz.omnibus.postit.port.in;

import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface GetPostitService {

    public Postit execute( final UUID postitId );

}
