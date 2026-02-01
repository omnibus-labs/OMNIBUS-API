package umonaz.omnibus.users.port.in;

import umonaz.omnibus.users.domain.model.entity.Users;

public interface EditUserService {

    public Users update( final Users user );
    
}
