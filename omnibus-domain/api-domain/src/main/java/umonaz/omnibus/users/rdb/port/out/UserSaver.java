package umonaz.omnibus.users.rdb.port.out;

import umonaz.omnibus.users.rdb.entity.Users;

public interface UserSaver {

    public Users execute( final Users user );
}
