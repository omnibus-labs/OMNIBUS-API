package umonaz.omnibus.users.port.out;

import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserDeleter {

    void execute(Users user);
}
