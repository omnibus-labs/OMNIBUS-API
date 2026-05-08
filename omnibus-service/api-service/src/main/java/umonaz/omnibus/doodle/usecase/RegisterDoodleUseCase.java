package umonaz.omnibus.doodle.usecase;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.port.in.RegisterDoodleService;
import umonaz.omnibus.doodle.port.out.DoodleWriterPort;
import umonaz.omnibus.room.exception.RoomNotFoundException;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotValidException;
import umonaz.omnibus.users.facade.UserFacade;

@UseCase
@RequiredArgsConstructor
public class RegisterDoodleUseCase implements RegisterDoodleService {

    // service
    private final UserFacade userService;

    // saver
    private final DoodleWriterPort.Saver doodleSaver;

    /**
     * 피드(Feed)에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     *
     * @param authorUserId(String)
     * @param ownerUserId(String)
     * @param DoodlesCommand(doodlesCommand)
     * @return Doodles
     */
    @Override
    @Transactional
    public Doodles register(DoodleCommand doodleCommand) {

        // 유저 조회
        Map<String, Users> loadUser = loadUsers(doodleCommand);

        // 유저 검증
        validateUsers(loadUser);

        Users authorUser = loadUser.get(doodleCommand.senderUserId());
        Users ownerUser = loadUser.get(doodleCommand.ownerUserId());

        Doodles doodle = doodleCommand.doodleContentCommand().toEntity();

        // 유저 검증
        validateUsers(ownerUser);

        // 관계 설정
        ownerUser.getDoor().setRelationShip(doodle);
        doodle.setRelationShip(authorUser);

        return doodleSaver.execute(doodle);
    }

    // 유저 조회
    private Map<String, Users> loadUsers(DoodleCommand doodleCommand) {
        List<String> ids = List.of(doodleCommand.senderUserId(), doodleCommand.ownerUserId());
        List<Users> users =
                userService.findUsers(ids.stream().map(UUID::fromString).toList());

        return users.stream()
                .collect(Collectors.toMap(
                        user -> user.getId().toString(), user -> user, (existing, replacement) -> existing));
    }

    // 유저 검증(입력 정보가 올바른지)
    private void validateUsers(Map<String, Users> loadUser) {
        if (loadUser.size() != 2) throw new UserNotValidException("낙서에 기입한 유저 정보가 올바르지 않습니다.");
    }

    // 유저 검증(낙서를 소유하는 유저가 문을 만들었는지)
    private void validateUsers(Users ownerUser) {
        if (Objects.isNull(ownerUser.getDoor())) throw new RoomNotFoundException("문을 소유하지 않은 유저는 낙서를 할 수 없습니다.");
    }
}
