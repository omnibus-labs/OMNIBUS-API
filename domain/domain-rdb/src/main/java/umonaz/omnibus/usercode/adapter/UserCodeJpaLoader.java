package umonaz.omnibus.usercode.adapter;

import java.util.List;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;
import umonaz.omnibus.users.repository.UserRepository;

@Loader
@RequiredArgsConstructor
public class UserCodeJpaLoader implements UserCodeLoader {

    private final UserRepository userRepository;

    /**
     * prefix 가 같은 확정 번호에서 suffix 만 추린다.
     *
     * <p>형식에 맞지 않는 값은 버린다. 서버가 쓰는 경로는 항상 검증된 번호만 저장하지만, 운영 중 손으로 넣은 값 하나가 회원가입 전체를 막게 두지는 않는다.
     *
     * <p>가입 초기에 발급되던 옛 형식({@code M4Ab3}) 은 하이픈이 없어 애초에 조회에 걸리지 않는다.
     */
    @Override
    public List<Integer> loadAssignedSuffixes(final String prefix) {
        return userRepository.findUserCodesByPrefix(prefix).stream()
                .map(this::toSuffix)
                .filter(suffix -> suffix > 0)
                .toList();
    }

    private int toSuffix(final String userCode) {
        try {
            return UserCode.parse(userCode).suffix();
        } catch (final InvalidUserCodeException e) {
            return -1;
        }
    }
}
