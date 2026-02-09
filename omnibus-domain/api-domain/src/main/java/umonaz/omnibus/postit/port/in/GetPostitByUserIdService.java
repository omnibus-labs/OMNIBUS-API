package umonaz.omnibus.postit.port.in;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.postit.domain.model.entity.Postit;

public interface GetPostitByUserIdService{

    public List<Postit> execute( final UUID userId );
    
}
