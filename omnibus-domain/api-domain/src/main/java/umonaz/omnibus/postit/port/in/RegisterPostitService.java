package umonaz.omnibus.postit.port.in;

import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface RegisterPostitService {

    public Postit register( final Users authorUser, final Users ownerUser,  final Postit postit );   
}
