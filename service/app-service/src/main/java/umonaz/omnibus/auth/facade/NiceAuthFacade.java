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

    /**
     * 최초 인증이면 가입시키고, 이미 가입된 CI 면 검증된 식별정보를 동기화한다.
     *
     * <p>가입 이후 번호를 바꾸거나 개명해도 재인증 때 DB 를 갱신하지 않아 NICE 결과와 어긋날 수 있었다. 사용자가 직접 고칠 수 없는 값이라 이 경로에서
     * 맞춰 주지 않으면 stale 상태가 남는다.
     *
     * <p>이름·연락처만 맞춘다. 생년월일·성별은 바뀔 일이 드물고, CI/DI 는 동일 사용자 판정의 근거이며, userCode 는 사용자가 고유번호 화면에서
     * 직접 확정하는 값이다(POST /account/sign-up/user-code/confirm). 확정 이후에는 불변이다.
     *
     * <p>findByCiHash 가 돌려주는 엔티티는 이 트랜잭션의 관리 대상이라 저장은 더티체킹에 맡긴다.
     */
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
