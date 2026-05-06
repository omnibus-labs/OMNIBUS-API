package umonaz.omnibus.users.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class GetUserForRoomUseCase {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Users execute(final UUID userId){
        return userRepository.findForRoomById(userId)
                             .orElseThrow(UserNotFoundException::new);
    }

}
