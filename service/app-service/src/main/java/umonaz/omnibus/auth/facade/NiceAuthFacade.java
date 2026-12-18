package umonaz.omnibus.auth.facade;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.auth.service.AuthService.NiceAuthService;
import umonaz.omnibus.client.properties.NicePepperProperties;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.mapper.UserMapper;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.utils.Sha256Generator;

@Service
@RequiredArgsConstructor
public class NiceAuthFacade implements NiceAuthService<Users> {

    private final UserRepository userRepository;

    private final NicePepperProperties nicePepperProperties;

    private final UserMapper userMapper;

    @Override
    @Transactional
    public Users enroll(NiceVerifiedUser command) {
        Optional<Users> registeredUser = isRegistered(command);

        return registeredUser
                .map(user -> {
                    user.syncVerifiedIdentity(command.name(), command.mobileNo());
                    return user;
                })
                .orElseGet(() -> register(command));
    }

    @Override
    public Optional<Users> isRegistered(NiceVerifiedUser command) {
        return userRepository.findByCiHash(createPepperCommand(command).ciHash());
    }

    @Override
    public Users register(NiceVerifiedUser command) {
        Users user = userMapper.niceMap(command, createPepperCommand(command));

        return userRepository.save(user);
    }

    private PepperCommand createPepperCommand(NiceVerifiedUser command) {
        return PepperCommand.builder()
                .ciHash(Sha256Generator.execute(command.ci().concat(nicePepperProperties.ciPepper())))
                .diHash(Sha256Generator.execute(command.di().concat(nicePepperProperties.diPepper())))
                .build();
    }
}
