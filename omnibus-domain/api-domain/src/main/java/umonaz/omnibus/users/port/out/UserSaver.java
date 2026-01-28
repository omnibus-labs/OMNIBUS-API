package umonaz.omnibus.users.port.out;

import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserSaver {

    public Users execute( final Users user );
}
