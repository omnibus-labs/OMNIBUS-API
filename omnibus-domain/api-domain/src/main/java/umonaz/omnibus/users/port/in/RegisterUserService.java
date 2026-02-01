package umonaz.omnibus.users.port.in;

import umonaz.omnibus.users.domain.model.entity.Users;

public interface RegisterUserService {

    public Users register( final Users user ); 
} 
