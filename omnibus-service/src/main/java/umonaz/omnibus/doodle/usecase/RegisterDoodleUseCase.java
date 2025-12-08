package umonaz.omnibus.doodle.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.common.annotation.UseCase;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.port.in.RegisterDoodleService;
import umonaz.omnibus.doodle.port.out.DoodleSaver;
import umonaz.omnibus.users.UserService;
import umonaz.omnibus.users.rdb.entity.Users;

@UseCase
@RequiredArgsConstructor
public class RegisterDoodleUseCase implements RegisterDoodleService{

    // service 
    private final UserService userService;

    // saver
    private final DoodleSaver doodleSaver;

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
        List<String> ids = List.of(doodleCommand.authorUserId(),doodleCommand.ownerUserId());
        List<Users> users = userService.findUsers(ids.stream().map(UUID::fromString).toList());

        Map<String, Users> map = users.stream().collect(
            Collectors.toMap(user -> user.getId().toString(), user -> user)
        );

        if(map.size() != 2){
            throw new UnsupportedOperationException("예기치 않은 오류가 발생했습니다.");
        }

        Users authorUser = map.get(doodleCommand.authorUserId());
        Users ownerUser = map.get(doodleCommand.ownerUserId());

        Doodles doodle = doodleCommand.doodleContentCommand().toEntity();
        ownerUser.getDoor().setRelationShip(doodle);
        doodle.setRelationShip(authorUser);

        return doodleSaver.execute(doodle);
    }

    
}
