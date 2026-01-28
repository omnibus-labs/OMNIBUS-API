package umonaz.omnibus.service;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.auth.service.AuthService.NiceAuthService;
import umonaz.omnibus.client.properties.NicePepperProperties;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.mapper.UserMapper;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.utils.Sha256Generator;

@Service
@RequiredArgsConstructor
public class NiceAuthFacade implements NiceAuthService<Users>{

    private final UserRepository userRepository;

    private final NicePepperProperties nicePepperProperties;
    
    private final UserMapper userMapper;

    @Override
    public Users enroll(NiceVerifiedUser command) {
        Optional<Users> registeredUser = isRegistered( command );

        if( registeredUser.isPresent() ){
            return registeredUser.get();
        }

        return register( command );
    }

    @Override
    @Transactional( readOnly = true )
    public Optional<Users> isRegistered(NiceVerifiedUser command) {
        
        PepperCommand pepperCommand = createPepperCommand( command );
        
        Optional<Users> findUser = userRepository.findByCiHash( pepperCommand.ciHash() );

        if( findUser.isPresent() ){
            return findUser;
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public Users register(NiceVerifiedUser command) {
        Users user = userMapper.niceMap(command, createPepperCommand(command));

        return userRepository.save(user);
    }

    private PepperCommand createPepperCommand( NiceVerifiedUser command ){
        return PepperCommand.builder()
                            .ciHash( Sha256Generator.execute( command.ci().concat(nicePepperProperties.ciPepper())) )
                            .diHash( Sha256Generator.execute( command.di().concat(nicePepperProperties.diPepper())) )
                            .build();
    }
    

    

}
