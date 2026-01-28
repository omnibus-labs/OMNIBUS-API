package umonaz.omnibus.users.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.users.rdb.entity.Users;
import umonaz.omnibus.users.rdb.port.out.UserSaver;
import umonaz.omnibus.users.repository.UserRepository;

@Saver
@RequiredArgsConstructor
public class UserJpaSaver implements UserSaver{

    private final UserRepository userRepository;

    @Override
    public Users execute(Users user) {
        return userRepository.save( user );
    }

}
